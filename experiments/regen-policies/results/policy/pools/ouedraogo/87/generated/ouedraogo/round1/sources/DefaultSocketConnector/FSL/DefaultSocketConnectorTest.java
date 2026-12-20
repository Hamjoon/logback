package ch.qos.logback.core.net;
import ch.qos.logback.core.net.SocketConnector.ExceptionHandler;


import ch.qos.logback.core.util.DelayStrategy;
import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;

import javax.net.SocketFactory;
import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class DefaultSocketConnectorTest {

    // -----------------------------------------------------------------------
    // Helper classes
    // -----------------------------------------------------------------------

    /** Simple {@link ExceptionHandler} that records every invocation. */
    private static class RecordingExceptionHandler implements ExceptionHandler {
        final List<Exception> received = new ArrayList<>();

        @Override
        public void connectionFailed(SocketConnector connector, Exception ex) {
            received.add(ex);
        }
    }

    /**
     * A {@link SocketFactory} that can be programmed to fail a given number of
     * calls before returning a real {@link Socket}.  The other abstract methods
     * are not used by {@code DefaultSocketConnector} and therefore throw
     * {@link UnsupportedOperationException}.
     */
    private static class FlakySocketFactory extends SocketFactory {
        private final int failuresBeforeSuccess;
        private final AtomicInteger invocationCount = new AtomicInteger(0);
        private final Socket socketToReturn;

        FlakySocketFactory(int failuresBeforeSuccess) {
            this(failuresBeforeSuccess, new Socket());
        }

        FlakySocketFactory(int failuresBeforeSuccess, Socket socketToReturn) {
            this.failuresBeforeSuccess = failuresBeforeSuccess;
            this.socketToReturn = socketToReturn;
        }

        @Override
        public Socket createSocket(InetAddress host, int port) throws IOException {
            int call = invocationCount.incrementAndGet();
            if (call <= failuresBeforeSuccess) {
                throw new IOException("simulated failure " + call);
            }
            return socketToReturn;
        }

        // The following methods are not used by DefaultSocketConnector.
        @Override public Socket createSocket() { throw new UnsupportedOperationException(); }
        @Override public Socket createSocket(String host, int port) { throw new UnsupportedOperationException(); }
        @Override public Socket createSocket(String host, int port,
                                            InetAddress localHost, int localPort) {
            throw new UnsupportedOperationException();
        }
        @Override public Socket createSocket(InetAddress host, int port,
                                            InetAddress localHost, int localPort) {
            throw new UnsupportedOperationException();
        }

        int getInvocationCount() {
            return invocationCount.get();
        }
    }

    // -----------------------------------------------------------------------
    // Tests
    // -----------------------------------------------------------------------

    /**
     * Verify that a successful connection on the first attempt returns a non‑null
     * socket and never invokes the {@link ExceptionHandler}.
     */
    @Test
    public void testSuccessfulConnectionFirstAttempt() throws Exception {
        InetAddress address = InetAddress.getByName("127.0.0.1");
        int port = 12345;

        // SocketFactory that never fails.
        FlakySocketFactory socketFactory = new FlakySocketFactory(0);
        RecordingExceptionHandler handler = new RecordingExceptionHandler();

        // Use a FixedDelay of zero so the test runs instantly.
        DelayStrategy delay = new FixedDelay(0L, 0L);
        DefaultSocketConnector connector =
                new DefaultSocketConnector(address, port, delay);
        connector.setSocketFactory(socketFactory);
        connector.setExceptionHandler(handler);

        Socket socket = connector.call();

        assertNotNull("Socket should be non‑null on first successful attempt", socket);
        assertEquals("SocketFactory should have been called exactly once",
                1, socketFactory.getInvocationCount());
        assertTrue("ExceptionHandler must not have been invoked", handler.received.isEmpty());
    }

    /**
     * Verify that a failure followed by a success results in a single call to the
     * {@link ExceptionHandler} and that the returned socket is the one produced
     * on the successful attempt.
     */
    @Test
    public void testRetryAfterFailure() throws Exception {
        InetAddress address = InetAddress.getByName("127.0.0.1");
        int port = 12346;

        // Fail once, then succeed.
        FlakySocketFactory socketFactory = new FlakySocketFactory(1);
        RecordingExceptionHandler handler = new RecordingExceptionHandler();

        DelayStrategy delay = new FixedDelay(0L, 0L);
        DefaultSocketConnector connector =
                new DefaultSocketConnector(address, port, delay);
        connector.setSocketFactory(socketFactory);
        connector.setExceptionHandler(handler);

        Socket socket = connector.call();

        assertNotNull("Socket should be non‑null after retry succeeds", socket);
        assertEquals("SocketFactory must have been called twice (1 failure + 1 success)",
                2, socketFactory.getInvocationCount());
        assertEquals("ExceptionHandler must have been invoked exactly once",
                1, handler.received.size());
        assertTrue("The exception recorded should be an IOException",
                handler.received.get(0) instanceof IOException);
    }

    /**
     * Verify that when the thread is interrupted the connector aborts the retry
     * loop and returns {@code null}.  The {@link ExceptionHandler} is invoked for
     * each failed attempt that occurs before the interruption.
     */
    @Test
    public void testInterruptedDuringRetry() throws Exception {
        InetAddress address = InetAddress.getByName("127.0.0.1");
        int port = 12347;

        // Always fail.
        FlakySocketFactory socketFactory = new FlakySocketFactory(Integer.MAX_VALUE);
        RecordingExceptionHandler handler = new RecordingExceptionHandler();

        // Zero delay to make the loop spin fast.
        DelayStrategy delay = new FixedDelay(0L, 0L);
        final DefaultSocketConnector connector =
                new DefaultSocketConnector(address, port, delay);
        connector.setSocketFactory(socketFactory);
        connector.setExceptionHandler(handler);

        Thread worker = new Thread(() -> {
            try {
                Socket s = connector.call();
                // The contract says null is returned when interrupted.
                assertNull("Socket should be null after interruption", s);
            } catch (InterruptedException e) {
                // Propagate failure to the test framework.
                throw new RuntimeException(e);
            }
        });

        worker.start();

        // Let the worker make a few attempts, then interrupt.
        Thread.sleep(50); // short but enough for a few iterations
        worker.interrupt();

        // Wait for the thread to finish.
        worker.join(1000);
        assertFalse("Worker thread should have terminated", worker.isAlive());

        // At least one failure must have been reported.
        assertTrue("ExceptionHandler should have been invoked at least once",
                handler.received.size() >= 1);
    }

    /**
     * Verify that if the caller does not provide an {@link ExceptionHandler},
     * the connector falls back to the default {@code ConsoleExceptionHandler}
     * (which simply prints to {@code System.out}).  The test captures the
     * printed output to confirm that the default handler was used.
     */
    @Test
    public void testDefaultExceptionHandlerIsUsedWhenNoneProvided() throws Exception {
        InetAddress address = InetAddress.getByName("127.0.0.1");
        int port = 12348;

        FlakySocketFactory socketFactory = new FlakySocketFactory(1);
        // Do NOT set an ExceptionHandler – we want the default.

        DelayStrategy delay = new FixedDelay(0L, 0L);
        DefaultSocketConnector connector =
                new DefaultSocketConnector(address, port, delay);
        connector.setSocketFactory(socketFactory);

        // Capture System.out.
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        java.io.PrintStream originalOut = System.out;
        System.setOut(new java.io.PrintStream(baos));

        try {
            Socket socket = connector.call();
            assertNotNull(socket);
        } finally {
            System.setOut(originalOut);
        }

        String printed = baos.toString();
        assertTrue("Default ConsoleExceptionHandler should have printed the IOException",
                printed.contains("java.io.IOException: simulated failure 1"));
    }

    /**
     * Verify that calling {@code setSocketFactory} after construction replaces the
     * factory used by the connector.
     */
    @Test
    public void testSetSocketFactoryOverridesDefault() throws Exception {
        InetAddress address = InetAddress.getByName("127.0.0.1");
        int port = 12349;

        // Factory that always fails – we will replace it later.
        FlakySocketFactory failingFactory = new FlakySocketFactory(Integer.MAX_VALUE);
        // Factory that succeeds immediately.
        FlakySocketFactory successFactory = new FlakySocketFactory(0);

        DelayStrategy delay = new FixedDelay(0L, 0L);
        DefaultSocketConnector connector =
                new DefaultSocketConnector(address, port, delay);
        // First set a failing factory.
        connector.setSocketFactory(failingFactory);
        connector.setExceptionHandler(new RecordingExceptionHandler());

        // Replace with a successful factory before calling.
        connector.setSocketFactory(successFactory);

        Socket socket = connector.call();
        assertNotNull("Socket must be obtained from the second (successful) factory", socket);
        assertEquals("Successful factory should have been invoked exactly once",
                1, successFactory.getInvocationCount());
        assertEquals("Failing factory must not have been invoked after replacement",
                0, failingFactory.getInvocationCount());
    }

    /**
     * Verify that {@code setExceptionHandler} replaces any previously set handler,
     * including the default one.
     */
    @Test
    public void testSetExceptionHandlerOverridesDefault() throws Exception {
        InetAddress address = InetAddress.getByName("127.0.0.1");
        int port = 12350;

        FlakySocketFactory socketFactory = new FlakySocketFactory(1);
        RecordingExceptionHandler customHandler = new RecordingExceptionHandler();

        DelayStrategy delay = new FixedDelay(0L, 0L);
        DefaultSocketConnector connector =
                new DefaultSocketConnector(address, port, delay);
        connector.setSocketFactory(socketFactory);
        // Set a custom handler *after* the connector has been created.
        connector.setExceptionHandler(customHandler);

        Socket socket = connector.call();
        assertNotNull(socket);
        // The custom handler must have received exactly one exception.
        assertEquals(1, customHandler.received.size());
    }
}
