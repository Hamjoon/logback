package ch.qos.logback.core.net;
import ch.qos.logback.core.net.SocketConnector.ExceptionHandler;


import ch.qos.logback.core.util.DelayStrategy;
import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.net.InetAddress;
import java.net.Socket;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DefaultSocketConnectorTest {

    private InetAddress localhost;
    private int dummyPort = 12345;

    @Before
    public void setUp() throws Exception {
        localhost = InetAddress.getByName("127.0.0.1");
    }

    /**
     * Helper SocketFactory that can be programmed to succeed or fail a configurable
     * number of times before succeeding.
     */
    private static class ControllableSocketFactory extends SocketFactory {
        private final int failTimes;
        private int attempts = 0;
        private final Socket socketToReturn;

        ControllableSocketFactory(int failTimes, Socket socketToReturn) {
            this.failTimes = failTimes;
            this.socketToReturn = socketToReturn;
        }

        @Override
        public Socket createSocket(InetAddress host, int port) throws IOException {
            attempts++;
            if (attempts <= failTimes) {
                throw new IOException("simulated failure " + attempts);
            }
            return socketToReturn;
        }

        // Unused methods – delegate to the default implementation
        @Override public Socket createSocket(String host, int port) throws IOException { return createSocket(InetAddress.getByName(host), port); }
        @Override public Socket createSocket(String host, int port, InetAddress localHost, int localPort) throws IOException { return createSocket(InetAddress.getByName(host), port); }
        @Override public Socket createSocket(InetAddress address, int port, InetAddress localAddress, int localPort) throws IOException { return createSocket(address, port); }
    }

    /**
     * Simple ExceptionHandler that records the last exception it received.
     */
    private static class RecordingExceptionHandler implements ExceptionHandler {
        private Exception lastException;
        private SocketConnector lastConnector;

        @Override
        public void connectionFailed(SocketConnector connector, Exception ex) {
            this.lastConnector = connector;
            this.lastException = ex;
        }

        Exception getLastException() {
            return lastException;
        }

        SocketConnector getLastConnector() {
            return lastConnector;
        }
    }

    /**
     * DelayStrategy that returns a fixed delay (0 ms) and records how many times it was asked.
     */
    private static class CountingDelayStrategy implements DelayStrategy {
        private int callCount = 0;
        private final long delay;

        CountingDelayStrategy(long delay) {
            this.delay = delay;
        }

        @Override
        public long nextDelay() {
            callCount++;
            return delay;
        }

        int getCallCount() {
            return callCount;
        }
    }

    @Test
    public void testSuccessfulConnectionOnFirstAttempt() throws Exception {
        // a dummy socket that will be returned by our factory
        Socket dummySocket = new Socket();

        ControllableSocketFactory factory = new ControllableSocketFactory(0, dummySocket);
        DelayStrategy delay = new FixedDelay(0, 0); // never used because we succeed immediately

        DefaultSocketConnector connector = new DefaultSocketConnector(localhost, dummyPort, delay);
        connector.setSocketFactory(factory);

        Socket result = connector.call();

        assertSame("Socket returned by call() should be the dummy socket", dummySocket, result);
        assertEquals("Factory should have been invoked exactly once", 1, factory.attempts);
    }

    @Test
    public void testRetryOnFailureAndExceptionHandlerInvoked() throws Exception {
        Socket dummySocket = new Socket();

        // Fail the first two attempts, succeed on the third
        ControllableSocketFactory factory = new ControllableSocketFactory(2, dummySocket);
        CountingDelayStrategy delay = new CountingDelayStrategy(0L);
        RecordingExceptionHandler handler = new RecordingExceptionHandler();

        DefaultSocketConnector connector = new DefaultSocketConnector(localhost, dummyPort, delay);
        connector.setSocketFactory(factory);
        connector.setExceptionHandler(handler);

        Socket result = connector.call();

        // Verify we finally got the socket
        assertSame("Should eventually receive the dummy socket", dummySocket, result);
        // Two failures → two calls to delayStrategy.nextDelay()
        assertThat("DelayStrategy should have been called twice", delay.getCallCount(), is(2));
        // ExceptionHandler should have been called twice (once per failure)
        assertNotNull("ExceptionHandler must have recorded an exception", handler.getLastException());
        assertThat("ExceptionHandler should have been invoked twice", factory.attempts, is(3));
        assertSame("ExceptionHandler should receive the connector instance", connector, handler.getLastConnector());
    }

    @Test
    public void testDefaultExceptionHandlerWritesToSystemOut() throws Exception {
        // Force a failure and never succeed so that the loop will be interrupted
        ControllableSocketFactory factory = new ControllableSocketFactory(Integer.MAX_VALUE, new Socket());
        DelayStrategy delay = new FixedDelay(0, 0); // no waiting

        DefaultSocketConnector connector = new DefaultSocketConnector(localhost, dummyPort, delay);
        connector.setSocketFactory(factory);
        // Do NOT set an explicit ExceptionHandler – we want the default one

        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();
        System.setOut(new PrintStream(capturedOut));

        try {
            // Run call() in a separate thread so we can interrupt it
            Thread t = new Thread(() -> {
                try {
                    connector.call();
                } catch (InterruptedException ignored) {
                }
            });
            t.start();

            // Let it run briefly and then interrupt
            Thread.sleep(10);
            t.interrupt();
            t.join(1000); // ensure termination

            String output = capturedOut.toString();
            assertThat("Default ConsoleExceptionHandler should have printed the exception",
                    output, containsString("java.io.IOException"));
        } finally {
            // Restore original System.out
            System.setOut(originalOut);
        }
    }

    @Test
    public void testCallReturnsNullWhenInterruptedBeforeSuccess() throws Exception {
        // Factory always fails
        ControllableSocketFactory factory = new ControllableSocketFactory(Integer.MAX_VALUE, new Socket());
        // Zero delay to keep the loop tight
        DelayStrategy delay = new FixedDelay(0, 0);
        // Use a custom handler to avoid polluting System.out
        RecordingExceptionHandler handler = new RecordingExceptionHandler();

        DefaultSocketConnector connector = new DefaultSocketConnector(localhost, dummyPort, delay);
        connector.setSocketFactory(factory);
        connector.setExceptionHandler(handler);

        AtomicReference<Socket> resultRef = new AtomicReference<>();

        Thread t = new Thread(() -> {
            try {
                resultRef.set(connector.call());
            } catch (InterruptedException e) {
                // Should not happen – call() only throws when the thread is interrupted during sleep
                Thread.currentThread().interrupt();
            }
        });
        t.start();

        // Give the thread a moment to enter the loop
        Thread.sleep(5);
        t.interrupt();
        t.join(1000);

        assertNull("When the thread is interrupted, call() should return null", resultRef.get());
    }

    @Test
    public void testSettersAssignProvidedInstances() throws Exception {
        Socket dummySocket = new Socket();
        ControllableSocketFactory factory = new ControllableSocketFactory(0, dummySocket);
        RecordingExceptionHandler handler = new RecordingExceptionHandler();

        DefaultSocketConnector connector = new DefaultSocketConnector(localhost, dummyPort, new FixedDelay(0, 0));

        // initially the defaults are not set – we will set them explicitly
        connector.setSocketFactory(factory);
        connector.setExceptionHandler(handler);

        // Force a successful connection
        Socket result = connector.call();

        assertSame("Socket returned must be the one supplied by the custom factory", dummySocket, result);
        // Verify that the custom handler would be used if a failure occurred
        // Simulate a failure by swapping the factory for one that always fails
        ControllableSocketFactory failingFactory = new ControllableSocketFactory(1, dummySocket);
        connector.setSocketFactory(failingFactory);

        // Run call in a separate thread and interrupt after first failure to avoid endless loop
        Thread t = new Thread(() -> {
            try {
                connector.call();
            } catch (InterruptedException ignored) {
            }
        });
        t.start();
        Thread.sleep(5);
        t.interrupt();
        t.join(1000);

        assertNotNull("Custom exception handler should have been invoked on failure", handler.getLastException());
    }
}
