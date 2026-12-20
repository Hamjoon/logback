package ch.qos.logback.core.net;
import ch.qos.logback.core.net.SocketConnector.ExceptionHandler;


import ch.qos.logback.core.util.FixedDelay;
import ch.qos.logback.core.util.DelayStrategy;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.net.InetAddress;
import java.net.Socket;
import java.net.SocketFactory;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link DefaultSocketConnector}.
 *
 * The tests cover:
 * <ul>
 *   <li>public API surface (call, setExceptionHandler, setSocketFactory)</li>
 *   <li>normal successful connection</li>
 *   <li>retry logic when the factory throws {@link IOException}</li>
 *   <li>interrupted thread handling</li>
 *   <li>default {@link ExceptionHandler} (ConsoleExceptionHandler) behaviour</li>
 *   <li>edge cases such as null address and zero delay</li>
 * </ul>
 */
public class DefaultSocketConnectorTest {

    /**
     * Simple {@link SocketFactory} that can be configured to either return a
     * pre‑created {@link Socket} or to throw an {@link IOException}.  It also
     * records how many times {@code createSocket(..)} was invoked.
     */
    private static class StubSocketFactory extends SocketFactory {
        private final Socket socketToReturn;
        private final IOException exceptionToThrow;
        private int invocationCount = 0;

        StubSocketFactory(Socket socket) {
            this.socketToReturn = socket;
            this.exceptionToThrow = null;
        }

        StubSocketFactory(IOException exception) {
            this.socketToReturn = null;
            this.exceptionToThrow = exception;
        }

        int getInvocationCount() {
            return invocationCount;
        }

        @Override
        public Socket createSocket(String host, int port) throws IOException {
            return createSocket(null, port);
        }

        @Override
        public Socket createSocket(InetAddress host, int port) throws IOException {
            invocationCount++;
            if (exceptionToThrow != null) {
                throw exceptionToThrow;
            }
            return socketToReturn;
        }

        @Override
        public Socket createSocket(String host, int port, InetAddress localHost, int localPort)
                throws IOException {
            return createSocket(host, port);
        }

        @Override
        public Socket createSocket(InetAddress address, int port,
                                   InetAddress localAddress, int localPort) throws IOException {
            return createSocket(address, port);
        }
    }

    /**
     * Simple {@link ExceptionHandler} that records every invocation.
     */
    private static class RecordingExceptionHandler implements ExceptionHandler {
        private int callCount = 0;
        private Exception lastException = null;

        @Override
        public void connectionFailed(SocketConnector connector, Exception ex) {
            callCount++;
            lastException = ex;
        }

        int getCallCount() {
            return callCount;
        }

        Exception getLastException() {
            return lastException;
        }
    }

    /**
     * -----------------------------------------------------------------
     *  Basic successful connection test
     * -----------------------------------------------------------------
     */
    @Test
    public void testCallReturnsSocketWhenFactorySucceeds() throws Exception {
        InetAddress address = InetAddress.getLoopbackAddress();
        int port = 12345; // arbitrary, the stub does not really open a connection
        Socket dummySocket = new Socket(); // an unconnected socket is sufficient

        StubSocketFactory factory = new StubSocketFactory(dummySocket);
        DelayStrategy zeroDelay = new FixedDelay(0L, 0L); // no sleep

        DefaultSocketConnector connector =
                new DefaultSocketConnector(address, port, zeroDelay);
        connector.setSocketFactory(factory);

        Socket result = connector.call();

        assertNotNull("Connector should return a non‑null socket", result);
        assertSame("Returned socket must be the one provided by the factory",
                dummySocket, result);
        assertEquals("Factory should have been called exactly once", 1, factory.getInvocationCount());
    }

    /**
     * -----------------------------------------------------------------
     *  Retry logic – the factory fails a few times before succeeding.
     * -----------------------------------------------------------------
     */
    @Test
    public void testCallRetriesUntilSuccess() throws Exception {
        InetAddress address = InetAddress.getLoopbackAddress();
        int port = 23456;

        // First two attempts throw, third succeeds
        final IOException failure = new IOException("simulated failure");
        final StubSocketFactory factory = new StubSocketFactory(failure) {
            private int attempts = 0;

            @Override
            public Socket createSocket(InetAddress host, int port) throws IOException {
                attempts++;
                if (attempts < 3) {
                    throw failure;
                }
                // after two failures return a real socket
                return new Socket();
            }
        };

        RecordingExceptionHandler handler = new RecordingExceptionHandler();
        DelayStrategy zeroDelay = new FixedDelay(0L, 0L);

        DefaultSocketConnector connector =
                new DefaultSocketConnector(address, port, zeroDelay);
        connector.setSocketFactory(factory);
        connector.setExceptionHandler(handler);

        Socket result = connector.call();

        assertNotNull("Connector should eventually return a socket after retries", result);
        assertEquals("ExceptionHandler should have been invoked twice", 2, handler.getCallCount());
        assertEquals("Factory should have been called three times (2 failures + 1 success)",
                3, factory.getInvocationCount());
    }

    /**
     * -----------------------------------------------------------------
     *  Interrupted thread should abort the retry loop and return null.
     * -----------------------------------------------------------------
     */
    @Test
    public void testCallReturnsNullWhenInterrupted() throws Exception {
        InetAddress address = InetAddress.getLoopbackAddress();
        int port = 34567;

        // Factory always fails – we never expect it to be called because we interrupt first.
        StubSocketFactory factory = new StubSocketFactory(new IOException("always fail"));
        DelayStrategy zeroDelay = new FixedDelay(0L, 0L);

        DefaultSocketConnector connector =
                new DefaultSocketConnector(address, port, zeroDelay);
        connector.setSocketFactory(factory);

        Thread current = Thread.currentThread();
        current.interrupt(); // set the interrupt flag before invoking call()

        try {
            Socket result = connector.call();
            assertNull("When the thread is already interrupted, call() should return null", result);
        } finally {
            // clear the interrupt flag for other tests
            current.interrupted();
        }
    }

    /**
     * -----------------------------------------------------------------
     *  Verify that the default {@link ConsoleExceptionHandler} writes the
     *  exception to {@code System.out} when no custom handler is supplied.
     * -----------------------------------------------------------------
     */
    @Test
    public void testDefaultExceptionHandlerWritesToSystemOut() throws Exception {
        InetAddress address = InetAddress.getLoopbackAddress();
        int port = 45678;

        IOException ioex = new IOException("default handler test");
        StubSocketFactory factory = new StubSocketFactory(ioex);
        DelayStrategy zeroDelay = new FixedDelay(0L, 0L);

        // Capture System.out
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(baos));

        try {
            DefaultSocketConnector connector =
                    new DefaultSocketConnector(address, port, zeroDelay);
            connector.setSocketFactory(factory);

            // The call will attempt once, fail, invoke the default handler and then return null
            Socket result = connector.call();

            assertNull("Result should be null because the factory always fails", result);
            String output = baos.toString().trim();
            assertTrue("ConsoleExceptionHandler should print the exception message",
                    output.contains("default handler test"));
        } finally {
            // Restore original System.out
            System.setOut(originalOut);
        }
    }

    /**
     * -----------------------------------------------------------------
     *  Edge case – passing a {@code null} address.  The connector should
     *  propagate the {@link NullPointerException} thrown by the underlying
     *  {@link SocketFactory}.
     * -----------------------------------------------------------------
     */
    @Test(expected = NullPointerException.class)
    public void testCallWithNullAddressThrowsNullPointerException() throws Exception {
        // A factory that simply forwards the call to the real default implementation.
        // The default SocketFactory will throw NPE when given a null InetAddress.
        StubSocketFactory factory = new StubSocketFactory(new Socket());

        DelayStrategy zeroDelay = new FixedDelay(0L, 0L);
        DefaultSocketConnector connector =
                new DefaultSocketConnector(null, 1234, zeroDelay);
        connector.setSocketFactory(factory);

        // Expect NPE because address is null
        connector.call();
    }

    /**
     * -----------------------------------------------------------------
     *  Verify that a {@link FixedDelay} with non‑zero initial delay actually
     *  sleeps the requested amount (within a reasonable tolerance).  The test
     *  uses a short delay to keep execution time low.
     * -----------------------------------------------------------------
     */
    @Test
    public void testCallHonorsInitialDelay() throws Exception {
        InetAddress address = InetAddress.getLoopbackAddress();
        int port = 56789;

        // Factory always fails so the connector will sleep once before the next attempt
        StubSocketFactory factory = new StubSocketFactory(new IOException("fail"));
        // 50 ms initial delay, subsequent delay also 50 ms (won't be used because we abort after first retry)
        FixedDelay delay = new FixedDelay(50L, 50L);

        DefaultSocketConnector connector =
                new DefaultSocketConnector(address, port, delay);
        connector.setSocketFactory(factory);
        connector.setExceptionHandler(new RecordingExceptionHandler());

        long start = System.nanoTime();
        // Interrupt after a short period to stop the infinite retry loop
        Thread interrupter = new Thread(() -> {
            try {
                Thread.sleep(120); // let it run a couple of attempts
                Thread.currentThread().interrupt();
            } catch (InterruptedException ignored) { }
        });
        interrupter.start();

        Socket result = connector.call(); // will eventually return null because of interruption
        long elapsedMs = (System.nanoTime() - start) / 1_000_000L;

        assertNull(result);
        // We expect at least one sleep of ~50ms, allow a small delta for scheduling
        assertTrue("Elapsed time should be >= 50 ms due to the initial delay", elapsedMs >= 45);
    }
}
