package ch.qos.logback.core.net;
import ch.qos.logback.core.net.SocketConnector.ExceptionHandler;


import ch.qos.logback.core.util.DelayStrategy;
import ch.qos.logback.core.util.FixedDelay;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import javax.net.SocketFactory;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.Socket;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link DefaultSocketConnector}.
 *
 * <p>Public methods extracted from {@code DefaultSocketConnector}:</p>
 * <pre>
 *   public Socket call() throws InterruptedException
 *   public void setExceptionHandler(ExceptionHandler exceptionHandler)
 *   public void setSocketFactory(SocketFactory socketFactory)
 * </pre>
 *
 * The tests cover normal behaviour, retry logic, interruption handling,
 * default‑field initialisation and the custom setters.
 */
public class DefaultSocketConnectorTest {

    private InetAddress loopback;
    private DelayStrategy zeroDelay;

    @Before
    public void setUp() throws Exception {
        loopback = InetAddress.getLoopbackAddress();
        zeroDelay = new DelayStrategy() {
            @Override public long nextDelay() { return 0L; }
        };
    }

    @After
    public void tearDown() throws Exception {
        // Ensure the interrupt flag does not leak to other tests
        Thread.interrupted();
    }

    /**
     * Helper {@link SocketFactory} that returns a pre‑constructed socket.
     */
    private static class FixedSocketFactory extends SocketFactory {
        private final Socket socket;
        private final IOException exceptionToThrow;
        private int callCount = 0;

        FixedSocketFactory(Socket socket) {
            this.socket = socket;
            this.exceptionToThrow = null;
        }

        FixedSocketFactory(IOException exceptionToThrow) {
            this.socket = null;
            this.exceptionToThrow = exceptionToThrow;
        }

        @Override public Socket createSocket(String host, int port) throws IOException {
            throw new UnsupportedOperationException("Not used in tests");
        }

        @Override public Socket createSocket(InetAddress host, int port) throws IOException {
            callCount++;
            if (exceptionToThrow != null) {
                throw exceptionToThrow;
            }
            return socket;
        }

        @Override public Socket createSocket(String host, int port,
                                             java.net.InetAddress localHost, int localPort) throws IOException {
            throw new UnsupportedOperationException("Not used in tests");
        }

        @Override public Socket createSocket(java.net.InetAddress address, int port,
                                             java.net.InetAddress localAddress, int localPort) throws IOException {
            throw new UnsupportedOperationException("Not used in tests");
        }

        int getCallCount() { return callCount; }
    }

    /**
     * Simple {@link ExceptionHandler} that records whether it has been invoked.
     */
    private static class RecordingExceptionHandler implements ExceptionHandler {
        private int invocationCount = 0;
        private Exception lastException = null;

        @Override
        public void connectionFailed(SocketConnector connector, Exception ex) {
            invocationCount++;
            lastException = ex;
        }

        int getInvocationCount() { return invocationCount; }
        Exception getLastException() { return lastException; }
    }

    // -------------------------------------------------------------------------
    // 1. Basic successful connection (no retries, no exceptions)
    // -------------------------------------------------------------------------
    @Test
    public void testCallSuccessfulImmediate() throws Exception {
        Socket dummySocket = new Socket(); // unconnected socket is fine for the test
        FixedSocketFactory factory = new FixedSocketFactory(dummySocket);
        RecordingExceptionHandler handler = new RecordingExceptionHandler();

        DefaultSocketConnector connector = new DefaultSocketConnector(loopback, 12345, zeroDelay);
        connector.setSocketFactory(factory);
        connector.setExceptionHandler(handler);

        Socket result = connector.call();

        assertNotNull("Socket should be returned", result);
        assertSame("Returned socket must be the one supplied by the factory", dummySocket, result);
        assertEquals("Exception handler must not be invoked on success", 0, handler.getInvocationCount());
        assertEquals("Factory should be called exactly once", 1, factory.getCallCount());
    }

    // -------------------------------------------------------------------------
    // 2. Retry after a failure (first call throws IOException, second succeeds)
    // -------------------------------------------------------------------------
    @Test
    public void testCallRetriesAfterFailure() throws Exception {
        // First call throws, second call returns a socket
        Socket goodSocket = new Socket();
        FixedSocketFactory factory = new FixedSocketFactory(goodSocket) {
            private boolean firstCall = true;
            @Override public Socket createSocket(InetAddress host, int port) throws IOException {
                if (firstCall) {
                    firstCall = false;
                    throw new IOException("simulated failure");
                }
                return super.createSocket(host, port);
            }
        };
        RecordingExceptionHandler handler = new RecordingExceptionHandler();

        DefaultSocketConnector connector = new DefaultSocketConnector(loopback, 12345, zeroDelay);
        connector.setSocketFactory(factory);
        connector.setExceptionHandler(handler);

        Socket result = connector.call();

        assertNotNull("Socket should be returned after retry", result);
        assertSame("Returned socket must be the one supplied by the factory", goodSocket, result);
        assertEquals("Exception handler must be invoked exactly once", 1, handler.getInvocationCount());
        assertEquals("Factory must be called twice (failure + success)", 2, factory.getCallCount());
        assertTrue("Exception passed to handler must be an IOException",
                handler.getLastException() instanceof IOException);
    }

    // -------------------------------------------------------------------------
    // 3. Thread interruption before any successful connection
    // -------------------------------------------------------------------------
    @Test
    public void testCallInterruptedBeforeAttempt() throws Exception {
        // Factory would normally succeed, but we interrupt the thread first.
        FixedSocketFactory factory = new FixedSocketFactory(new Socket());
        RecordingExceptionHandler handler = new RecordingExceptionHandler();

        DefaultSocketConnector connector = new DefaultSocketConnector(loopback, 12345, zeroDelay);
        connector.setSocketFactory(factory);
        connector.setExceptionHandler(handler);

        Thread.currentThread().interrupt(); // set the interrupt flag

        Socket result = connector.call();

        assertNull("When interrupted, call() should return null", result);
        // No attempt to create a socket should have been made because the loop condition
        // checks the interrupt flag before the first iteration.
        assertEquals("Factory should not be called when interrupted", 0, factory.getCallCount());
    }

    // -------------------------------------------------------------------------
    // 4. Default initialisation (useDefaultsForMissingFields)
    // -------------------------------------------------------------------------
    @Test
    public void testDefaultsAreAppliedWhenFieldsAreMissing() throws Exception {
        // Do NOT set exceptionHandler or socketFactory – let the connector initialise defaults.
        // Use a factory that always throws IOException so that we can finish the call()
        // without opening a real network socket.
        FixedSocketFactory failingFactory = new FixedSocketFactory(new IOException("forced failure"));

        DefaultSocketConnector connector = new DefaultSocketConnector(loopback, 12345, zeroDelay);
        connector.setSocketFactory(failingFactory); // only socketFactory is set; handler stays null

        // invoke call() – it will fail, trigger default handler creation and return null
        Socket result = connector.call();

        assertNull("Result should be null because the factory always fails", result);

        // Verify via reflection that the default ConsoleExceptionHandler was created.
        Field handlerField = DefaultSocketConnector.class.getDeclaredField("exceptionHandler");
        handlerField.setAccessible(true);
        Object handlerObj = handlerField.get(connector);
        assertNotNull("Default exception handler must have been created", handlerObj);
        assertTrue("Default handler must be of type ConsoleExceptionHandler",
                handlerObj.getClass().getSimpleName().equals("ConsoleExceptionHandler"));

        // Verify that the socketFactory field is the one we set (no default replacement)
        Field factoryField = DefaultSocketConnector.class.getDeclaredField("socketFactory");
        factoryField.setAccessible(true);
        Object factoryObj = factoryField.get(connector);
        assertSame("SocketFactory should be the one we injected", failingFactory, factoryObj);
    }

    // -------------------------------------------------------------------------
    // 5. setExceptionHandler and setSocketFactory setters work as expected
    // -------------------------------------------------------------------------
    @Test
    public void testSettersReplaceDefaults() throws Exception {
        // Custom handler that records invocations
        RecordingExceptionHandler customHandler = new RecordingExceptionHandler();

        // Custom factory that always throws IOException
        FixedSocketFactory customFactory = new FixedSocketFactory(new IOException("test"));

        DefaultSocketConnector connector = new DefaultSocketConnector(loopback, 12345, zeroDelay);
        connector.setExceptionHandler(customHandler);
        connector.setSocketFactory(customFactory);

        // First call should trigger the custom handler because the factory throws
        Socket result = connector.call();

        assertNull("Result must be null due to factory failure", result);
        assertEquals("Custom handler must be invoked once", 1, customHandler.getInvocationCount());

        // Verify via reflection that the fields hold the objects we set
        Field handlerField = DefaultSocketConnector.class.getDeclaredField("exceptionHandler");
        handlerField.setAccessible(true);
        assertSame("exceptionHandler field must contain the custom handler",
                customHandler, handlerField.get(connector));

        Field factoryField = DefaultSocketConnector.class.getDeclaredField("socketFactory");
        factoryField.setAccessible(true);
        assertSame("socketFactory field must contain the custom factory",
                customFactory, factoryField.get(connector));
    }

    // -------------------------------------------------------------------------
    // 6. Verify that delayStrategy influences the sleep (no real waiting in tests)
    // -------------------------------------------------------------------------
    @Test
    public void testDelayStrategyIsHonouredWithoutBlocking() throws Exception {
        // A delay strategy that records how many times nextDelay() is called.
        class CountingDelay implements DelayStrategy {
            int count = 0;
            @Override public long nextDelay() { count++; return 0L; }
        }
        CountingDelay countingDelay = new CountingDelay();

        // Factory that fails first two attempts then succeeds.
        Socket goodSocket = new Socket();
        FixedSocketFactory factory = new FixedSocketFactory(goodSocket) {
            private int attempts = 0;
            @Override public Socket createSocket(InetAddress host, int port) throws IOException {
                attempts++;
                if (attempts <= 2) {
                    throw new IOException("failure " + attempts);
                }
                return super.createSocket(host, port);
            }
        };
        RecordingExceptionHandler handler = new RecordingExceptionHandler();

        DefaultSocketConnector connector = new DefaultSocketConnector(loopback, 12345, countingDelay);
        connector.setSocketFactory(factory);
        connector.setExceptionHandler(handler);

        Socket result = connector.call();

        assertNotNull("Socket should be returned after retries", result);
        assertEquals("DelayStrategy.nextDelay() should be called twice (after each failure)",
                2, countingDelay.count);
        assertEquals("Exception handler should be invoked twice", 2, handler.getInvocationCount());
    }
}
