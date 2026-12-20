package ch.qos.logback.core.net;
import ch.qos.logback.core.net.SocketConnector.ExceptionHandler;


import ch.qos.logback.core.util.DelayStrategy;
import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import javax.net.SocketFactory;
import java.io.IOException;
import java.io.PrintStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DefaultSocketConnectorTest {

    private static final long NO_DELAY = 0L;

    // -------------------------------------------------------------------------
    // Helper classes
    // -------------------------------------------------------------------------

    /**
     * A {@link SocketFactory} used to simulate a configurable number of failures
     * before a successful socket creation.
     */
    private static class FlakySocketFactory extends SocketFactory {
        private final InetAddress address;
        private final int port;
        private final int failuresBeforeSuccess;
        private int invocationCount = 0;

        FlakySocketFactory(InetAddress address, int port, int failuresBeforeSuccess) {
            this.address = address;
            this.port = port;
            this.failuresBeforeSuccess = failuresBeforeSuccess;
        }

        @Override
        public Socket createSocket(InetAddress host, int port) throws IOException {
            invocationCount++;
            if (invocationCount <= failuresBeforeSuccess) {
                throw new IOException("simulated failure #" + invocationCount);
            }
            // successful creation – use the real Socket constructor
            return new Socket(host, port);
        }

        // The other abstract methods are not used by DefaultSocketConnector.
        @Override public Socket createSocket(String host, int port) { throw new UnsupportedOperationException(); }
        @Override public Socket createSocket(String host, int port, java.net.InetAddress localHost, int localPort) { throw new UnsupportedOperationException(); }
        @Override public Socket createSocket(java.net.InetAddress host, int port, java.net.InetAddress localHost, int localPort) { throw new UnsupportedOperationException(); }

        public int getInvocationCount() {
            return invocationCount;
        }
    }

    /**
     * Simple {@link ExceptionHandler} that records every invocation.
     */
    private static class RecordingExceptionHandler implements ExceptionHandler {
        private final List<Exception> recorded = new ArrayList<>();

        @Override
        public void connectionFailed(SocketConnector connector, Exception ex) {
            recorded.add(ex);
        }

        public int getCallCount() {
            return recorded.size();
        }

        public List<Exception> getRecorded() {
            return recorded;
        }
    }

    /**
     * A {@link DelayStrategy} that always returns zero – useful to keep tests fast.
     */
    private static class ZeroDelayStrategy implements DelayStrategy {
        @Override
        public long nextDelay() {
            return 0L;
        }
    }

    // -------------------------------------------------------------------------
    // Test fixtures
    // -------------------------------------------------------------------------

    private ServerSocket serverSocket;
    private InetAddress loopback;
    private int serverPort;

    @Before
    public void setUp() throws IOException {
        loopback = InetAddress.getLoopbackAddress();
        serverSocket = new ServerSocket(0, 1, loopback);
        serverPort = serverSocket.getLocalPort();
    }

    @After
    public void tearDown() throws IOException {
        if (serverSocket != null && !serverSocket.isClosed()) {
            serverSocket.close();
        }
    }

    // -------------------------------------------------------------------------
    // Tests
    // -------------------------------------------------------------------------

    /**
     * Verify that a successful connection is returned when the default
     * {@link SocketFactory} is used.
     */
    @Test
    public void testSuccessfulConnectionWithDefaultFactory() throws Exception {
        DefaultSocketConnector connector = new DefaultSocketConnector(
                loopback,
                serverPort,
                new FixedDelay(NO_DELAY, NO_DELAY));

        // No custom socket factory – the connector should fall back to the default.
        Socket socket = connector.call();

        assertNotNull("Socket should not be null", socket);
        assertTrue("Socket should be connected", socket.isConnected());

        // Clean‑up
        socket.close();
    }

    /**
     * Verify that the connector retries until a socket can be created.
     * The custom {@link FlakySocketFactory} fails twice before succeeding.
     */
    @Test
    public void testRetryUntilSuccess() throws Exception {
        FlakySocketFactory flakyFactory = new FlakySocketFactory(loopback, serverPort, 2);
        RecordingExceptionHandler handler = new RecordingExceptionHandler();

        DefaultSocketConnector connector = new DefaultSocketConnector(
                loopback,
                serverPort,
                new ZeroDelayStrategy());

        connector.setSocketFactory(flakyFactory);
        connector.setExceptionHandler(handler);

        Socket socket = connector.call();

        assertNotNull("Socket should be obtained after retries", socket);
        assertTrue("Socket must be connected", socket.isConnected());

        // The factory should have been invoked three times (2 failures + 1 success)
        assertEquals(3, flakyFactory.getInvocationCount());

        // The handler must have been called twice – once for each failure.
        assertEquals(2, handler.getCallCount());

        // Clean‑up
        socket.close();
    }

    /**
     * Verify that when no {@link ExceptionHandler} is supplied,
     * the default {@code ConsoleExceptionHandler} writes the exception to {@code System.out}.
     */
    @Test
    public void testDefaultExceptionHandlerWritesToSystemOut() throws Exception {
        // Force a failure by using a socket factory that always throws.
        SocketFactory alwaysFailFactory = new SocketFactory() {
            @Override public Socket createSocket(InetAddress host, int port) throws IOException {
                throw new IOException("forced failure");
            }
            @Override public Socket createSocket(String host, int port) { throw new UnsupportedOperationException(); }
            @Override public Socket createSocket(String host, int port, InetAddress localHost, int localPort) { throw new UnsupportedOperationException(); }
            @Override public Socket createSocket(InetAddress host, int port, InetAddress localHost, int localPort) { throw new UnsupportedOperationException(); }
        };

        // Capture System.out
        PrintStream originalOut = System.out;
        java.io.ByteArrayOutputStream outContent = new java.io.ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        DefaultSocketConnector connector = new DefaultSocketConnector(
                loopback,
                65535, // unlikely to be open
                new FixedDelay(0, 0));
        connector.setSocketFactory(alwaysFailFactory);
        // Do NOT set an exception handler – we want the default one.

        Thread t = new Thread(() -> {
            try {
                // call() will loop; we interrupt after a short pause.
                connector.call();
            } catch (InterruptedException ignored) { }
        });
        t.start();

        // Let it attempt a couple of times, then interrupt.
        Thread.sleep(50);
        t.interrupt();
        t.join();

        // Restore original System.out
        System.setOut(originalOut);

        String output = outContent.toString();
        assertThat("ConsoleExceptionHandler should have printed the exception",
                output, containsString("forced failure"));
    }

    /**
     * Verify that a custom {@link ExceptionHandler} is honoured.
     */
    @Test
    public void testCustomExceptionHandlerIsInvoked() throws Exception {
        // Factory that always fails.
        SocketFactory failingFactory = new SocketFactory() {
            @Override public Socket createSocket(InetAddress host, int port) throws IOException {
                throw new IOException("always fails");
            }
            @Override public Socket createSocket(String host, int port) { throw new UnsupportedOperationException(); }
            @Override public Socket createSocket(String host, int port, InetAddress localHost, int localPort) { throw new UnsupportedOperationException(); }
            @Override public Socket createSocket(InetAddress host, int port, InetAddress localHost, int localPort) { throw new UnsupportedOperationException(); }
        };

        RecordingExceptionHandler handler = new RecordingExceptionHandler();

        DefaultSocketConnector connector = new DefaultSocketConnector(
                loopback,
                12345,
                new FixedDelay(0, 0));
        connector.setSocketFactory(failingFactory);
        connector.setExceptionHandler(handler);

        Thread t = new Thread(() -> {
            try {
                connector.call();
            } catch (InterruptedException ignored) { }
        });
        t.start();

        // Allow a few attempts then stop the thread.
        Thread.sleep(30);
        t.interrupt();
        t.join();

        // At least one failure should have been recorded.
        assertTrue("Custom exception handler should have been called", handler.getCallCount() > 0);
        for (Exception ex : handler.getRecorded()) {
            assertThat(ex.getMessage(), containsString("always fails"));
        }
    }

    /**
     * Verify that the {@link DelayStrategy} influences the waiting time.
     * This test uses a strategy that returns a non‑zero delay and checks that
     * the thread actually sleeps for (approximately) that amount.
     */
    @Test
    public void testDelayStrategyIsRespected() throws Exception {
        // Factory that always fails – we will interrupt after one iteration.
        SocketFactory alwaysFailFactory = new SocketFactory() {
            @Override public Socket createSocket(InetAddress host, int port) throws IOException {
                throw new IOException("fail");
            }
            @Override public Socket createSocket(String host, int port) { throw new UnsupportedOperationException(); }
            @Override public Socket createSocket(String host, int port, InetAddress localHost, int localPort) { throw new UnsupportedOperationException(); }
            @Override public Socket createSocket(InetAddress host, int port, InetAddress localHost, int localPort) { throw new UnsupportedOperationException(); }
        };

        // Delay strategy that returns 100 ms.
        DelayStrategy delayStrategy = new DelayStrategy() {
            @Override public long nextDelay() {
                return 100L;
            }
        };

        DefaultSocketConnector connector = new DefaultSocketConnector(
                loopback,
                12345,
                delayStrategy);
        connector.setSocketFactory(alwaysFailFactory);
        connector.setExceptionHandler(new RecordingExceptionHandler());

        Thread t = new Thread(() -> {
            try {
                connector.call();
            } catch (InterruptedException ignored) { }
        });

        long start = System.currentTimeMillis();
        t.start();

        // Let it attempt once, then interrupt.
        Thread.sleep(50);
        t.interrupt();
        t.join();
        long elapsed = System.currentTimeMillis() - start;

        // Because the delay is 100 ms and we interrupted after ~50 ms,
        // the elapsed time should be at least the delay (the loop sleeps before retry).
        assertTrue("Elapsed time should be >= 100 ms due to delay strategy", elapsed >= 100);
    }

    /**
     * Verify that the setters simply store the supplied objects.
     */
    @Test
    public void testSettersStoreValues() throws Exception {
        DefaultSocketConnector connector = new DefaultSocketConnector(
                loopback,
                serverPort,
                new FixedDelay(0, 0));

        // Custom handler and factory
        RecordingExceptionHandler customHandler = new RecordingExceptionHandler();
        FlakySocketFactory customFactory = new FlakySocketFactory(loopback, serverPort, 0);

        connector.setExceptionHandler(customHandler);
        connector.setSocketFactory(customFactory);

        // Use reflection to verify the private fields have been set.
        java.lang.reflect.Field handlerField = DefaultSocketConnector.class.getDeclaredField("exceptionHandler");
        handlerField.setAccessible(true);
        Object handlerValue = handlerField.get(connector);
        assertSame("ExceptionHandler should be the one set via setter", customHandler, handlerValue);

        java.lang.reflect.Field factoryField = DefaultSocketConnector.class.getDeclaredField("socketFactory");
        factoryField.setAccessible(true);
        Object factoryValue = factoryField.get(connector);
        assertSame("SocketFactory should be the one set via setter", customFactory, factoryValue);
    }
}
