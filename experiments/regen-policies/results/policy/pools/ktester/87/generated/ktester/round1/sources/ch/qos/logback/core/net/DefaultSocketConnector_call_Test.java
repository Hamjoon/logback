package ch.qos.logback.core.net;

import ch.qos.logback.core.util.DelayStrategy;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.util.FixedDelay;
import java.io.IOException;
import java.net.InetAddress;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import javax.net.SocketFactory;

@ExtendWith(MockitoExtension.class)
class DefaultSocketConnector_call_Test {

    // overall test timeout
    private static final long TIMEOUT_MS = 2000L;

    // short retry delay for fast tests
    private static final long RETRY_DELAY_MS = 10L;

    private ServerSocket serverSocket;

    private DefaultSocketConnector connector;

    private ExecutorService executor;

    @Mock
    private DelayStrategy // mocked to control retry timing
    delayStrategy;

    /**
     * Helper subclass that forces {@code createSocket()} to return {@code null}
     * (so the retry loop is entered). Because {@code createSocket()} in the
     * production class is private, we replace the internal {@link SocketFactory}
     * with a mock that returns {@code null}.
     */
    private static class NullSocketConnector extends DefaultSocketConnector {

        NullSocketConnector(InetAddress address, int port, DelayStrategy ds) {
            super(address, port, ds);
            try {
                // Mock a SocketFactory that always returns null.
                SocketFactory mockFactory = mock(SocketFactory.class);
                when(mockFactory.createSocket(address, port)).thenReturn(null);
                // Inject the mock into the private field of the superclass.
                Field factoryField = DefaultSocketConnector.class.getDeclaredField("socketFactory");
                factoryField.setAccessible(true);
                factoryField.set(this, mockFactory);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Create a server socket that will listen on an automatically assigned port.
        serverSocket = new ServerSocket(0);
        // Mock the delay strategy so that each retry sleeps only a few milliseconds.
        when(delayStrategy.nextDelay()).thenReturn(RETRY_DELAY_MS);
        // Build the connector with the mock delay strategy.
        connector = new DefaultSocketConnector(serverSocket.getInetAddress(), serverSocket.getLocalPort(), delayStrategy);
        // Use a simple (no‑op) exception handler – we only care about successful connections here.
        connector.setExceptionHandler((c, ex) -> {
            /* no‑op */
        });
        // Single‑thread executor to run the connector without blocking the test thread.
        executor = Executors.newSingleThreadExecutor();
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        if (executor != null) {
            executor.shutdownNow();
            executor.awaitTermination(1, TimeUnit.SECONDS);
        }
        if (serverSocket != null && !serverSocket.isClosed()) {
            serverSocket.close();
        }
    }

    /**
     * Helper that returns the {@link java.net.InetSocketAddress} used by the connector.
     */
    private java.net.InetSocketAddress connectorAddress() {
        return new java.net.InetSocketAddress(serverSocket.getInetAddress(), serverSocket.getLocalPort());
    }

    /**
     * Verify that {@code call()} returns a connected socket when the server is already listening.
     */
    @Test
    // seconds – guard against hanging threads
    @Timeout(value = 3)
    void testCallSucceedsWhenServerIsListening() throws Exception {
        Future<Socket> future = executor.submit(connector);
        Socket socket = future.get(TIMEOUT_MS, TimeUnit.MILLISECONDS);
        assertNotNull(socket, "Connector should return a non‑null socket");
        assertTrue(future.isDone(), "Future should be completed after successful connection");
        socket.close();
    }

    /**
     * Verify that {@code call()} keeps retrying while the server is unavailable and eventually
     * succeeds once the server starts listening.
     */
    @Test
    // seconds – ensures the test finishes even if retry logic misbehaves
    @Timeout(value = 5)
    void testCallRetriesUntilServerAppears() throws Exception {
        // Preserve address/port before we close the original socket.
        InetAddress address = serverSocket.getInetAddress();
        int port = serverSocket.getLocalPort();
        // Simulate an unavailable endpoint.
        serverSocket.close();
        // Start the connector in the background.
        Future<Socket> future = executor.submit(connector);
        // Give the connector a little time to attempt the first (failing) connection.
        Thread.sleep(RETRY_DELAY_MS * 2);
        // Re‑bind a new server socket to the same address/port.
        serverSocket = new ServerSocket();
        serverSocket.setReuseAddress(true);
        serverSocket.bind(new java.net.InetSocketAddress(address, port));
        // Now the next retry should succeed.
        Socket socket = future.get(TIMEOUT_MS, TimeUnit.MILLISECONDS);
        assertNotNull(socket, "Connector should eventually return a socket after the server becomes available");
        assertTrue(future.isDone(), "Future should be completed once the connection succeeds");
        socket.close();
    }

    /**
     * Verify that {@code call()} propagates {@link InterruptedException} when the
     * executing thread is interrupted while sleeping between retries.
     */
    @Test
    @Timeout(3)
    void testCall_InterruptedDuringSleep() throws Exception {
        DelayStrategy fixedDelay = new FixedDelay(100);
        NullSocketConnector testConnector = new NullSocketConnector(serverSocket.getInetAddress(), serverSocket.getLocalPort(), fixedDelay);
        testConnector.setExceptionHandler((c, ex) -> {
            /* no‑op */
        });
        Thread worker = new Thread(() -> {
            try {
                testConnector.call();
                fail("Expected InterruptedException to be thrown");
            } catch (InterruptedException e) {
                // Expected path – test succeeds.
            } catch (Exception e) {
                fail("Unexpected exception: " + e);
            }
        });
        worker.start();
        // Give the thread a moment to enter the sleep state.
        Thread.sleep(20);
        // Interrupt while it is sleeping.
        worker.interrupt();
        // Wait for the thread to finish.
        worker.join();
    }

    /**
     * Verify that a negative delay returned by {@link DelayStrategy} causes
     * {@link IllegalArgumentException} (thrown by {@code Thread.sleep}).
     */
    @Test
    @Timeout(3)
    void testCall_NegativeDelay() throws Exception {
        DelayStrategy negativeDelay = mock(DelayStrategy.class);
        when(negativeDelay.nextDelay()).thenReturn(-10L);
        NullSocketConnector testConnector = new NullSocketConnector(serverSocket.getInetAddress(), serverSocket.getLocalPort(), negativeDelay);
        testConnector.setExceptionHandler((c, ex) -> {
            /* no‑op */
        });
        // The call should fail immediately with IllegalArgumentException.
        assertThrows(IllegalArgumentException.class, testConnector::call, "Thread.sleep with a negative argument must throw IllegalArgumentException");
    }

    /**
     * Verify that a {@code null} {@link DelayStrategy} leads to a
     * {@link NullPointerException} when {@code call()} attempts to invoke
     * {@code delayStrategy.nextDelay()}.
     */
    @Test
    @Timeout(3)
    void testCall_NullDelayStrategy() throws Exception {
        // Use the NullSocketConnector to force the retry loop.
        NullSocketConnector connectorNoDelay = new NullSocketConnector(serverSocket.getInetAddress(), serverSocket.getLocalPort(), null);
        // Ensure the private delayStrategy field stays null.
        Field dsField = DefaultSocketConnector.class.getDeclaredField("delayStrategy");
        dsField.setAccessible(true);
        dsField.set(connectorNoDelay, null);
        connectorNoDelay.setExceptionHandler((c, ex) -> {
            /* no‑op */
        });
        // The call should throw NPE when it tries to obtain the next delay.
        assertThrows(NullPointerException.class, connectorNoDelay::call, "Calling call() with a null DelayStrategy should throw NPE");
    }

    /**
     * Verify that leaving the {@link SocketFactory} unset (and not providing a
     * default) results in an {@link IllegalStateException} when {@code createSocket()}
     * attempts to use it.
     *
     * <p>The real {@code createSocket()} implementation uses the factory; by
     * forcing it to run we can provoke the exception.</p>
     */
    @Test
    @Timeout(3)
    void testCall_MissingSocketFactory() throws Exception {
        DefaultSocketConnector connectorNoFactory = new DefaultSocketConnector(serverSocket.getInetAddress(), serverSocket.getLocalPort(), delayStrategy) {
        };
        connectorNoFactory.setExceptionHandler((c, ex) -> {
            /* no‑op */
        });
        // Null‑out the private SocketFactory field.
        Field factoryField = DefaultSocketConnector.class.getDeclaredField("socketFactory");
        factoryField.setAccessible(true);
        factoryField.set(connectorNoFactory, null);
        // Access the private createSocket() method.
        Method createSocketMethod = DefaultSocketConnector.class.getDeclaredMethod("createSocket");
        createSocketMethod.setAccessible(true);
        // The private method should now throw NullPointerException because the factory is null.
        InvocationTargetException thrown = assertThrows(InvocationTargetException.class, () -> createSocketMethod.invoke(connectorNoFactory), "createSocket() without a SocketFactory must throw NullPointerException");
        assertTrue(thrown.getCause() instanceof NullPointerException, "Expected NullPointerException from createSocket()");
    }
}
