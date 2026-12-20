package ch.qos.logback.core.net;
import ch.qos.logback.core.net.SocketConnector.ExceptionHandler;


import ch.qos.logback.core.util.DelayStrategy;
import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.net.InetAddress;
import java.net.Socket;
import java.net.SocketFactory;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit‑4 test suite for {@link DefaultSocketConnector}.
 *
 * The tests cover:
 * <ul>
 *   <li>Successful connection on the first attempt.</li>
 *   <li>Retry logic after a failure.</li>
 *   <li>Default {@link ExceptionHandler} behaviour (printing to {@code System.out}).</li>
 *   <li>Interruption handling – the connector should stop looping and return {@code null}.</li>
 *   <li>Verification that a custom {@link DelayStrategy} is consulted.</li>
 *   <li>Behaviour of {@link FixedDelay} itself.</li>
 * </ul>
 *
 * No external mocking frameworks are used for library types – we create
 * concrete test implementations of {@link SocketFactory}, {@link ExceptionHandler}
 * and {@link DelayStrategy}.
 */
public class DefaultSocketConnectorTest {

    /* -------------------------------------------------------------
     * Helper implementations used by the tests
     * ------------------------------------------------------------- */

    /** Simple {@link SocketFactory} that either always succeeds or always fails. */
    private static class DummySocketFactory extends SocketFactory {
        private final boolean succeed;
        private int createCalls = 0;

        DummySocketFactory(boolean succeed) {
            this.succeed = succeed;
        }

        @Override
        public Socket createSocket(InetAddress host, int port) throws IOException {
            createCalls++;
            if (succeed) {
                // Return a plain, unconnected socket – sufficient for the test.
                return new Socket();
            } else {
                throw new IOException("forced failure");
            }
        }

        // The other createSocket overloads are not used by DefaultSocketConnector.
        @Override public Socket createSocket(String host, int port) throws IOException { throw new UnsupportedOperationException(); }
        @Override public Socket createSocket(String host, int port, InetAddress localHost, int localPort) throws IOException { throw new UnsupportedOperationException(); }
        @Override public Socket createSocket(InetAddress host, int port, InetAddress localHost, int localPort) throws IOException { throw new UnsupportedOperationException(); }

        int getCreateCalls() {
            return createCalls;
        }
    }

    /** {@link SocketFactory} that fails a given number of times before succeeding. */
    private static class FlakySocketFactory extends SocketFactory {
        private final int failuresBeforeSuccess;
        private int attempts = 0;

        FlakySocketFactory(int failuresBeforeSuccess) {
            this.failuresBeforeSuccess = failuresBeforeSuccess;
        }

        @Override
        public Socket createSocket(InetAddress host, int port) throws IOException {
            attempts++;
            if (attempts <= failuresBeforeSuccess) {
                throw new IOException("forced failure #" + attempts);
            }
            return new Socket(); // succeed
        }

        // Unused overloads.
        @Override public Socket createSocket(String host, int port) throws IOException { throw new UnsupportedOperationException(); }
        @Override public Socket createSocket(String host, int port, InetAddress localHost, int localPort) throws IOException { throw new UnsupportedOperationException(); }
        @Override public Socket createSocket(InetAddress host, int port, InetAddress localHost, int localPort) throws IOException { throw new UnsupportedOperationException(); }

        int getAttempts() {
            return attempts;
        }
    }

    /** Simple {@link ExceptionHandler} that records how many times it has been invoked. */
    private static class RecordingExceptionHandler implements ExceptionHandler {
        private int calls = 0;

        @Override
        public void connectionFailed(SocketConnector connector, Exception ex) {
            calls++;
        }

        int getCalls() {
            return calls;
        }
    }

    /** {@link DelayStrategy} that returns a fixed delay and records calls to {@link #nextDelay()}. */
    private static class RecordingDelayStrategy implements DelayStrategy {
        private final long delay;
        private int calls = 0;

        RecordingDelayStrategy(long delay) {
            this.delay = delay;
        }

        @Override
        public long nextDelay() {
            calls++;
            return delay;
        }

        int getCalls() {
            return calls;
        }
    }

    /* -------------------------------------------------------------
     * Actual test cases
     * ------------------------------------------------------------- */

    @Test
    public void testSuccessfulConnectionFirstAttempt() throws Exception {
        InetAddress address = InetAddress.getByName("127.0.0.1");
        int port = 12345;

        DummySocketFactory socketFactory = new DummySocketFactory(true);
        RecordingExceptionHandler exceptionHandler = new RecordingExceptionHandler();
        DelayStrategy delayStrategy = new FixedDelay(0, 0);

        DefaultSocketConnector connector = new DefaultSocketConnector(address, port, delayStrategy);
        connector.setSocketFactory(socketFactory);
        connector.setExceptionHandler(exceptionHandler);

        Socket socket = connector.call();

        assertNotNull("Socket should be returned on first attempt", socket);
        assertEquals("SocketFactory should be called exactly once", 1, socketFactory.getCreateCalls());
        assertEquals("ExceptionHandler must not be invoked on success", 0, exceptionHandler.getCalls());
    }

    @Test
    public void testRetryAfterFailure() throws Exception {
        InetAddress address = InetAddress.getByName("127.0.0.1");
        int port = 12345;

        // Fail once, then succeed.
        FlakySocketFactory socketFactory = new FlakySocketFactory(1);
        RecordingExceptionHandler exceptionHandler = new RecordingExceptionHandler();
        DelayStrategy delayStrategy = new FixedDelay(0, 0);

        DefaultSocketConnector connector = new DefaultSocketConnector(address, port, delayStrategy);
        connector.setSocketFactory(socketFactory);
        connector.setExceptionHandler(exceptionHandler);

        Socket socket = connector.call();

        assertNotNull("Socket should be returned after retry", socket);
        assertEquals("Two attempts should have been made (1 failure + 1 success)", 2, socketFactory.getAttempts());
        assertEquals("ExceptionHandler must have been invoked once", 1, exceptionHandler.getCalls());
    }

    @Test
    public void testDefaultExceptionHandlerPrintsToSystemOut() throws Exception {
        InetAddress address = InetAddress.getByName("127.0.0.1");
        int port = 12345;

        // Force a failure and *do not* set a custom ExceptionHandler.
        DummySocketFactory socketFactory = new DummySocketFactory(false);
        DelayStrategy delayStrategy = new FixedDelay(0, 0);

        // Capture System.out
        ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(capturedOut));

        try {
            DefaultSocketConnector connector = new DefaultSocketConnector(address, port, delayStrategy);
            connector.setSocketFactory(socketFactory); // leave exceptionHandler null -> default used

            Socket socket = connector.call();

            assertNull("Socket should be null because creation always fails", socket);
            String output = capturedOut.toString();
            assertThat("Default ConsoleExceptionHandler should print the exception",
                    output, containsString("java.io.IOException"));
        } finally {
            System.setOut(originalOut);
        }
    }

    @Test
    public void testCallInterruptedReturnsNull() throws Exception {
        InetAddress address = InetAddress.getByName("127.0.0.1");
        int port = 12345;

        // Always fail, but we will interrupt the thread.
        DummySocketFactory socketFactory = new DummySocketFactory(false);
        DelayStrategy delayStrategy = new FixedDelay(100, 100); // non‑zero delay to give us time to interrupt
        RecordingExceptionHandler exceptionHandler = new RecordingExceptionHandler();

        DefaultSocketConnector connector = new DefaultSocketConnector(address, port, delayStrategy);
        connector.setSocketFactory(socketFactory);
        connector.setExceptionHandler(exceptionHandler);

        Thread worker = new Thread(() -> {
            try {
                Socket s = connector.call();
                assertNull("Interrupted call should return null", s);
            } catch (InterruptedException e) {
                fail("InterruptedException should not be thrown – the loop stops via Thread.isInterrupted()");
            }
        });

        worker.start();
        // Allow the thread to enter the retry loop.
        Thread.sleep(50);
        worker.interrupt();
        worker.join(2000);
        assertFalse("Worker thread should have terminated after interruption", worker.isAlive());
    }

    @Test
    public void testCustomDelayStrategyIsConsulted() throws Exception {
        InetAddress address = InetAddress.getByName("127.0.0.1");
        int port = 12345;

        DummySocketFactory socketFactory = new DummySocketFactory(false);
        RecordingDelayStrategy delayStrategy = new RecordingDelayStrategy(0);
        RecordingExceptionHandler exceptionHandler = new RecordingExceptionHandler();

        DefaultSocketConnector connector = new DefaultSocketConnector(address, port, delayStrategy);
        connector.setSocketFactory(socketFactory);
        connector.setExceptionHandler(exceptionHandler);

        Socket socket = connector.call();

        assertNull("Socket should be null because factory always fails", socket);
        // The loop will call nextDelay() after the first failure before checking interruption.
        assertEquals("DelayStrategy.nextDelay() should have been called exactly once", 1, delayStrategy.getCalls());
    }

    @Test
    public void testFixedDelaySequence() {
        // initialDelay = 10, subsequentDelay = 20
        FixedDelay fixedDelay = new FixedDelay(10, 20);
        assertEquals("First call should return initialDelay", 10, fixedDelay.nextDelay());
        assertEquals("Second call should return retryDelay", 20, fixedDelay.nextDelay());
        // Subsequent calls keep returning the retryDelay
        assertEquals("Third call should keep returning retryDelay", 20, fixedDelay.nextDelay());
    }
}
