package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.net.ConnectException;
import java.net.InetAddress;
import java.net.Socket;
import java.net.SocketException;
import java.util.concurrent.BlockingDeque;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicInteger;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AbstractSocketAppenderTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * used for testing.
     */
    private static class TestAppender extends AbstractSocketAppender<String> {

        private final TestObjectWriterFactory writerFactory;
        private final TestSocket testSocket;
        private final TestConnector testConnector;

        TestAppender(TestSocket socket, TestObjectWriterFactory writerFactory) {
            super(new QueueFactory(), writerFactory);
            this.testSocket = socket;
            this.writerFactory = writerFactory;
            this.testConnector = new TestConnector(socket);
        }

        @Override
        protected void postProcessEvent(String event) {
            // no-op for tests
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            return event -> event; // String is already Serializable
        }

        @Override
        protected SocketConnector newConnector(InetAddress address, int port, long initialDelay, long retryDelay) {
            // Return our test connector that supplies the pre‑created socket.
            testConnector.setExceptionHandler(this);
            testConnector.setSocketFactory(getSocketFactory());
            return testConnector;
        }

        // expose the Future task for the test so we can wait for termination
        Future<?> getTask() throws Exception {
            Field taskField = AbstractSocketAppender.class.getDeclaredField("task");
            taskField.setAccessible(true);
            return (Future<?>) taskField.get(this);
        }

        // expose the internal deque for assertions (only for testing)
        @SuppressWarnings("unchecked")
        BlockingDeque<String> getDeque() throws Exception {
            Field dequeField = AbstractSocketAppender.class.getDeclaredField("deque");
            dequeField.setAccessible(true);
            return (BlockingDeque<String>) dequeField.get(this);
        }

        // expose the peerId (used in log messages)
        String getPeerId() throws Exception {
            Field peerIdField = AbstractSocketAppender.class.getDeclaredField("peerId");
            peerIdField.setAccessible(true);
            return (String) peerIdField.get(this);
        }
    }

    /**
     * Simple {@link Socket} implementation that writes to an in‑memory
     * {@link ByteArrayOutputStream}.  Only the methods used by the appender
     * are overridden.
     */
    private static class TestSocket extends Socket {
        private final ByteArrayOutputStream baos = new ByteArrayOutputStream();
        private int soTimeout = 0;
        private volatile boolean closed = false;

        @Override
        public OutputStream getOutputStream() {
            return baos;
        }

        @Override
        public void setSoTimeout(int timeout) {
            this.soTimeout = timeout;
        }

        @Override
        public void close() {
            closed = true;
        }

        public byte[] getBytes() {
            return baos.toByteArray();
        }

        public boolean isClosed() {
            return closed;
        }
    }

    /**
     * {@link SocketConnector} implementation used by the test appender.
     * The first call to {@link #call()} returns the supplied socket,
     * subsequent calls return {@code null} to make the background thread exit.
     */
    private static class TestConnector implements SocketConnector {
        private final Socket socket;
        private boolean firstCall = true;
        private ExceptionHandler handler;
        private SocketFactory socketFactory;

        TestConnector(Socket socket) {
            this.socket = socket;
        }

        @Override
        public Socket call() throws InterruptedException {
            if (firstCall) {
                firstCall = false;
                return socket;
            }
            // returning null signals that no further connection can be established
            return null;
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

    /**
     * {@link ObjectWriterFactory} that returns a writer capable of throwing an
     * {@link IOException} on the first write call (to test the retry logic).
     */
    private static class TestObjectWriterFactory extends ObjectWriterFactory {
        private final TestSocket socket;
        private final AtomicInteger writeCounter = new AtomicInteger(0);

        TestObjectWriterFactory(TestSocket socket) {
            this.socket = socket;
        }

        @Override
        public AutoFlushingObjectWriter newAutoFlushingObjectWriter(OutputStream outputStream) throws IOException {
            // Return a custom writer that delegates to ObjectOutputStream but can fail once.
            return new AutoFlushingObjectWriter() {
                private final ObjectOutputStream oos = new ObjectOutputStream(outputStream);

                @Override
                public void write(Object object) throws IOException {
                    if (writeCounter.getAndIncrement() == 0) {
                        // Simulate a failure on the first attempt.
                        throw new IOException("simulated write failure");
                    }
                    oos.writeObject(object);
                    oos.flush();
                }
            };
        }
    }

    private TestSocket testSocket;
    private TestObjectWriterFactory writerFactory;
    private TestAppender appender;

    @Before
    public void setUp() {
        testSocket = new TestSocket();
        writerFactory = new TestObjectWriterFactory(testSocket);
        appender = new TestAppender(testSocket, writerFactory);
        // Provide a minimal context (required by AppenderBase)
        Context context = new ContextBase();
        appender.setContext(context);
        // Configure mandatory properties
        appender.setRemoteHost("localhost");
        appender.setPort(12345);
        appender.setQueueSize(2); // small non‑zero queue
        appender.setEventDelayLimit(new Duration(200)); // 200 ms timeout
    }

    @After
    public void tearDown() {
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    @Test
    public void testSettersAndGetters() {
        appender.setRemoteHost("example.org");
        assertEquals("example.org", appender.getRemoteHost());

        appender.setPort(9999);
        assertEquals(9999, appender.getPort());

        Duration dur = new Duration(5000);
        appender.setReconnectionDelay(dur);
        assertEquals(dur, appender.getReconnectionDelay());

        appender.setQueueSize(10);
        assertEquals(10, appender.getQueueSize());

        Duration evDur = new Duration(50);
        appender.setEventDelayLimit(evDur);
        assertEquals(evDur, appender.getEventDelayLimit());
    }

    @Test
    public void testStartInitialisesComponents() throws Exception {
        appender.start();

        assertTrue("Appender should be started", appender.isStarted());

        // Verify that the deque has been created with the configured size
        BlockingDeque<String> deque = appender.getDeque();
        assertNotNull("Deque should be initialised", deque);
        assertEquals(2, deque.remainingCapacity() + deque.size());

        // Verify that the peer identifier contains host and port
        String peerId = appender.getPeerId();
        assertTrue(peerId.contains("localhost"));
        assertTrue(peerId.contains("12345"));
    }

    @Test
    public void testAppendAndDispatchWritesToSocket() throws Exception {
        appender.start();

        // Append a single event; the background thread should write it to the socket.
        appender.append("first-event");

        // Wait for the background task to finish (it will terminate after processing the event)
        Future<?> task = appender.getTask();
        task.get(2, TimeUnit.SECONDS); // will throw if not completed

        // Verify that something was written to the socket (the simulated failure is retried)
        byte[] data = testSocket.getBytes();
        assertTrue("Data should have been written to the socket", data.length > 0);
        assertTrue("Socket should have been closed after processing", testSocket.isClosed());
    }

    @Test
    public void testEventDroppedWhenQueueFull() throws Exception {
        // Queue size 1, very short delay so the second event will be dropped.
        appender.setQueueSize(1);
        appender.setEventDelayLimit(new Duration(10)); // 10 ms
        appender.start();

        // First event occupies the queue.
        appender.append("event-1");
        // Second event should be dropped because the queue is full and the timeout expires.
        appender.append("event-2");

        // Allow background thread to process the first event.
        Future<?> task = appender.getTask();
        task.get(2, TimeUnit.SECONDS);

        // Verify that only the first event reached the socket.
        String written = new String(testSocket.getBytes(), "UTF-8");
        assertTrue("First event should be present", written.contains("event-1"));
        assertFalse("Second event should have been dropped", written.contains("event-2"));
    }

    @Test
    public void testWriteFailureTriggersRetryLogic() throws Exception {
        // The TestObjectWriterFactory is configured to fail on the first write.
        appender.start();

        appender.append("retry-event");

        // Wait for processing to finish.
        Future<?> task = appender.getTask();
        task.get(2, TimeUnit.SECONDS);

        // The event should eventually be written after the retry.
        byte[] data = testSocket.getBytes();
        assertTrue("Data should be written after retry", data.length > 0);
    }

    @Test
    public void testConnectionFailedHandler() {
        // The handler simply logs info; we only verify that it does not throw.
        Exception connectEx = new ConnectException("refused");
        Exception otherEx = new SocketException("some socket problem");
        Exception interruptedEx = new InterruptedException("interrupted");

        // No need for a running appender – we can invoke the method directly.
        appender.connectionFailed(null, connectEx);
        appender.connectionFailed(null, otherEx);
        appender.connectionFailed(null, interruptedEx);
        // If no exception propagates, the test passes.
    }
}
