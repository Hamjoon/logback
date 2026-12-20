package ch.qos.logback.core.net;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import ch.qos.logback.core.net.SocketConnector.ExceptionHandler;

@ExtendWith(MockitoExtension.class)
class DefaultSocketConnector_setExceptionHandler_Test {

    // short retry to keep test fast
    private static final long RETRY_DELAY_MS = 10L;

    private static final long VERIFY_TIMEOUT_MS = 500L;

    private ExecutorService executor;

    // used only to obtain a free port
    private ServerSocket serverSocket;

    private DefaultSocketConnector connector;

    @Mock
    private ExceptionHandler mockExceptionHandler;

    /**
     * Simple {@link SocketConnector.ExceptionHandler} that does nothing.
     */
    private static class TestExceptionHandler implements SocketConnector.ExceptionHandler {

        private final String name;

        TestExceptionHandler() {
            this.name = "";
        }

        TestExceptionHandler(String name) {
            this.name = name;
        }

        @Override
        public void connectionFailed(SocketConnector connector, Exception ex) {
            // No‑op – we only care about the reference being stored.
        }

        @Override
        public String toString() {
            return "TestExceptionHandler{" + "name='" + name + '\'' + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Executor that runs the connector in a separate thread.
        executor = Executors.newSingleThreadExecutor();
        // Bind a ServerSocket to a free port, then close it so that the port is
        // free but known. The connector will try to connect to this port and
        // will inevitably fail, triggering the exception handler.
        serverSocket = new ServerSocket(0);
        int freePort = serverSocket.getLocalPort();
        // make the port unavailable for connections
        serverSocket.close();
        InetAddress loopback = InetAddress.getLoopbackAddress();
        // initialDelay = 0, retryDelay = short value to make the test fast
        connector = new DefaultSocketConnector(loopback, freePort, 0, RETRY_DELAY_MS);
        // inject the mocked exception handler
        connector.setExceptionHandler(mockExceptionHandler);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        if (executor != null) {
            executor.shutdownNow();
            executor.awaitTermination(1, TimeUnit.SECONDS);
        }
        // serverSocket is already closed in setUp, but guard against leaks.
        if (serverSocket != null && !serverSocket.isClosed()) {
            serverSocket.close();
        }
    }

    private ExceptionHandler getStoredHandler() throws Exception {
        Field f = DefaultSocketConnector.class.getDeclaredField("exceptionHandler");
        f.setAccessible(true);
        return (ExceptionHandler) f.get(connector);
    }

    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(Arguments.of(new TestExceptionHandler(), false), Arguments.of(null, true));
    }

    /**
     * Verifies that the {@link ExceptionHandler} supplied via
     * {@code setExceptionHandler} is called when the connector cannot
     * establish a connection.
     */
    @Test
    void testSetExceptionHandlerIsInvokedOnConnectionFailure() throws Exception {
        // Submit the connector – it will keep retrying until cancelled.
        Future<Socket> future = executor.submit(connector);
        // Wait briefly for the first connection attempt to fail and the handler
        // to be notified. Mockito's timeout verification will wait up to the
        // specified timeout.
        verify(mockExceptionHandler, timeout(VERIFY_TIMEOUT_MS).atLeastOnce()).connectionFailed(eq(connector), any(Exception.class));
        // Cancel the task to stop further retries and clean up.
        future.cancel(true);
        assertTrue(future.isCancelled() || future.isDone(), "Connector task should be cancelled or completed after test");
        // Ensure that no socket was actually returned.
        assertThrows(CancellationException.class, future::get);
    }

    @ParameterizedTest(name = "[{index}] setExceptionHandler with {0}")
    @MethodSource("basicFunctionalityProvider")
    void testBasicFunctionality(ExceptionHandler handler, boolean expectNull) throws Exception {
        // Act
        connector.setExceptionHandler(handler);
        // Assert – read the private field via reflection
        ExceptionHandler stored = getStoredHandler();
        if (expectNull) {
            assertNull(stored, "Handler should be null after setting null");
        } else {
            assertSame(handler, stored, "Handler should be stored exactly as provided");
        }
    }

    @Test
    void testIdempotentBehaviorSameInstance() throws Exception {
        TestExceptionHandler handler = new TestExceptionHandler();
        connector.setExceptionHandler(handler);
        ExceptionHandler afterFirst = getStoredHandler();
        assertSame(handler, afterFirst, "First set should store the instance");
        // Second call with the *same* instance
        connector.setExceptionHandler(handler);
        ExceptionHandler afterSecond = getStoredHandler();
        assertSame(handler, afterSecond, "Second set with the same instance must leave the field unchanged");
    }

    @Test
    void testOverwriteBehaviorDifferentInstances() throws Exception {
        TestExceptionHandler first = new TestExceptionHandler("first");
        TestExceptionHandler second = new TestExceptionHandler("second");
        connector.setExceptionHandler(first);
        assertSame(first, getStoredHandler(), "First handler should be stored");
        connector.setExceptionHandler(second);
        assertSame(second, getStoredHandler(), "Second handler should overwrite the first");
    }

    @Test
    void testOverwriteBehaviorNullClearsHandler() throws Exception {
        TestExceptionHandler first = new TestExceptionHandler();
        connector.setExceptionHandler(first);
        assertSame(first, getStoredHandler(), "Handler should be set initially");
        connector.setExceptionHandler(null);
        assertNull(getStoredHandler(), "Handler should be cleared after setting null");
    }

    @Test
    void testConcurrencyTwoThreadsSettingHandler() throws Exception {
        TestExceptionHandler handler1 = new TestExceptionHandler("t1");
        TestExceptionHandler handler2 = new TestExceptionHandler("t2");
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(2);
        Runnable task1 = () -> {
            try {
                // wait for the signal
                startLatch.await();
                connector.setExceptionHandler(handler1);
            } catch (InterruptedException ignored) {
            } finally {
                doneLatch.countDown();
            }
        };
        Runnable task2 = () -> {
            try {
                startLatch.await();
                connector.setExceptionHandler(handler2);
            } catch (InterruptedException ignored) {
            } finally {
                doneLatch.countDown();
            }
        };
        executor.submit(task1);
        executor.submit(task2);
        // Release both threads at the same time
        startLatch.countDown();
        // Wait for both to finish
        assertTrue(doneLatch.await(1, TimeUnit.SECONDS), "Both threads should finish quickly");
        ExceptionHandler stored = getStoredHandler();
        assertTrue(stored == handler1 || stored == handler2, "Final handler must be one of the two instances set concurrently");
    }

    @Test
    void testAnonymousClassHandling() throws Exception {
        ExceptionHandler anonymousHandler = new SocketConnector.ExceptionHandler() {

            @Override
            public void connectionFailed(SocketConnector connector, Exception ex) {
                // no‑op
            }
        };
        connector.setExceptionHandler(anonymousHandler);
        ExceptionHandler stored = getStoredHandler();
        assertSame(anonymousHandler, stored, "Anonymous ExceptionHandler instance should be stored correctly");
    }
}