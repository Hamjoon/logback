package ch.qos.logback.core.net;
import ch.qos.logback.core.net.SocketConnector.ExceptionHandler;


// imports required for the tests
import ch.qos.logback.core.util.DelayStrategy;
import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;

import javax.net.SocketFactory;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.Socket;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DefaultSocketConnectorTest {

    // -------------------------------------------------------------------------
    // Helper implementations used by the tests
    // -------------------------------------------------------------------------

    /** A SocketFactory that always returns a fresh, unconnected Socket. */
    private static class GoodSocketFactory extends SocketFactory {
        @Override
        public Socket createSocket(InetAddress host, int port) {
            // Return a plain, unconnected socket – no network activity.
            return new Socket();
        }

        @Override
        public Socket createSocket(String host, int port) throws IOException {
            return createSocket(InetAddress.getByName(host), port);
        }

        @Override
        public Socket createSocket(InetAddress address, int port,
                                   InetAddress localAddress, int localPort) {
            return createSocket(address, port);
        }

        @Override
        public Socket createSocket(String host, int port,
                                   InetAddress localAddress, int localPort) throws IOException {
            return createSocket(InetAddress.getByName(host), port);
        }
    }

    /** A SocketFactory that fails the first *n* attempts and then succeeds. */
    private static class FlakySocketFactory extends SocketFactory {
        private final int failTimes;
        private final AtomicInteger callCount = new AtomicInteger(0);

        FlakySocketFactory(int failTimes) {
            this.failTimes = failTimes;
        }

        @Override
        public Socket createSocket(InetAddress host, int port) throws IOException {
            if (callCount.getAndIncrement() < failTimes) {
                throw new IOException("simulated failure");
            }
            return new Socket(); // success after the configured failures
        }

        @Override
        public Socket createSocket(String host, int port) throws IOException {
            return createSocket(InetAddress.getByName(host), port);
        }

        @Override
        public Socket createSocket(InetAddress address, int port,
                                   InetAddress localAddress, int localPort) throws IOException {
            return createSocket(address, port);
        }

        @Override
        public Socket createSocket(String host, int port,
                                   InetAddress localAddress, int localPort) throws IOException {
            return createSocket(InetAddress.getByName(host), port);
        }
    }

    /** A SocketFactory that always throws IOException. */
    private static class AlwaysFailingSocketFactory extends SocketFactory {
        @Override
        public Socket createSocket(InetAddress host, int port) throws IOException {
            throw new IOException("forced failure");
        }

        @Override
        public Socket createSocket(String host, int port) throws IOException {
            throw new IOException("forced failure");
        }

        @Override
        public Socket createSocket(InetAddress address, int port,
                                   InetAddress localAddress, int localPort) throws IOException {
            throw new IOException("forced failure");
        }

        @Override
        public Socket createSocket(String host, int port,
                                   InetAddress localAddress, int localPort) throws IOException {
            throw new IOException("forced failure");
        }
    }

    /** Simple ExceptionHandler that records how many times it was invoked. */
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

    /** DelayStrategy that records each call to nextDelay(). */
    private static class RecordingDelayStrategy implements DelayStrategy {
        private final AtomicInteger callCount = new AtomicInteger(0);
        private final long delayToReturn;

        RecordingDelayStrategy(long delayToReturn) {
            this.delayToReturn = delayToReturn;
        }

        @Override
        public long nextDelay() {
            callCount.incrementAndGet();
            return delayToReturn;
        }

        int getCallCount() {
            return callCount.get();
        }
    }

    // -------------------------------------------------------------------------
    // Tests
    // -------------------------------------------------------------------------

    /** Verify that a successful connection returns a non‑null Socket and does not invoke the ExceptionHandler. */
    @Test
    public void testSuccessfulConnection() throws Exception {
        InetAddress address = InetAddress.getByName("127.0.0.1");
        DefaultSocketConnector connector = new DefaultSocketConnector(address, 12345,
                new FixedDelay(0L, 0L));

        // inject our “good” factories/handlers
        connector.setSocketFactory(new GoodSocketFactory());
        RecordingExceptionHandler handler = new RecordingExceptionHandler();
        connector.setExceptionHandler(handler);

        Socket result = connector.call();

        assertNotNull("Socket should be non‑null on successful connection", result);
        assertEquals("ExceptionHandler must not have been invoked", 0, handler.getInvocationCount());
    }

    /** Verify that the supplied ExceptionHandler is called when the underlying SocketFactory throws an IOException. */
    @Test
    public void testExceptionHandlerInvokedOnFailure() throws Exception {
        InetAddress address = InetAddress.getByName("127.0.0.1");
        // Use a delay of 10 ms so the loop does not spin too fast.
        DefaultSocketConnector connector = new DefaultSocketConnector(address, 12345,
                new FixedDelay(10L, 10L));

        connector.setSocketFactory(new AlwaysFailingSocketFactory());
        RecordingExceptionHandler handler = new RecordingExceptionHandler();
        connector.setExceptionHandler(handler);

        // Run the connector in its own thread and interrupt after a short period.
        Thread t = new Thread(() -> {
            try {
                connector.call();
            } catch (InterruptedException ignored) {
                // Expected when we interrupt the thread.
            }
        });
        t.start();

        // Allow a few iterations of the loop to happen.
        Thread.sleep(50);
        t.interrupt();
        t.join();

        // The handler should have been called at least once.
        assertThat("ExceptionHandler should have been invoked at least once",
                handler.getInvocationCount(), greaterThanOrEqualTo(1));
        assertThat("The recorded exception should be an IOException",
                handler.getLastException(), instanceOf(IOException.class));
    }

    /** Verify that a flaky SocketFactory eventually succeeds and that the DelayStrategy is consulted exactly once for the retry. */
    @Test
    public void testFlakyFactorySucceedsAfterRetry() throws Exception {
        InetAddress address = InetAddress.getByName("127.0.0.1");
        // Fail the first attempt, succeed on the second.
        FlakySocketFactory flakyFactory = new FlakySocketFactory(1);
        RecordingDelayStrategy delayStrategy = new RecordingDelayStrategy(0L);

        DefaultSocketConnector connector = new DefaultSocketConnector(address, 12345, delayStrategy);
        connector.setSocketFactory(flakyFactory);
        connector.setExceptionHandler(new RecordingExceptionHandler());

        Socket socket = connector.call();

        assertNotNull("Socket should be obtained after retry", socket);
        assertEquals("DelayStrategy should have been consulted exactly once (after the failure)",
                1, delayStrategy.getCallCount());
    }

    /** Verify that the setters correctly store the provided objects (via reflection). */
    @Test
    public void testSettersStoreValues() throws Exception {
        InetAddress address = InetAddress.getByName("127.0.0.1");
        DefaultSocketConnector connector = new DefaultSocketConnector(address, 12345,
                new FixedDelay(0L, 0L));

        GoodSocketFactory goodFactory = new GoodSocketFactory();
        RecordingExceptionHandler handler = new RecordingExceptionHandler();

        connector.setSocketFactory(goodFactory);
        connector.setExceptionHandler(handler);

        // Use reflection to read the private fields.
        Field socketFactoryField = DefaultSocketConnector.class.getDeclaredField("socketFactory");
        socketFactoryField.setAccessible(true);
        Object storedFactory = socketFactoryField.get(connector);
        assertSame("socketFactory field should contain the object set via setter", goodFactory, storedFactory);

        Field exceptionHandlerField = DefaultSocketConnector.class.getDeclaredField("exceptionHandler");
        exceptionHandlerField.setAccessible(true);
        Object storedHandler = exceptionHandlerField.get(connector);
        assertSame("exceptionHandler field should contain the object set via setter", handler, storedHandler);
    }

    /** Verify that the constructor delegating to FixedDelay correctly creates a FixedDelay instance with the given parameters. */
    @Test
    public void testConstructorWithInitialAndRetryDelayCreatesFixedDelay() throws Exception {
        InetAddress address = InetAddress.getByName("127.0.0.1");
        long initial = 123L;
        long retry = 456L;
        DefaultSocketConnector connector = new DefaultSocketConnector(address, 12345, initial, retry);

        // Access the private delayStrategy field.
        Field delayField = DefaultSocketConnector.class.getDeclaredField("delayStrategy");
        delayField.setAccessible(true);
        Object strategy = delayField.get(connector);

        assertThat("delayStrategy should be an instance of FixedDelay", strategy, instanceOf(FixedDelay.class));

        // Verify the behavior of the FixedDelay instance.
        FixedDelay fixedDelay = (FixedDelay) strategy;
        assertEquals("First call to nextDelay() must return the initial delay",
                initial, fixedDelay.nextDelay());
        assertEquals("Subsequent call must return the retry delay",
                retry, fixedDelay.nextDelay());
    }

    /** Verify that when no ExceptionHandler is supplied, the default ConsoleExceptionHandler is used (no NPE). */
    @Test
    public void testDefaultExceptionHandlerIsUsedWhenNoneProvided() throws Exception {
        InetAddress address = InetAddress.getByName("127.0.0.1");
        // Use a factory that always fails – we only care that the default handler does not cause a crash.
        DefaultSocketConnector connector = new DefaultSocketConnector(address, 12345,
                new FixedDelay(0L, 0L));
        connector.setSocketFactory(new AlwaysFailingSocketFactory());

        // Run in a thread and interrupt quickly to avoid an endless loop.
        Thread t = new Thread(() -> {
            try {
                connector.call();
            } catch (InterruptedException ignored) {
            }
        });
        t.start();
        Thread.sleep(20);
        t.interrupt();
        t.join();

        // If we reach here without an exception the default handler behaved correctly.
        // No explicit assertions needed; the test will fail on an unexpected exception.
    }
}
