package ch.qos.logback.core.net;
import ch.qos.logback.core.net.SocketConnector.ExceptionHandler;


import ch.qos.logback.core.util.DelayStrategy;
import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.Socket;

import static org.junit.Assert.*;

public class DefaultSocketConnectorTest {

    /* ---------------------------------------------------------------------- */
    /* Helper classes                                                       */
    /* ---------------------------------------------------------------------- */

    /** Minimal Socket implementation – we never use it for I/O. */
    private static class DummySocket extends Socket {
        // No extra behaviour needed.
    }

    /** SocketFactory that can be configured to fail on the first call
     *  and then return a pre‑created Socket. */
    private static class TestSocketFactory extends SocketFactory {
        private final boolean failFirst;
        private final Socket socketToReturn;
        private int attempts = 0;

        TestSocketFactory(boolean failFirst, Socket socketToReturn) {
            this.failFirst = failFirst;
            this.socketToReturn = socketToReturn;
        }

        int getAttempts() {
            return attempts;
        }

        @Override
        public Socket createSocket(InetAddress host, int port) throws IOException {
            attempts++;
            if (failFirst && attempts == 1) {
                throw new IOException("simulated failure");
            }
            // Return the same socket instance each time – sufficient for the test.
            return socketToReturn;
        }

        // The remaining abstract methods are not used by DefaultSocketConnector;
        // they are implemented with simple delegations.
        @Override public Socket createSocket() throws IOException { return new DummySocket(); }
        @Override public Socket createSocket(String host, int port) throws IOException { return new DummySocket(); }
        @Override public Socket createSocket(String host, int port, InetAddress localHost, int localPort) throws IOException { return new DummySocket(); }
    }

    /** Simple ExceptionHandler that records the first exception it receives. */
    private static class RecordingExceptionHandler implements ExceptionHandler {
        private Exception received;
        private int callCount = 0;

        @Override
        public void connectionFailed(SocketConnector connector, Exception ex) {
            callCount++;
            if (received == null) {
                received = ex;
            }
        }

        Exception getReceived() {
            return received;
        }

        int getCallCount() {
            return callCount;
        }
    }

    /** DelayStrategy that counts how many times nextDelay() is invoked. */
    private static class CountingDelay implements DelayStrategy {
        private final long delay;
        private int count = 0;

        CountingDelay(long delay) {
            this.delay = delay;
        }

        @Override
        public long nextDelay() {
            count++;
            return delay;
        }

        int getCount() {
            return count;
        }
    }

    /* ---------------------------------------------------------------------- */
    /* Test cases                                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSuccessfulConnectionAndDefaultExceptionHandler() throws Exception {
        InetAddress address = InetAddress.getLoopbackAddress();
        int port = 0; // arbitrary – the socket is never really connected
        DelayStrategy delay = new FixedDelay(0);

        DefaultSocketConnector connector = new DefaultSocketConnector(address, port, delay);
        TestSocketFactory factory = new TestSocketFactory(false, new DummySocket());
        connector.setSocketFactory(factory);
        // do NOT set an ExceptionHandler – we want the default one

        Socket result = connector.call();
        assertNotNull("Socket should be created", result);
        assertEquals("Factory should have been called exactly once", 1, factory.getAttempts());

        // Verify that the default ConsoleExceptionHandler was created
        Field ehField = DefaultSocketConnector.class.getDeclaredField("exceptionHandler");
        ehField.setAccessible(true);
        Object handler = ehField.get(connector);
        assertNotNull("ExceptionHandler must not be null", handler);
        assertTrue("Default handler should be ConsoleExceptionHandler",
                handler.getClass().getSimpleName().equals("ConsoleExceptionHandler"));
    }

    @Test
    public void testRetryAndExceptionHandlerInvocation() throws Exception {
        InetAddress address = InetAddress.getLoopbackAddress();
        int port = 0;
        DelayStrategy delay = new FixedDelay(0);

        DefaultSocketConnector connector = new DefaultSocketConnector(address, port, delay);
        TestSocketFactory factory = new TestSocketFactory(true, new DummySocket());
        RecordingExceptionHandler recHandler = new RecordingExceptionHandler();

        connector.setSocketFactory(factory);
        connector.setExceptionHandler(recHandler);

        Socket result = connector.call();
        assertNotNull("Socket should eventually be created", result);
        assertEquals("Factory should have been called twice (fail then succeed)", 2, factory.getAttempts());

        assertEquals("ExceptionHandler must be called once for the simulated failure",
                1, recHandler.getCallCount());
        assertTrue("Recorded exception must be an IOException",
                recHandler.getReceived() instanceof IOException);
        assertEquals("simulated failure", recHandler.getReceived().getMessage());
    }

    @Test
    public void testSettersOverrideDefaults() throws Exception {
        InetAddress address = InetAddress.getLoopbackAddress();
        int port = 0;
        DelayStrategy delay = new FixedDelay(0);

        DefaultSocketConnector connector = new DefaultSocketConnector(address, port, delay);

        // Custom handler that would fail the test if ever invoked
        ExceptionHandler safeHandler = (c, e) -> fail("Default handler should not be used");

        TestSocketFactory factory = new TestSocketFactory(false, new DummySocket());

        connector.setExceptionHandler(safeHandler);
        connector.setSocketFactory(factory);

        Socket result = connector.call();
        assertNotNull("Socket must be created", result);
        assertEquals("Factory should have been called exactly once", 1, factory.getAttempts());

        // Verify that the handler field really contains our safeHandler
        Field ehField = DefaultSocketConnector.class.getDeclaredField("exceptionHandler");
        ehField.setAccessible(true);
        Object handler = ehField.get(connector);
        assertSame("ExceptionHandler field must contain the instance we set", safeHandler, handler);
    }

    @Test
    public void testDelayStrategyInvokedOnlyOnRetry() throws Exception {
        InetAddress address = InetAddress.getLoopbackAddress();
        int port = 0;

        CountingDelay countingDelay = new CountingDelay(0);
        DefaultSocketConnector connector = new DefaultSocketConnector(address, port, countingDelay);

        TestSocketFactory factory = new TestSocketFactory(true, new DummySocket());
        RecordingExceptionHandler recHandler = new RecordingExceptionHandler();

        connector.setSocketFactory(factory);
        connector.setExceptionHandler(recHandler);

        Socket result = connector.call();
        assertNotNull("Socket should be obtained after one retry", result);

        assertEquals("nextDelay() must be called exactly once (after the first failure)",
                1, countingDelay.getCount());
    }

    @Test
    public void testInterruptedThreadReturnsNull() throws Exception {
        InetAddress address = InetAddress.getLoopbackAddress();
        int port = 0;
        DelayStrategy delay = new FixedDelay(0);

        DefaultSocketConnector connector = new DefaultSocketConnector(address, port, delay);

        // Factory that always throws – the loop would be infinite without interruption
        TestSocketFactory alwaysFailFactory = new TestSocketFactory(false, null) {
            @Override
            public Socket createSocket(InetAddress host, int port) throws IOException {
                throw new IOException("always fail");
            }
        };
        connector.setSocketFactory(alwaysFailFactory);
        connector.setExceptionHandler(new RecordingExceptionHandler());

        final Socket[] result = new Socket[1];
        Thread t = new Thread(() -> {
            try {
                result[0] = connector.call();
            } catch (InterruptedException e) {
                // Should not happen – call() does not throw when interrupted, it just returns null
                Thread.currentThread().interrupt();
            }
        });

        t.start();
        // Give the thread a tiny window to enter the loop
        Thread.sleep(10);
        t.interrupt();
        t.join(1000); // wait for termination

        assertNull("When interrupted, call() must return null", result[0]);
    }
}
