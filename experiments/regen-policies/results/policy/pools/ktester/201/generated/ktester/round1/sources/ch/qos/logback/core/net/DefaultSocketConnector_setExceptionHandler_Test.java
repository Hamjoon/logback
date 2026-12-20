package ch.qos.logback.core.net;

import ch.qos.logback.core.util.FixedDelay;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DefaultSocketConnector_setExceptionHandler_Test {

    private ServerSocket serverSocket;

    private DefaultSocketConnector connector;

    private ExecutorService executor;

    @Mock
    private SocketConnector.ExceptionHandler mockExceptionHandler;

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // create a server socket that will be used only to obtain a free port / address
        serverSocket = new ServerSocket(0);
        InetAddress address = serverSocket.getInetAddress();
        int port = serverSocket.getLocalPort();
        // use a very short retry delay so the test finishes quickly
        connector = new DefaultSocketConnector(address, port, 0, 10);
        executor = Executors.newSingleThreadExecutor();
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        if (serverSocket != null && !serverSocket.isClosed()) {
            serverSocket.close();
        }
        if (executor != null && !executor.isShutdown()) {
            executor.shutdownNow();
            executor.awaitTermination(1, TimeUnit.SECONDS);
        }
    }

    /**
     * Verifies that the {@code setExceptionHandler} method correctly registers the handler
     * and that the handler is invoked when a connection attempt fails.
     */
    @Test
    void setExceptionHandlerShouldBeInvokedOnConnectionFailure() throws Exception {
        // arrange – register the mock handler
        connector.setExceptionHandler(mockExceptionHandler);
        // force a connection failure by closing the server socket before the connector runs
        serverSocket.close();
        // act – start the connector in a separate thread
        Future<Socket> future = executor.submit(connector);
        // assert – the mock handler must receive a callback within a reasonable time window
        verify(mockExceptionHandler, timeout(2000)).connectionFailed(eq(connector), any(Exception.class));
        // cleanup – cancel the task if it is still running
        future.cancel(true);
    }

    /**
     * Ensures that the handler set via {@code setExceptionHandler} is stored in the
     * private {@code exceptionHandler} field.  Reflection is used because the field
     * is private and has no public accessor.
     */
    @Test
    void setExceptionHandlerStoresHandlerInPrivateField() throws Exception {
        // arrange
        connector.setExceptionHandler(mockExceptionHandler);
        // act – obtain the private field via reflection
        Field field = DefaultSocketConnector.class.getDeclaredField("exceptionHandler");
        field.setAccessible(true);
        Object storedHandler = field.get(connector);
        // assert
        assertSame(mockExceptionHandler, storedHandler, "The exceptionHandler field should contain the instance passed to setExceptionHandler");
    }

    /**
     * When a connection can be established successfully the registered handler must
     * *not* be called. This test creates a simple server that accepts one connection,
     * runs the connector and verifies that no interaction with the mock handler occurs.
     */
    @Test
    void handlerIsNotInvokedOnSuccessfulConnection() throws Exception {
        // arrange – start a thread that accepts a single client connection
        CountDownLatch clientAccepted = new CountDownLatch(1);
        Thread serverThread = new Thread(() -> {
            try (Socket ignored = serverSocket.accept()) {
                // signal that the client was accepted
                clientAccepted.countDown();
                // keep the socket open for a short period so the connector can read/write if needed
                Thread.sleep(500);
            } catch (Exception e) {
                // ignore – test failure will be detected by the main thread
            }
        });
        serverThread.setDaemon(true);
        serverThread.start();
        connector.setExceptionHandler(mockExceptionHandler);
        // act – run the connector (it should connect successfully)
        Future<Socket> future = executor.submit(connector);
        // should complete quickly
        Socket clientSocket = future.get(2, TimeUnit.SECONDS);
        // wait until the server side has accepted the connection
        assertTrue(clientAccepted.await(2, TimeUnit.SECONDS), "Server should have accepted the client");
        // assert – the handler must never have been invoked
        verify(mockExceptionHandler, after(500).never()).connectionFailed(any(), any());
        // cleanup
        clientSocket.close();
        future.cancel(true);
    }

    /**
     * Parameterized test that verifies the behaviour when {@code null} is supplied.
     * The contract of {@code setExceptionHandler} does not forbid a {@code null}
     * value, therefore the internal field should become {@code null}.
     */
    @ParameterizedTest
    @NullSource
    // dummy value to force the test to run twice (null & non‑null)
    @ValueSource(booleans = { true })
    void setExceptionHandlerAcceptsNullAndClearsField(Boolean dummy) throws Exception {
        // First set a non‑null handler so we can later clear it
        connector.setExceptionHandler(mockExceptionHandler);
        // Now set null
        connector.setExceptionHandler(null);
        // Use reflection to read the private field
        Field field = DefaultSocketConnector.class.getDeclaredField("exceptionHandler");
        field.setAccessible(true);
        Object stored = field.get(connector);
        assertNull(stored, "exceptionHandler field should be null after setting a null handler");
    }
}
