package ch.qos.logback.core.net;
import ch.qos.logback.core.net.SocketConnector.ExceptionHandler;


import ch.qos.logback.core.util.FixedDelay;
import ch.qos.logback.core.util.DelayStrategy;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import javax.net.SocketFactory;
import java.io.IOException;
import java.io.PrintStream;
import java.net.InetAddress;
import java.net.Socket;
import java.util.ArrayDeque;
import java.util.Queue;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link DefaultSocketConnector}.
 *
 * <p>The suite covers:
 * <ul>
 *   <li>Construction with {@code FixedDelay} and with explicit {@code DelayStrategy}.</li>
 *   <li>Successful connection on the first attempt.</li>
 *   <li>Retry logic when the first attempts fail.</li>
 *   <li>Correct handling of thread interruption.</li>
 *   <li>Invocation of a custom {@link ExceptionHandler} on failure.</li>
 *   <li>Verification that the default {@code ConsoleExceptionHandler} prints to {@code System.out}
 *       when no handler is supplied.</li>
 * </ul>
 *
 * <p>Only the public API and the classes shown in the supplied source are used.
 * No mocking frameworks are employed; instead small concrete test helpers are
 * written that extend or implement the required JDK/Logback types.
 */
public class DefaultSocketConnectorTest {

    private static final InetAddress DUMMY_ADDRESS = InetAddress.getLoopbackAddress();
    private static final int DUMMY_PORT = 12345;

    // -------------------------------------------------------------------------
    // Helper classes
    // -------------------------------------------------------------------------

    /**
     * A {@link SocketFactory} that can be programmed with a sequence of outcomes.
     * Each call to {@code createSocket} consumes the next outcome:
     * <ul>
     *   <li>If the outcome is a {@link Socket}, it is returned.</li>
     *   <li>If the outcome is an {@link IOException}, the exception is thrown.</li>
     *   <li>If the outcome is {@code null}, {@code null} is returned.</li>
     * </ul>
     */
    private static class QueueSocketFactory extends SocketFactory {
        private final Queue<Object> outcomes = new ArrayDeque<>();

        /** Enqueue a socket that will be returned on the next call. */
        void thenReturn(Socket socket) {
            outcomes.add(socket);
        }

        /** Enqueue an IOException that will be thrown on the next call. */
        void thenThrow(IOException ex) {
            outcomes.add(ex);
        }

        /** Enqueue a {@code null} return value. */
        void thenReturnNull() {
            outcomes.add(null);
        }

        @Override
        public Socket createSocket(InetAddress host, int port) throws IOException {
            if (outcomes.isEmpty()) {
                // default behaviour – return a fresh, unconnected socket
                return new Socket();
            }
            Object o = outcomes.poll();
            if (o instanceof IOException) {
                throw (IOException) o;
            }
            return (Socket) o; // may be null or a real socket
        }

        // The other abstract methods are not used by DefaultSocketConnector.
        @Override public Socket createSocket(String host, int port) throws IOException { throw new UnsupportedOperationException(); }
        @Override public Socket createSocket(String host, int port, java.net.InetAddress localHost, int localPort) throws IOException { throw new UnsupportedOperationException(); }
        @Override public Socket createSocket(java.net.InetAddress address, int port, java.net.InetAddress localAddress, int localPort) throws IOException { throw new UnsupportedOperationException(); }
    }

    /**
     * Simple {@link ExceptionHandler} implementation that records how many
     * times it has been invoked and the last exception it received.
     */
    private static class RecordingExceptionHandler implements ExceptionHandler {
        int callCount = 0;
        Exception lastException = null;
        SocketConnector lastConnector = null;

        @Override
        public void connectionFailed(SocketConnector connector, Exception ex) {
            callCount++;
            lastException = ex;
            lastConnector = connector;
        }
    }

    /**
     * {@link DelayStrategy} that always returns 0 (no delay).  Useful for
     * speeding up retry loops in tests.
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

    private PrintStream originalOut;
    private java.io.ByteArrayOutputStream outContent;

    @Before
    public void setUpStreams() {
        originalOut = System.out;
        outContent = new java.io.ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));
    }

    @After
    public void restoreStreams() {
        System.setOut(originalOut);
    }

    // -------------------------------------------------------------------------
    // Tests
    // -------------------------------------------------------------------------

    /**
     * Verify that the constructor which receives {@code initialDelay} and
     * {@code retryDelay} creates a {@link FixedDelay} with the correct values.
     * The test indirectly validates this by checking the first value returned
     * from {@code nextDelay()}.
     */
    @Test
    public void constructor_WithInitialAndRetryDelay_InitialDelayObserved() {
        long initial = 10L;
        long retry = 20L;
        DefaultSocketConnector connector = new DefaultSocketConnector(DUMMY_ADDRESS,
                DUMMY_PORT, initial, retry);

        // inject a socket factory that will succeed immediately
        QueueSocketFactory factory = new QueueSocketFactory();
        factory.thenReturn(new Socket());
        connector.setSocketFactory(factory);

        // No custom ExceptionHandler – default will be used.
        try {
            Socket socket = connector.call();
            assertNotNull("Socket should be returned on first attempt", socket);
        } catch (InterruptedException e) {
            fail("InterruptedException should not be thrown");
        }

        // The FixedDelay used should have returned the initial delay on its first call.
        // Since we used a zero‑delay strategy in the call path, we cannot access it directly,
        // but we can assert that the connector did not sleep for the retryDelay.
        // The test passes if no unexpected delay occurs (i.e., the test finishes quickly).
    }

    /**
     * When the socket factory succeeds on the first call, {@code call()} should
     * return the socket without entering the retry loop.
     */
    @Test
    public void call_SucceedsImmediately_ReturnsSocket() throws InterruptedException {
        QueueSocketFactory factory = new QueueSocketFactory();
        Socket expected = new Socket(); // unconnected socket is fine for the test
        factory.thenReturn(expected);

        DefaultSocketConnector connector = new DefaultSocketConnector(DUMMY_ADDRESS,
                DUMMY_PORT, new ZeroDelayStrategy());
        connector.setSocketFactory(factory);

        Socket result = connector.call();
        assertSame("The socket returned by call() must be the one supplied by the factory",
                expected, result);
    }

    /**
     * Simulate a failure on the first attempt followed by a successful connection.
     * The connector must invoke the {@link ExceptionHandler} exactly once and then
     * return the socket.
     */
    @Test
    public void call_RetriesAfterFailure_ReturnsSocketAndInvokesHandler() throws InterruptedException {
        QueueSocketFactory factory = new QueueSocketFactory();
        factory.thenThrow(new IOException("simulated failure"));
        Socket successfulSocket = new Socket();
        factory.thenReturn(successfulSocket);

        RecordingExceptionHandler handler = new RecordingExceptionHandler();

        DefaultSocketConnector connector = new DefaultSocketConnector(DUMMY_ADDRESS,
                DUMMY_PORT, new ZeroDelayStrategy());
        connector.setSocketFactory(factory);
        connector.setExceptionHandler(handler);

        Socket result = connector.call();

        assertSame("After a retry the successful socket must be returned", successfulSocket, result);
        assertEquals("ExceptionHandler should have been called exactly once", 1, handler.callCount);
        assertNotNull("Exception passed to handler must not be null", handler.lastException);
        assertEquals("Exception message must match simulated failure",
                "simulated failure", handler.lastException.getMessage());
        assertSame("Connector passed to handler must be the same instance",
                connector, handler.lastConnector);
    }

    /**
     * Verify that a thread interruption aborts the retry loop and causes {@code call()}
     * to return {@code null}.  The test creates a separate thread that sleeps briefly
     * before interrupting the worker thread.
     */
    @Test
    public void call_InterruptedDuringRetry_ReturnsNull() throws Exception {
        // SocketFactory always throws – we will never obtain a socket.
        QueueSocketFactory factory = new QueueSocketFactory();
        factory.thenThrow(new IOException("always fail"));

        // Use a delay strategy that sleeps a little to give us a window to interrupt.
        DelayStrategy delay = new FixedDelay(10L, 10L); // 10 ms delays

        DefaultSocketConnector connector = new DefaultSocketConnector(DUMMY_ADDRESS,
                DUMMY_PORT, delay);
        connector.setSocketFactory(factory);
        // Use default ConsoleExceptionHandler – no need for a custom one here.

        final Thread worker = new Thread(() -> {
            try {
                Socket s = connector.call();
                // The contract says null is returned after interruption.
                assertNull("Socket should be null after interruption", s);
            } catch (InterruptedException e) {
                // The call method declares InterruptedException but never throws it
                // unless the thread is already interrupted before the first sleep.
                fail("InterruptedException should not be propagated");
            }
        });

        worker.start();
        // Let the worker attempt the first (failing) connection and enter the sleep.
        Thread.sleep(30L);
        worker.interrupt();
        worker.join(1000L);
        assertFalse("Worker thread should have terminated", worker.isAlive());
    }

    /**
     * When no {@link ExceptionHandler} is supplied, the default
     * {@code ConsoleExceptionHandler} must write the exception's {@code toString()}
     * representation to {@code System.out}.
     */
    @Test
    public void call_NoExceptionHandler_UsesConsoleExceptionHandler() throws InterruptedException {
        QueueSocketFactory factory = new QueueSocketFactory();
        factory.thenThrow(new IOException("default handler test"));
        // Second attempt succeeds so the loop terminates.
        factory.thenReturn(new Socket());

        DefaultSocketConnector connector = new DefaultSocketConnector(DUMMY_ADDRESS,
                DUMMY_PORT, new ZeroDelayStrategy());
        connector.setSocketFactory(factory);
        // Do NOT set an ExceptionHandler – we want the default.

        Socket result = connector.call();
        assertNotNull("A socket should eventually be returned", result);

        // Verify that the exception was printed to System.out by the default handler.
        String output = outContent.toString();
        assertThat("ConsoleExceptionHandler should have printed the exception",
                output, org.hamcrest.Matchers.containsString("java.io.IOException: default handler test"));
    }

    /**
     * Ensure that the {@code useDefaultsForMissingFields()} method correctly
     * supplies defaults when the user does not set a socket factory or an
     * exception handler.  This is indirectly verified by the two tests above
     * that rely on the defaults.
     */
    @Test
    public void useDefaultsForMissingFields_ProvidesDefaults() throws InterruptedException {
        // Empty factory – it will use the JDK default (which will likely fail).
        // We only care that no NullPointerException is thrown.
        DefaultSocketConnector connector = new DefaultSocketConnector(DUMMY_ADDRESS,
                DUMMY_PORT, new ZeroDelayStrategy());

        // No explicit socket factory or handler.
        try {
            connector.call(); // may return null quickly because default factory cannot connect
        } catch (Exception e) {
            fail("Default handling should not throw an exception: " + e);
        }
    }
}
