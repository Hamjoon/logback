package ch.qos.logback.core.net;
import ch.qos.logback.core.net.SocketConnector.ExceptionHandler;


import ch.qos.logback.core.util.FixedDelay;
import ch.qos.logback.core.util.DelayStrategy;
import org.junit.Test;

import javax.net.SocketFactory;
import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import java.util.concurrent.Callable;

import static org.junit.Assert.*;

public class DefaultSocketConnectorTest {

    /* --------------------------------------------------------------------- */
    /* Helper classes                                                       */
    /* --------------------------------------------------------------------- */

    /** Simple {@link ExceptionHandler} that records invocations. */
    private static class RecordingExceptionHandler implements ExceptionHandler {
        volatile boolean called = false;
        volatile Exception exception = null;
        volatile SocketConnector connector = null;

        @Override
        public void connectionFailed(SocketConnector connector, Exception ex) {
            this.called = true;
            this.exception = ex;
            this.connector = connector;
        }
    }

    /** {@link SocketFactory} that can be configured to fail a number of times
     *  before returning a real (but unconnected) {@link Socket}. */
    private static class ConfigurableSocketFactory extends SocketFactory {
        private final int failuresBeforeSuccess;
        private int invocationCount = 0;
        private final Socket socketToReturn;

        ConfigurableSocketFactory(int failuresBeforeSuccess, Socket socketToReturn) {
            this.failuresBeforeSuccess = failuresBeforeSuccess;
            this.socketToReturn = socketToReturn;
        }

        int getInvocationCount() {
            return invocationCount;
        }

        @Override
        public Socket createSocket(InetAddress host, int port) throws IOException {
            invocationCount++;
            if (invocationCount <= failuresBeforeSuccess) {
                throw new IOException("simulated failure " + invocationCount);
            }
            return socketToReturn;
        }

        // The other abstract methods are not used by DefaultSocketConnector.
        @Override public Socket createSocket(String host, int port) throws IOException { throw new UnsupportedOperationException(); }
        @Override public Socket createSocket(String host, int port, InetAddress localHost, int localPort) throws IOException { throw new UnsupportedOperationException(); }
        @Override public Socket createSocket(InetAddress address, int port, InetAddress localAddress, int localPort) throws IOException { throw new UnsupportedOperationException(); }
    }

    /* --------------------------------------------------------------------- */
    /* 1. Public methods extracted                                            */
    /* --------------------------------------------------------------------- */
    //   - Socket call() throws InterruptedException
    //   - void setExceptionHandler(ExceptionHandler exceptionHandler)
    //   - void setSocketFactory(SocketFactory socketFactory)

    /* --------------------------------------------------------------------- */
    /* Basic functionality tests                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCall_SucceedsOnFirstAttempt() throws Exception {
        InetAddress localhost = InetAddress.getByName("127.0.0.1");
        Socket dummySocket = new Socket();               // unconnected socket is fine for the test
        ConfigurableSocketFactory factory = new ConfigurableSocketFactory(0, dummySocket);
        RecordingExceptionHandler handler = new RecordingExceptionHandler();

        DelayStrategy zeroDelay = new FixedDelay(0L, 0L);
        DefaultSocketConnector connector = new DefaultSocketConnector(localhost, 12345, zeroDelay);
        connector.setSocketFactory(factory);
        connector.setExceptionHandler(handler);

        Socket result = connector.call();

        assertSame("Socket should be the one returned by the factory", dummySocket, result);
        assertFalse("Exception handler must not be called on success", handler.called);
        assertEquals("Factory should be invoked exactly once", 1, factory.getInvocationCount());
    }

    @Test
    public void testCall_RetriesAfterFailure() throws Exception {
        InetAddress localhost = InetAddress.getByName("127.0.0.1");
        Socket dummySocket = new Socket();
        // Fail first two attempts, succeed on the third.
        ConfigurableSocketFactory factory = new ConfigurableSocketFactory(2, dummySocket);
        RecordingExceptionHandler handler = new RecordingExceptionHandler();

        DelayStrategy zeroDelay = new FixedDelay(0L, 0L);
        DefaultSocketConnector connector = new DefaultSocketConnector(localhost, 12345, zeroDelay);
        connector.setSocketFactory(factory);
        connector.setExceptionHandler(handler);

        Socket result = connector.call();

        assertSame("Should return the socket created after retries", dummySocket, result);
        assertTrue("Exception handler must have been called for each failure", handler.called);
        assertEquals("Factory should be invoked three times (2 failures + 1 success)", 3, factory.getInvocationCount());
        assertEquals("Exception passed to handler must be IOException", IOException.class, handler.exception.getClass());
        assertSame("Connector passed to handler must be the same instance", connector, handler.connector);
    }

    @Test
    public void testSetExceptionHandler_IsUsedByConnector() throws Exception {
        InetAddress localhost = InetAddress.getByName("127.0.0.1");
        // Always fail socket creation.
        ConfigurableSocketFactory factory = new ConfigurableSocketFactory(1, null);
        RecordingExceptionHandler handler = new RecordingExceptionHandler();

        DelayStrategy zeroDelay = new FixedDelay(0L, 0L);
        DefaultSocketConnector connector = new DefaultSocketConnector(localhost, 12345, zeroDelay);
        connector.setSocketFactory(factory);
        connector.setExceptionHandler(handler);

        // The first call will fail and invoke the handler; the second call will return null (no socket)
        Socket result = connector.call();

        assertNull("Result must be null because factory never supplies a socket", result);
        assertTrue("Exception handler must have been invoked", handler.called);
        assertEquals("Handler must receive an IOException", IOException.class, handler.exception.getClass());
    }

    @Test
    public void testSetSocketFactory_IsUsedByConnector() throws Exception {
        InetAddress localhost = InetAddress.getByName("127.0.0.1");
        Socket dummySocket = new Socket();
        ConfigurableSocketFactory factory = new ConfigurableSocketFactory(0, dummySocket);
        RecordingExceptionHandler handler = new RecordingExceptionHandler();

        DelayStrategy zeroDelay = new FixedDelay(0L, 0L);
        DefaultSocketConnector connector = new DefaultSocketConnector(localhost, 12345, zeroDelay);
        // Do NOT set a factory here – we will set it via the setter.
        connector.setExceptionHandler(handler);
        connector.setSocketFactory(factory);

        Socket result = connector.call();

        assertSame("Connector must use the factory supplied via setter", dummySocket, result);
        assertEquals("Factory should be called exactly once", 1, factory.getInvocationCount());
        assertFalse("No failure, so handler must not be called", handler.called);
    }

    /* --------------------------------------------------------------------- */
    /* Edge‑case and exception handling tests                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCall_InterruptedDuringDelayReturnsNull() throws Exception {
        InetAddress localhost = InetAddress.getByName("127.0.0.1");
        // Factory always fails – we want the loop to wait.
        ConfigurableSocketFactory factory = new ConfigurableSocketFactory(Integer.MAX_VALUE, null);
        RecordingExceptionHandler handler = new RecordingExceptionHandler();

        // Use a noticeable delay so that the thread sleeps.
        DelayStrategy delay = new FixedDelay(200L, 200L);
        final DefaultSocketConnector connector = new DefaultSocketConnector(localhost, 12345, delay);
        connector.setSocketFactory(factory);
        connector.setExceptionHandler(handler);

        Thread t = new Thread(new Callable<Void>() {
            @Override
            public Void call() throws Exception {
                Socket s = connector.call();   // should return null after interruption
                assertNull("Interrupted call must return null", s);
                return null;
            }
        });
        t.start();

        // Give the thread a little time to enter the sleep state.
        Thread.sleep(50);
        t.interrupt();   // request interruption
        t.join(1000);    // wait for termination

        assertFalse("Thread should have terminated", t.isAlive());
        // At least one attempt has been made; the exact count depends on timing.
        assertTrue("Factory must have been invoked at least once", factory.getInvocationCount() >= 1);
    }

    @Test
    public void testCall_UsesDefaultExceptionHandlerWhenNoneProvided() throws Exception {
        // This test verifies that the private ConsoleExceptionHandler is used
        // when the user does not set an explicit handler. Because the default
        // handler only prints to System.out, we cannot capture its behaviour
        // directly, but we can ensure that no NullPointerException is thrown.
        InetAddress localhost = InetAddress.getByName("127.0.0.1");
        // Factory always fails.
        ConfigurableSocketFactory factory = new ConfigurableSocketFactory(1, null);

        DelayStrategy zeroDelay = new FixedDelay(0L, 0L);
        DefaultSocketConnector connector = new DefaultSocketConnector(localhost, 12345, zeroDelay);
        connector.setSocketFactory(factory);
        // Do NOT set an exception handler.

        Socket result = connector.call();   // should swallow the exception via default handler
        assertNull("Result must be null because factory never supplies a socket", result);
        // No assertion on the handler – test passes if no NPE is thrown.
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructor_InvalidPortThrows() {
        // The class itself does not validate the port number, but creating a
        // SocketFactory that will be asked to open a negative port will throw
        // an IllegalArgumentException from the JDK. We use the default factory
        // to provoke that behaviour.
        InetAddress localhost = InetAddress.getLoopbackAddress();
        DelayStrategy zeroDelay = new FixedDelay(0L, 0L);
        DefaultSocketConnector connector = new DefaultSocketConnector(localhost, -1, zeroDelay);
        // The following call forces the default SocketFactory to attempt a connection.
        // It should fail with IllegalArgumentException.
        connector.call();
    }

    /* --------------------------------------------------------------------- */
    /* Constructor behaviour checks                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testTwoArgConstructor_InitialisesDelayStrategy() throws Exception {
        InetAddress localhost = InetAddress.getLoopbackAddress();
        long initial = 10L;
        long retry = 20L;
        DefaultSocketConnector connector = new DefaultSocketConnector(localhost, 12345, initial, retry);
        // Use reflection to obtain the private delayStrategy field.
        java.lang.reflect.Field f = DefaultSocketConnector.class.getDeclaredField("delayStrategy");
        f.setAccessible(true);
        DelayStrategy ds = (DelayStrategy) f.get(connector);
        assertNotNull("DelayStrategy must be initialised", ds);
        assertEquals("First delay must equal the initial value", initial, ds.nextDelay());
        // second call should give the retry value
        assertEquals("Second delay must equal the retry value", retry, ds.nextDelay());
    }

    @Test
    public void testThreeArgConstructor_StoresAddressAndPort() throws Exception {
        InetAddress addr = InetAddress.getByName("8.8.8.8");
        int port = 9999;
        DelayStrategy dummy = new FixedDelay(0);
        DefaultSocketConnector connector = new DefaultSocketConnector(addr, port, dummy);

        java.lang.reflect.Field addrField = DefaultSocketConnector.class.getDeclaredField("address");
        java.lang.reflect.Field portField = DefaultSocketConnector.class.getDeclaredField("port");
        addrField.setAccessible(true);
        portField.setAccessible(true);

        assertSame("Address must be stored unchanged", addr, addrField.get(connector));
        assertEquals("Port must be stored unchanged", port, portField.get(connector));
    }

    /* --------------------------------------------------------------------- */
    /* Helper to silence System.out during tests that use the default handler */
    /* --------------------------------------------------------------------- */
    private static class SilentPrintStream extends java.io.PrintStream {
        SilentPrintStream() { super(new java.io.OutputStream(){ public void write(int b) {} }); }
    }
}
