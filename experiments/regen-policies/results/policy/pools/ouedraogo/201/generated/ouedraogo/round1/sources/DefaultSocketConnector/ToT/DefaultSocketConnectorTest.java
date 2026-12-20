package ch.qos.logback.core.net;
import ch.qos.logback.core.net.SocketConnector.ExceptionHandler;


import ch.qos.logback.core.util.DelayStrategy;
import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;

import javax.net.SocketFactory;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.Socket;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class DefaultSocketConnectorTest {

    /**
     * Helper SocketFactory that can be programmed to either return a socket
     * or throw an IOException a given number of times before succeeding.
     */
    private static class ProgrammableSocketFactory extends SocketFactory {
        private final AtomicInteger failuresRemaining;
        private final Socket socketToReturn;

        ProgrammableSocketFactory(int failuresBeforeSuccess, Socket socketToReturn) {
            this.failuresRemaining = new AtomicInteger(failuresBeforeSuccess);
            this.socketToReturn = socketToReturn;
        }

        @Override
        public Socket createSocket(InetAddress host, int port) throws IOException {
            if (failuresRemaining.getAndDecrement() > 0) {
                throw new IOException("simulated connection failure");
            }
            return socketToReturn;
        }

        // The other abstract methods are not used by DefaultSocketConnector
        @Override public Socket createSocket(String host, int port) throws IOException { throw new UnsupportedOperationException(); }
        @Override public Socket createSocket(String host, int port, InetAddress localHost, int localPort) throws IOException { throw new UnsupportedOperationException(); }
        @Override public Socket createSocket(InetAddress address, int port, InetAddress localAddress, int localPort) throws IOException { throw new UnsupportedOperationException(); }
    }

    /**
     * Simple DelayStrategy that records how many times {@code nextDelay()}
     * has been invoked.
     */
    private static class CountingDelayStrategy implements DelayStrategy {
        private final long delay;
        private final AtomicInteger callCount = new AtomicInteger(0);

        CountingDelayStrategy(long delay) {
            this.delay = delay;
        }

        @Override
        public long nextDelay() {
            callCount.incrementAndGet();
            return delay;
        }

        int getCallCount() {
            return callCount.get();
        }
    }

    /**
     * ExceptionHandler that records the number of invocations.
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
     * Verify that when no ExceptionHandler or SocketFactory is supplied,
     * {@code useDefaultsForMissingFields()} installs the defaults.
     */
    @Test
    public void testDefaultsAreAppliedWhenMissing() throws Exception {
        InetAddress localhost = InetAddress.getLoopbackAddress();
        // Use a DelayStrategy that returns 0 so the call returns immediately.
        DelayStrategy zeroDelay = new FixedDelay(0);
        DefaultSocketConnector connector = new DefaultSocketConnector(localhost, 0, zeroDelay);

        // Install a SocketFactory that always returns a dummy (connected) socket.
        // This prevents the default SocketFactory (which would try a real network connection)
        // from being used.
        Socket dummy = new Socket();
        connector.setSocketFactory(new ProgrammableSocketFactory(0, dummy));

        // Call should succeed and return the dummy socket.
        Socket result = connector.call();
        assertSame("Returned socket should be the dummy socket", dummy, result);

        // Now inspect the private fields to ensure defaults were set.
        Field ehField = DefaultSocketConnector.class.getDeclaredField("exceptionHandler");
        ehField.setAccessible(true);
        Object handler = ehField.get(connector);
        assertNotNull("ExceptionHandler should have been set to default", handler);
        // The default handler is a private static class named ConsoleExceptionHandler.
        assertTrue("Default handler should be ConsoleExceptionHandler",
                handler.getClass().getSimpleName().contains("ConsoleExceptionHandler"));
    }

    /**
     * Verify that {@code setSocketFactory()} actually influences the socket
     * creation and that a successful connection is returned without retries.
     */
    @Test
    public void testSetSocketFactorySuccessfulConnection() throws Exception {
        InetAddress address = InetAddress.getLoopbackAddress();
        DelayStrategy zeroDelay = new FixedDelay(0);
        DefaultSocketConnector connector = new DefaultSocketConnector(address, 12345, zeroDelay);

        Socket expected = new Socket(); // dummy socket
        connector.setSocketFactory(new ProgrammableSocketFactory(0, expected));

        Socket actual = connector.call();
        assertSame("Connector should return the socket supplied by the custom factory", expected, actual);
    }

    /**
     * Verify that the connector retries the configured number of times when the
     * factory initially fails, and that the DelayStrategy is consulted for each retry.
     */
    @Test
    public void testRetryLogicWhenFactoryFailsInitially() throws Exception {
        InetAddress address = InetAddress.getLoopbackAddress();
        CountingDelayStrategy delayStrategy = new CountingDelayStrategy(0);
        DefaultSocketConnector connector = new DefaultSocketConnector(address, 54321, delayStrategy);

        // Fail twice, then succeed.
        Socket successfulSocket = new Socket();
        connector.setSocketFactory(new ProgrammableSocketFactory(2, successfulSocket));

        Socket result = connector.call();

        assertSame("After retries the connector should finally return the successful socket", successfulSocket, result);
        assertEquals("DelayStrategy.nextDelay() should have been called exactly twice (after each failure)",
                2, delayStrategy.getCallCount());
    }

    /**
     * Verify that a custom {@code ExceptionHandler} is invoked on each connection failure.
     * The test runs the connector in a separate thread and interrupts it after a few attempts
     * to avoid an infinite loop.
     */
    @Test
    public void testExceptionHandlerIsInvokedOnFailure() throws Exception {
        InetAddress address = InetAddress.getLoopbackAddress();
        // Delay of 0 ms to keep the test fast.
        FixedDelay zeroDelay = new FixedDelay(0);
        DefaultSocketConnector connector = new DefaultSocketConnector(address, 9999, zeroDelay);

        // Factory that always throws IOException.
        connector.setSocketFactory(new SocketFactory() {
            @Override public Socket createSocket(InetAddress host, int port) throws IOException {
                throw new IOException("always fail");
            }
            @Override public Socket createSocket(String host, int port) throws IOException { throw new UnsupportedOperationException(); }
            @Override public Socket createSocket(String host, int port, InetAddress localHost, int localPort) throws IOException { throw new UnsupportedOperationException(); }
            @Override public Socket createSocket(InetAddress address, int port, InetAddress localAddress, int localPort) throws IOException { throw new UnsupportedOperationException(); }
        });

        RecordingExceptionHandler recHandler = new RecordingExceptionHandler();
        connector.setExceptionHandler(recHandler);

        Thread t = new Thread(() -> {
            try {
                connector.call(); // will loop until interrupted
            } catch (InterruptedException ignored) {
                // Expected when we interrupt the thread.
            }
        });
        t.start();

        // Let it run a few iterations.
        Thread.sleep(50);
        t.interrupt();
        t.join();

        assertTrue("ExceptionHandler should have been invoked at least once", recHandler.getInvocationCount() > 0);
        assertTrue("The recorded exception should be an IOException",
                recHandler.getLastException() instanceof IOException);
    }

    /**
     * Verify that the constructor which receives explicit initialDelay and retryDelay
     * creates a {@code FixedDelay} with the expected behaviour.
     */
    @Test
    public void testConstructorWithInitialAndRetryDelay() throws Exception {
        InetAddress address = InetAddress.getLoopbackAddress();
        long initial = 5L;
        long retry = 10L;
        DefaultSocketConnector connector = new DefaultSocketConnector(address, 1111, initial, retry);

        // Use reflection to obtain the private DelayStrategy field.
        Field dsField = DefaultSocketConnector.class.getDeclaredField("delayStrategy");
        dsField.setAccessible(true);
        Object dsObject = dsField.get(connector);
        assertTrue("DelayStrategy should be an instance of FixedDelay", dsObject instanceof FixedDelay);
        FixedDelay fd = (FixedDelay) dsObject;

        // The first call should return the initial delay.
        assertEquals("First delay should match initialDelay", initial, fd.nextDelay());
        // Subsequent calls should return the retry delay.
        assertEquals("Second delay should match retryDelay", retry, fd.nextDelay());
        assertEquals("Third delay should also match retryDelay", retry, fd.nextDelay());
    }

    /**
     * Ensure that {@code setExceptionHandler()} actually stores the provided handler.
     */
    @Test
    public void testSetExceptionHandlerStoresHandler() throws Exception {
        InetAddress address = InetAddress.getLoopbackAddress();
        DefaultSocketConnector connector = new DefaultSocketConnector(address, 2222, new FixedDelay(0));

        RecordingExceptionHandler customHandler = new RecordingExceptionHandler();
        connector.setExceptionHandler(customHandler);

        // Use reflection to read the private field.
        Field ehField = DefaultSocketConnector.class.getDeclaredField("exceptionHandler");
        ehField.setAccessible(true);
        Object storedHandler = ehField.get(connector);
        assertSame("The stored handler should be the one we set", customHandler, storedHandler);
    }

    /**
     * Verify that the connector implements {@code Callable<Socket>} correctly.
     */
    @Test
    public void testImplementsCallable() {
        InetAddress address = InetAddress.getLoopbackAddress();
        DefaultSocketConnector connector = new DefaultSocketConnector(address, 3333, new FixedDelay(0));

        assertTrue("DefaultSocketConnector should be an instance of Callable",
                connector instanceof Callable);
    }
}
