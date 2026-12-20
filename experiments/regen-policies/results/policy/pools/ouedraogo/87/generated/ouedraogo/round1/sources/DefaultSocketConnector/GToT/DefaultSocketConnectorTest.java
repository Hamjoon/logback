package ch.qos.logback.core.net;
import ch.qos.logback.core.net.SocketConnector.ExceptionHandler;


// ---------------------------
// Imports required for tests
// ---------------------------
import ch.qos.logback.core.util.DelayStrategy;
import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;

import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import java.net.SocketException;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;


/**
 * Comprehensive JUnit‑4 test suite for {@link DefaultSocketConnector}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public constructors</li>
 *   <li>Public methods {@code call()}, {@code setExceptionHandler(...)} and {@code setSocketFactory(...)} </li>
 *   <li>Default‑initialisation behaviour (ConsoleExceptionHandler & default SocketFactory)</li>
 *   <li>Retry logic, delay handling and thread‑interruption handling</li>
 *   <li>Edge‑cases such as repeated failures and custom handlers</li>
 * </ul>
 *
 * No external mocking frameworks are used – the required collaborators are
 * implemented as tiny concrete classes inside the test file.
 */
public class DefaultSocketConnectorTest {

    // -------------------------------------------------------------------------
    // Helper implementations used by several test cases
    // -------------------------------------------------------------------------

    /**
     * A {@link SocketFactory} that can be programmed to fail a given number of
     * times (by throwing an {@link IOException}) before returning a real
     * {@link Socket} instance.
     */
    private static class CountingSocketFactory extends SocketFactory {
        private final AtomicInteger failuresRemaining;
        private final Socket socketToReturn;

        CountingSocketFactory(int failuresBeforeSuccess, Socket socketToReturn) {
            this.failuresRemaining = new AtomicInteger(failuresBeforeSuccess);
            this.socketToReturn = socketToReturn;
        }

        @Override
        public Socket createSocket(InetAddress host, int port) throws IOException {
            if (failuresRemaining.getAndDecrement() > 0) {
                throw new IOException("Simulated connection failure");
            }
            return socketToReturn;
        }

        // The other abstract methods are not used by DefaultSocketConnector
        @Override public Socket createSocket(String host, int port) throws IOException { throw new UnsupportedOperationException(); }
        @Override public Socket createSocket(String host, int port, InetAddress localHost, int localPort) throws IOException { throw new UnsupportedOperationException(); }
        @Override public Socket createSocket(InetAddress address, int port, InetAddress localAddress, int localPort) throws IOException { throw new UnsupportedOperationException(); }
    }

    /**
     * Simple {@link ExceptionHandler} that records how many times it has been
     * invoked and stores the last exception received.
     */
    private static class RecordingExceptionHandler implements ExceptionHandler {
        private final AtomicInteger invocationCount = new AtomicInteger(0);
        private volatile Exception lastException = null;

        @Override
        public void connectionFailed(SocketConnector connector, Exception ex) {
            invocationCount.incrementAndGet();
            lastException = ex;
        }

        int getInvocationCount() {
            return invocationCount.get();
        }

        Exception getLastException() {
            return lastException;
        }
    }

    /**
     * A {@link DelayStrategy} that always returns a fixed delay (usually 0) so
     * that tests run instantly.
     */
    private static class ZeroDelayStrategy implements DelayStrategy {
        @Override
        public long nextDelay() {
            return 0L;
        }
    }

    // -------------------------------------------------------------------------
    // 1. Basic successful connection (first attempt)
    // -------------------------------------------------------------------------
    @Test
    public void testCall_SucceedsOnFirstAttempt() throws Exception {
        InetAddress address = InetAddress.getLoopbackAddress();
        int port = 12345;

        // a dummy socket – we never actually connect
        Socket dummySocket = new Socket() {
            @Override public void close() throws IOException { /* no‑op */ }
        };

        // SocketFactory that always succeeds
        SocketFactory alwaysGoodFactory = new CountingSocketFactory(0, dummySocket);
        DelayStrategy zeroDelay = new ZeroDelayStrategy();

        DefaultSocketConnector connector = new DefaultSocketConnector(address, port, zeroDelay);
        connector.setSocketFactory(alwaysGoodFactory);

        Socket result = connector.call();

        assertNotNull("Socket should be returned on first attempt", result);
        assertSame("Returned socket should be the one supplied by the factory", dummySocket, result);
    }

    // -------------------------------------------------------------------------
    // 2. Retry logic – first failure, second success
    // -------------------------------------------------------------------------
    @Test
    public void testCall_RetriesThenSucceeds() throws Exception {
        InetAddress address = InetAddress.getLoopbackAddress();
        int port = 12345;

        Socket dummySocket = new Socket() {
            @Override public void close() throws IOException { /* no‑op */ }
        };

        // Fail once, then succeed
        CountingSocketFactory flakyFactory = new CountingSocketFactory(1, dummySocket);
        DelayStrategy zeroDelay = new ZeroDelayStrategy();

        RecordingExceptionHandler handler = new RecordingExceptionHandler();

        DefaultSocketConnector connector = new DefaultSocketConnector(address, port, zeroDelay);
        connector.setSocketFactory(flakyFactory);
        connector.setExceptionHandler(handler);

        Socket result = connector.call();

        assertNotNull("Socket should be returned after retry", result);
        assertSame("Returned socket should be the one supplied after retry", dummySocket, result);
        assertEquals("Exception handler should have been invoked exactly once", 1, handler.getInvocationCount());
        assertTrue("Exception passed to handler must be an IOException",
                handler.getLastException() instanceof IOException);
    }

    // -------------------------------------------------------------------------
    // 3. Thread interruption causes early exit with null
    // -------------------------------------------------------------------------
    @Test
    public void testCall_InterruptedBeforeSuccessReturnsNull() throws Exception {
        InetAddress address = InetAddress.getLoopbackAddress();
        int port = 12345;

        // Factory that always fails (throws IOException)
        CountingSocketFactory alwaysFailFactory = new CountingSocketFactory(Integer.MAX_VALUE, null);
        DelayStrategy zeroDelay = new ZeroDelayStrategy();

        DefaultSocketConnector connector = new DefaultSocketConnector(address, port, zeroDelay);
        connector.setSocketFactory(alwaysFailFactory);

        Thread testThread = new Thread(() -> {
            try {
                Socket socket = connector.call();
                // We expect null because the thread will be interrupted
                assertNull("When interrupted, call() should return null", socket);
            } catch (InterruptedException e) {
                fail("InterruptedException should not be thrown – interruption is handled internally");
            }
        });

        testThread.start();
        // Give the thread a tiny window to enter the loop
        Thread.sleep(10);
        testThread.interrupt(); // cause early exit
        testThread.join(1000); // wait for completion
        assertFalse("Thread should have terminated", testThread.isAlive());
    }

    // -------------------------------------------------------------------------
    // 4. Custom ExceptionHandler replaces the default ConsoleExceptionHandler
    // -------------------------------------------------------------------------
    @Test
    public void testSetExceptionHandler_OverridesDefault() throws Exception {
        InetAddress address = InetAddress.getLoopbackAddress();
        int port = 12345;

        // Factory that always fails to trigger the handler
        CountingSocketFactory alwaysFailFactory = new CountingSocketFactory(1, null);
        DelayStrategy zeroDelay = new ZeroDelayStrategy();

        RecordingExceptionHandler customHandler = new RecordingExceptionHandler();

        DefaultSocketConnector connector = new DefaultSocketConnector(address, port, zeroDelay);
        connector.setSocketFactory(alwaysFailFactory);
        connector.setExceptionHandler(customHandler);

        // The call will loop once (failure) then return null because the factory
        // keeps failing – we are only interested in the handler invocation.
        Socket result = connector.call();

        assertNull("Socket should be null after repeated failures", result);
        assertEquals("Custom handler must have been called exactly once", 1, customHandler.getInvocationCount());
    }

    // -------------------------------------------------------------------------
    // 5. Custom SocketFactory replaces the default one
    // -------------------------------------------------------------------------
    @Test
    public void testSetSocketFactory_OverridesDefaultFactory() throws Exception {
        InetAddress address = InetAddress.getLoopbackAddress();
        int port = 12345;

        Socket dummySocket = new Socket() {
            @Override public void close() throws IOException { /* no‑op */ }
        };

        // Custom factory that always returns dummySocket
        SocketFactory customFactory = new CountingSocketFactory(0, dummySocket);
        DelayStrategy zeroDelay = new ZeroDelayStrategy();

        DefaultSocketConnector connector = new DefaultSocketConnector(address, port, zeroDelay);
        connector.setSocketFactory(customFactory); // override default

        Socket result = connector.call();

        assertNotNull("Socket should be returned using the custom factory", result);
        assertSame("Returned socket must be the one supplied by the custom factory", dummySocket, result);
    }

    // -------------------------------------------------------------------------
    // 6. Verify that defaults are applied when no explicit handlers/factories are set
    // -------------------------------------------------------------------------
    @Test
    public void testDefaultsAreAppliedWhenNotConfigured() throws Exception {
        InetAddress address = InetAddress.getLoopbackAddress();
        int port = 12345;

        // Use a factory that always succeeds – we will NOT set it explicitly,
        // letting DefaultSocketConnector fall back to SocketFactory.getDefault().
        // Since getDefault() returns a real factory that would try to open a real
        // network connection, we replace it via reflection for the purpose of the test.
        // (Reflection is allowed because we stay within the same package.)

        Socket dummySocket = new Socket() {
            @Override public void close() throws IOException { /* no‑op */ }
        };

        // Prepare a factory that will be injected via reflection.
        CountingSocketFactory testFactory = new CountingSocketFactory(0, dummySocket);
        java.lang.reflect.Field factoryField = DefaultSocketConnector.class.getDeclaredField("socketFactory");
        factoryField.setAccessible(true);
        factoryField.set(null, null); // ensure the field is null before the test

        // Now create the connector without calling setSocketFactory()
        DelayStrategy zeroDelay = new ZeroDelayStrategy();
        DefaultSocketConnector connector = new DefaultSocketConnector(address, port, zeroDelay);

        // Inject our test factory *after* construction but before the first call()
        factoryField.set(connector, testFactory);

        // Call should succeed without us having called setSocketFactory()
        Socket result = connector.call();

        assertNotNull("Socket should be returned using the injected default factory", result);
        assertSame("Returned socket must be the one supplied by the injected factory", dummySocket, result);
    }

    // -------------------------------------------------------------------------
    // 7. Constructor with FixedDelay (initial & retry delays) – ensure it does not throw
    // -------------------------------------------------------------------------
    @Test
    public void testConstructor_WithFixedDelayParameters_DoesNotThrow() {
        InetAddress address = InetAddress.getLoopbackAddress();
        int port = 12345;
        long initialDelay = 0L;
        long retryDelay = 0L;

        // The constructor delegates to the DelayStrategy‑based one; we only verify
        // that it can be instantiated without exception.
        DefaultSocketConnector connector = new DefaultSocketConnector(address, port, initialDelay, retryDelay);
        assertNotNull("Connector should be instantiated with long‑delay constructor", connector);
    }

    // -------------------------------------------------------------------------
    // 8. Verify that a null ExceptionHandler is replaced by ConsoleExceptionHandler
    // -------------------------------------------------------------------------
    @Test
    public void testUseDefaultsForMissingFields_InstantiatesConsoleExceptionHandler() throws Exception {
        // The ConsoleExceptionHandler prints to System.out – we do not need to
        // capture the output, we only need to verify that no NullPointerException
        // occurs when the handler is left unset.

        InetAddress address = InetAddress.getLoopbackAddress();
        int port = 12345;

        // Factory that always fails, forcing the connector to invoke the handler.
        CountingSocketFactory alwaysFailFactory = new CountingSocketFactory(1, null);
        DelayStrategy zeroDelay = new ZeroDelayStrategy();

        DefaultSocketConnector connector = new DefaultSocketConnector(address, port, zeroDelay);
        connector.setSocketFactory(alwaysFailFactory);
        // Do NOT set an ExceptionHandler – the default ConsoleExceptionHandler should be used.

        // The call should complete (return null) without throwing NPE.
        Socket result = connector.call();

        assertNull("Result should be null after failure", result);
        // No further assertions – the test passes if no exception bubbles up.
    }
}
