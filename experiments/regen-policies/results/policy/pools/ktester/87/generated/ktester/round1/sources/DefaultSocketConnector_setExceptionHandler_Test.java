package ch.qos.logback.core.net;

import ch.qos.logback.core.util.FixedDelay;
import ch.qos.logback.core.util.DelayStrategy;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DefaultSocketConnector_setExceptionHandler_Test {

    private static ExecutorService executor;

    private DefaultSocketConnector connector;

    private int unusedPort;

    @Mock
    private SocketConnector.ExceptionHandler exceptionHandler;

    @Mock
    private SocketConnector.ExceptionHandler mockExceptionHandler;

    /**
     * Minimal implementation of {@link SocketConnector.ExceptionHandler}
     * used for the non‑null test case.
     */
    private static class TestExceptionHandler implements SocketConnector.ExceptionHandler {

        @Override
        public void connectionFailed(SocketConnector connector, Exception ex) {
            // No‑op: this handler is only used to verify storage via reflection.
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        executor = Executors.newSingleThreadExecutor();
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Obtain a free port and make sure nothing is listening on it.
        try (ServerSocket ss = new ServerSocket(0)) {
            unusedPort = ss.getLocalPort();
        }
        // Use a very short retry delay so the test finishes quickly.
        DelayStrategy delayStrategy = new FixedDelay(0, 10);
        connector = new DefaultSocketConnector(InetAddress.getLoopbackAddress(), unusedPort, delayStrategy);
        // Inject the mock exception handler (used by the async test below).
        connector.setExceptionHandler(mockExceptionHandler);
    }

    @AfterAll
    static void teardownAfterAll() {
        executor.shutdownNow();
    }

    /**
     * Supplies the two test cases required for {@code setExceptionHandler}:
     * <ul>
     *   <li>A concrete non‑null {@link TestExceptionHandler} instance.</li>
     *   <li>A {@code null} value to verify the handler can be cleared.</li>
     * </ul>
     */
    private static Stream<Arguments> exceptionHandlerProvider() {
        // The cast is required so that JUnit treats the {@code null} as a single argument
        // rather than a null array of arguments.
        return Stream.of(Arguments.of(new TestExceptionHandler()), Arguments.of((SocketConnector.ExceptionHandler) null));
    }

    /**
     * Verifies that {@link DefaultSocketConnector#setExceptionHandler(ExceptionHandler)}
     * correctly registers the handler and that the handler is invoked when a connection
     * attempt fails.
     */
    @Test
    void testSetExceptionHandlerIsInvokedOnConnectionFailure() throws Exception {
        Future<Socket> future = executor.submit(connector);
        // The connector will keep trying to connect; we wait a short time and then
        // cancel the task. The mock handler should have been called at least once.
        try {
            // Wait a bit for the first connection attempt to fail.
            future.get(200, TimeUnit.MILLISECONDS);
            // If we get here, a socket was (unexpectedly) created.
            fail("Expected connection to fail, but a socket was returned.");
        } catch (ExecutionException | TimeoutException ignored) {
            // Expected – the connection cannot be established.
        }
        // Verify that the mock handler received a callback. The timeout ensures the
        // verification does not race with the asynchronous retry loop.
        verify(mockExceptionHandler, timeout(1000).atLeastOnce()).connectionFailed(eq(connector), any(Exception.class));
        // Cleanup the task.
        future.cancel(true);
    }

    /**
     * Parameterized test that checks the internal {@code exceptionHandler} field is
     * set to the value passed to {@link DefaultSocketConnector#setExceptionHandler}.
     * The test covers both a non‑null handler and a {@code null} value.
     */
    @ParameterizedTest(name = "setExceptionHandler with {0}")
    @MethodSource("exceptionHandlerProvider")
    void testSetExceptionHandlerStoresHandler(SocketConnector.ExceptionHandler handler) throws Exception {
        // Build a fresh connector instance for isolation.
        DelayStrategy delayStrategy = new FixedDelay(0, 10);
        DefaultSocketConnector freshConnector = new DefaultSocketConnector(InetAddress.getLoopbackAddress(), unusedPort, delayStrategy);
        // Invoke the method under test.
        freshConnector.setExceptionHandler(handler);
        // Use reflection to read the private field.
        Field field = DefaultSocketConnector.class.getDeclaredField("exceptionHandler");
        field.setAccessible(true);
        Object actual = field.get(freshConnector);
        // Assert that the field holds exactly the handler we supplied (including null).
        assertSame(handler, actual, "The private field `exceptionHandler` should reference the handler passed to setExceptionHandler.");
    }
}
