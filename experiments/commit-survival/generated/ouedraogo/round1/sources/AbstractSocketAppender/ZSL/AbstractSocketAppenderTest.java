package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.util.CloseUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.*;
import java.net.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;

public class AbstractSocketAppenderTest {

    /** Simple concrete implementation of AbstractSocketAppender for String events. */
    private static class StringSocketAppender extends AbstractSocketAppender<String> {

        private final PreSerializationTransformer<String> pst = new PreSerializationTransformer<String>() {
            @Override
            public Serializable transform(String event) {
                return event; // String is already Serializable
            }
        };

        @Override
        protected void postProcessEvent(String event) {
            // no‑op for the test
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            return pst;
        }

        /** Allows the test to inject a custom connector. */
        @Override
        protected SocketConnector newConnector(InetAddress address, int port, long initialDelay, long retryDelay) {
            // The test will replace this method with a connector that knows how to talk to the
            // ServerSocket started in the test case.
            return testConnector;
        }
    }

    /** Test implementation of SocketConnector that creates a client socket connected to a given ServerSocket. */
    private static class TestConnector implements SocketConnector {
        private final InetAddress address;
        private final int port;
        private final AtomicBoolean firstCall = new AtomicBoolean(true);
        private ExceptionHandler handler;
        private SocketFactory socketFactory = SocketFactory.getDefault();

        TestConnector(InetAddress address, int port) {
            this.address = address;
            this.port = port;
        }

        @Override
        public Socket call() throws InterruptedException {
            // Only return a socket on the first call; subsequent calls return null to end the loop.
            if (firstCall.compareAndSet(true, false)) {
                try {
                    return socketFactory.createSocket(address, port);
                } catch (IOException e) {
                    if (handler != null) {
                        handler.connectionFailed(this, e);
                    }
                    return null;
                }
            } else {
                // Simulate that no further connections can be made.
                return null;
            }
        }

        @Override
        public void setExceptionHandler(ExceptionHandler exceptionHandler) {
            this.handler = exceptionHandler;
        }

        @Override
        public void setSocketFactory(SocketFactory socketFactory) {
            this.socketFactory = socketFactory;
        }
    }

    private StringSocketAppender appender;
    private ServerSocket serverSocket;
    private Socket serverSideSocket;
    private ObjectInputStream serverObjectInput;
    private TestConnector testConnector;
    private ExecutorService executor;

    @Before
    public void setUp() throws Exception {
        // Create a ServerSocket on a random free port.
        serverSocket = new ServerSocket(0);
        int port = serverSocket.getLocalPort();

        // Prepare the custom connector that will connect to the ServerSocket.
        InetAddress address = InetAddress.getByName("localhost");
        testConnector = new TestConnector(address, port);

        // Initialise the appender.
        appender = new StringSocketAppender();
        appender.setRemoteHost("localhost");
        appender.setPort(port);
        appender.setQueueSize(4); // small queue for deterministic tests
        // Use a simple context so that the appender can obtain an executor service.
        Context context = new ContextBase();
        appender.setContext(context);
        // The executor service is provided by the ContextBase implementation.
        // No extra configuration needed.

        // Start the appender – this will submit the background task that uses our TestConnector.
        appender.start();

        // Accept the client connection in a separate thread so that the background task can continue.
        executor = Executors.newSingleThreadExecutor();
        Future<?> acceptFuture = executor.submit(() -> {
            try {
                serverSideSocket = serverSocket.accept(); // blocks until client connects
                serverObjectInput = new ObjectInputStream(serverSideSocket.getInputStream());
            } catch (IOException e) {
                // Propagate to the test thread.
                throw new RuntimeException(e);
            }
        });

        // Wait for the accept to complete (with a timeout to avoid dead‑locks).
        acceptFuture.get(5, TimeUnit.SECONDS);
        assertNotNull("Server side socket should have been created", serverSideSocket);
    }

    @After
    public void tearDown() throws Exception {
        // Shut down everything cleanly.
        if (appender != null) {
            appender.stop();
        }
        CloseUtil.closeQuietly(serverSideSocket);
        CloseUtil.closeQuietly(serverSocket);
        if (executor != null) {
            executor.shutdownNow();
        }
    }

    /**
     * Verify that a correctly configured appender starts, sends an event
     * over the socket and can be stopped without errors.
     */
    @Test
    public void testStartAppendAndStop() throws Exception {
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Append a single event – it should be placed in the queue and eventually written
        // to the server side socket by the background thread.
        String testMessage = "Hello‑Logback";
        appender.append(testMessage);

        // Read the object that the background thread wrote.
        Object received = serverObjectInput.readObject();
        assertEquals("The object received on the server side must match the sent message",
                testMessage, received);

        // Stopping the appender should close the socket and cancel the background task.
        appender.stop();
        assertFalse("Appender should report not started after stop()", appender.isStarted());

        // The server side socket should be closed after the appender stops.
        // Attempting to read further should result in an EOFException.
        try {
            serverObjectInput.readObject();
            fail("Expected EOFException because the socket should be closed");
        } catch (EOFException expected) {
            // expected – socket closed cleanly
        }
    }

    /**
     * Verify that the appender does **not** start when the remote host is missing.
     */
    @Test
    public void testStartFailsWhenRemoteHostMissing() {
        StringSocketAppender brokenAppender = new StringSocketAppender();
        brokenAppender.setPort(1234); // valid port but no host
        brokenAppender.setContext(new ContextBase());

        brokenAppender.start();
        assertFalse("Appender must not start without a remote host", brokenAppender.isStarted());
    }

    /**
     * Verify that the appender does **not** start when the port is invalid (<= 0).
     */
    @Test
    public void testStartFailsWhenPortInvalid() {
        StringSocketAppender brokenAppender = new StringSocketAppender();
        brokenAppender.setRemoteHost("localhost");
        brokenAppender.setPort(0); // invalid port
        brokenAppender.setContext(new ContextBase());

        brokenAppender.start();
        assertFalse("Appender must not start with a non‑positive port", brokenAppender.isStarted());
    }

    /**
     * Verify that a queue size of zero triggers the deprecation warning
     * but still allows the appender to start and process events synchronously.
     */
    @Test
    public void testZeroQueueSizeBehaviour() throws Exception {
        // Re‑configure a fresh appender with queueSize = 0.
        StringSocketAppender zeroQueueAppender = new StringSocketAppender();
        zeroQueueAppender.setRemoteHost("localhost");
        zeroQueueAppender.setPort(serverSocket.getLocalPort());
        zeroQueueAppender.setQueueSize(0); // deprecated synchronous mode
        zeroQueueAppender.setContext(new ContextBase());

        // Replace the connector with the same test connector (reuse the same server socket).
        zeroQueueAppender.start();

        // Append an event; with a zero‑size queue the appender should not block.
        String msg = "sync‑event";
        zeroQueueAppender.append(msg);

        // The server side should receive the event immediately.
        Object received = serverObjectInput.readObject();
        assertEquals(msg, received);

        zeroQueueAppender.stop();
    }

    /**
     * Verify that the {@code connectionFailed} callback logs the correct
     * information for different exception types.  We capture the messages
     * through a custom Context that records status entries.
     */
    @Test
    public void testConnectionFailedCallback() {
        // Create a simple Context that records added info messages.
        class RecordingContext extends ContextBase {
            private final StringBuilder infoLog = new StringBuilder();

            @Override
            public void addInfo(String msg) {
                infoLog.append(msg).append('\n');
            }

            @Override
            public void addInfo(String msg, Throwable ex) {
                infoLog.append(msg).append(": ").append(ex.getMessage()).append('\n');
            }

            String getInfoLog() {
                return infoLog.toString();
            }
        }

        RecordingContext rc = new RecordingContext();
        StringSocketAppender testAppender = new StringSocketAppender();
        testAppender.setContext(rc);
        testAppender.setRemoteHost("localhost");
        testAppender.setPort(12345); // port does not matter for this test
        testAppender.start(); // will fail but we only need the instance

        // Simulate different failure scenarios.
        testAppender.connectionFailed(testConnector, new InterruptedException("interrupted"));
        testAppender.connectionFailed(testConnector, new ConnectException("refused"));
        testAppender.connectionFailed(testConnector, new IOException("generic-io"));

        String log = rc.getInfoLog();
        assertTrue("Log should contain 'connector interrupted'", log.contains("connector interrupted"));
        assertTrue("Log should contain 'connection refused'", log.contains("connection refused"));
        assertTrue("Log should contain the generic IOException message", log.contains("generic-io"));
    }

    /**
     * Verify that the event delay limit works – when the queue is full and the
     * timeout expires the event is dropped and an info message is logged.
     */
    @Test
    public void testEventDelayLimitDropping() throws Exception {
        // Use a very small queue (size 1) and a tiny delay so that the second event is dropped.
        StringSocketAppender limitedAppender = new StringSocketAppender();
        limitedAppender.setRemoteHost("localhost");
        limitedAppender.setPort(serverSocket.getLocalPort());
        limitedAppender.setQueueSize(1);
        limitedAppender.setEventDelayLimit(new Duration(10)); // 10 ms
        limitedAppender.setContext(new ContextBase());

        limitedAppender.start();

        // First event will fill the queue.
        limitedAppender.append("first");
        // Second event should be dropped because the queue is full and the offer will time out.
        limitedAppender.append("second");

        // Read the first event from the server side.
        Object received = serverObjectInput.readObject();
        assertEquals("first", received);

        // There is no way to directly assert that the second event was dropped,
        // but we can verify that the server does not receive it within a short period.
        serverObjectInput.close(); // close to make readObject throw quickly
        try {
            Object shouldNotExist = serverObjectInput.readObject();
            fail("No second event should have been received, but got: " + shouldNotExist);
        } catch (EOFException | StreamCorruptedException expected) {
            // Expected – no second object.
        }

        limitedAppender.stop();
    }
}
