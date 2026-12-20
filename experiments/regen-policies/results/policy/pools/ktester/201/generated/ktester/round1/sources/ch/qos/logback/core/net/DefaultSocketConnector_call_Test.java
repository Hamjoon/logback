package ch.qos.logback.core.net;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.ArrayDeque;
import java.util.Deque;
import javax.net.SocketFactory;
import ch.qos.logback.core.util.DelayStrategy;
import ch.qos.logback.core.util.FixedDelay;

@ExtendWith(MockitoExtension.class)
class DefaultSocketConnector_call_Test {

    private static final long SHORT_DELAY_MS = 10L;

    private static final long TIMEOUT_MS = 2000L;

    private ExecutorService executor;

    @Mock
    private DelayStrategy // mocked delay strategy
    delayStrategy;

    private ServerSocket serverSocket;

    private DefaultSocketConnector connector;

    @Mock
//     private ExceptionHandler // mocked exception handler
    exceptionHandler;

    @Mock
    private SocketFactory // mocked socket factory
    socketFactory;

    /**
     * Helper subclass that allows us to control the behaviour of
     * {@code createSocket()} via a queue of results (Socket, IOException or RuntimeException).
     */
    private static class TestableConnector extends DefaultSocketConnector {

        private final Deque<Object> behaviours = new ArrayDeque<>();

        TestableConnector(InetAddress address, int port, DelayStrategy ds) {
            super(address, port, ds);
        }

        /**
         * Push a result that will be returned on the next {@code createSocket()} call.
         */
        void thenReturn(Socket socket) {
            behaviours.add(socket);
        }

        /**
         * Push an {@link IOException} that will be thrown on the next call.
         */
        void thenThrow(IOException e) {
            behaviours.add(e);
        }

        /**
         * Push a {@link RuntimeException} that will be thrown on the next call.
         */
        void thenThrow(RuntimeException e) {
            behaviours.add(e);
        }

        /* NOTE: The {@code @Override} annotation is omitted to stay compatible
         * with different Logback versions where the method signature might differ. */
        protected Socket createSocket() throws IOException {
            if (behaviours.isEmpty()) {
                // No queued behaviour – fall back to a no‑op (null) socket.
                // The real implementation is private, so we cannot delegate to it.
                return null;
            }
            Object next = behaviours.poll();
            if (next instanceof Socket) {
                return (Socket) next;
            }
            if (next instanceof IOException) {
                throw (IOException) next;
            }
            if (next instanceof RuntimeException) {
                throw (RuntimeException) next;
            }
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() throws IOException {
        executor = Executors.newSingleThreadExecutor();
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        if (serverSocket != null && !serverSocket.isClosed()) {
            serverSocket.close();
        }
        if (executor != null && !executor.isShutdown()) {
            executor.shutdownNow();
        }
    }

    /**
     * Verify that {@code call()} returns a connected socket when the remote
     * endpoint is already listening.
     */
    @Test
    void testCallSucceedsImmediately() throws Exception {
        serverSocket = new ServerSocket(0);
        InetAddress address = serverSocket.getInetAddress();
        int port = serverSocket.getLocalPort();
        DelayStrategy realDelay = new FixedDelay(0, 0);
        connector = new DefaultSocketConnector(address, port, realDelay);
        Socket socket = connector.call();
        assertNotNull(socket, "Socket should not be null");
        assertTrue(socket.isConnected(), "Socket should be connected");
        socket.close();
    }

    /**
     * Verify that {@code call()} retries until a server becomes available.
     * The mocked {@link DelayStrategy} supplies a short delay so the test runs fast.
     */
    @Test
    void testCallRetriesUntilSuccess() throws Exception {
        ServerSocket temp = new ServerSocket(0);
        int port = temp.getLocalPort();
        InetAddress address = temp.getInetAddress();
        temp.close();
        when(delayStrategy.nextDelay()).thenReturn(SHORT_DELAY_MS);
        connector = new DefaultSocketConnector(address, port, delayStrategy);
        Future<Socket> future = executor.submit(connector);
        Thread.sleep(SHORT_DELAY_MS * 2);
        serverSocket = new ServerSocket(port, 0, address);
        Socket socket = future.get(TIMEOUT_MS, TimeUnit.MILLISECONDS);
        assertNotNull(socket, "Connector should eventually return a non‑null socket");
        assertTrue(socket.isConnected(), "Returned socket should be connected");
        verify(delayStrategy, atLeastOnce()).nextDelay();
        socket.close();
    }

    /**
     * Verify that an interrupted thread causes {@code call()} to exit early
     * and return {@code null}.
     */
    @Test
    void testCallInterruptedReturnsNull() throws Exception {
        ServerSocket temp = new ServerSocket(0);
        int port = temp.getLocalPort();
        InetAddress address = temp.getInetAddress();
        temp.close();
        when(delayStrategy.nextDelay()).thenReturn(SHORT_DELAY_MS);
        connector = new DefaultSocketConnector(address, port, delayStrategy);
        Future<Socket> future = executor.submit(connector);
        Thread.sleep(SHORT_DELAY_MS * 2);
        future.cancel(true);
        Socket result = future.get(TIMEOUT_MS, TimeUnit.MILLISECONDS);
        assertNull(result, "When interrupted, call() should return null");
    }

    /**
     * Immediate success – overridden createSocket returns a mock socket,
     *  DelayStrategy must not be consulted.
     */
    @Test
    void testImmediateSocketCreation_NoRetry() throws Exception {
        InetAddress address = InetAddress.getLoopbackAddress();
        int port = 12345;
        connector = new TestableConnector(address, port, delayStrategy);
        Socket mockSocket = mock(Socket.class);
        ((TestableConnector) connector).thenReturn(mockSocket);
        Socket result = connector.call();
        assertSame(mockSocket, result, "The socket returned should be the one from createSocket()");
        verifyNoInteractions(delayStrategy);
    }

    /**
     * One retry – first createSocket returns null, second returns a socket.
     *  Verify that DelayStrategy.nextDelay() is called exactly once.
     */
    @Test
    void testSocketCreationAfterOneRetry() throws Exception {
        InetAddress address = InetAddress.getLoopbackAddress();
        int port = 12346;
        when(delayStrategy.nextDelay()).thenReturn(SHORT_DELAY_MS);
        connector = new TestableConnector(address, port, delayStrategy);
        Socket mockSocket = mock(Socket.class);
        ((TestableConnector) connector).thenReturn(null);
        ((TestableConnector) connector).thenReturn(mockSocket);
        long start = System.nanoTime();
        Socket result = connector.call();
        long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
        assertSame(mockSocket, result);
        verify(delayStrategy, times(1)).nextDelay();
        assertTrue(elapsedMs >= SHORT_DELAY_MS, "Thread should have slept for at least the configured delay");
    }

    /**
     * Interrupted thread before second loop‑condition check.
     *  createSocket always returns null; after first sleep we interrupt the thread.
     */
    @Test
    void testInterruptedDuringRetry_ReturnsNull() throws Exception {
        InetAddress address = InetAddress.getLoopbackAddress();
        int port = 12347;
        when(delayStrategy.nextDelay()).thenReturn(SHORT_DELAY_MS);
        connector = new TestableConnector(address, port, delayStrategy);
        ((TestableConnector) connector).thenReturn(null);
        Future<Socket> future = executor.submit(connector);
        Thread.sleep(SHORT_DELAY_MS * 2);
        future.cancel(true);
        Socket result = future.get(TIMEOUT_MS, TimeUnit.MILLISECONDS);
        assertNull(result, "When interrupted, call() should return null");
        verify(delayStrategy, atLeastOnce()).nextDelay();
    }

    /**
     * Propagation of InterruptedException when the thread is already
     *  interrupted before entering the loop.
     */
    @Test
    void testInterruptedExceptionPropagation() {
        InetAddress address = InetAddress.getLoopbackAddress();
        int port = 12348;
        connector = new TestableConnector(address, port, delayStrategy);
        Thread.currentThread().interrupt();
        assertThrows(InterruptedException.class, () -> connector.call(), "InterruptedException should propagate when thread is already interrupted");
        // clear flag
        Thread.interrupted();
    }

    /**
     * Default field initialisation – no DelayStrategy supplied, verify that
     *  a default FixedDelay is created (via reflection) and no sleep occurs.
     */
    @Test
    void testDefaultFieldInitialisation_NoDelayStrategy() throws Exception {
        InetAddress address = InetAddress.getLoopbackAddress();
        int port = 12349;
        connector = new TestableConnector(address, port, null);
        Socket mockSocket = mock(Socket.class);
        ((TestableConnector) connector).thenReturn(mockSocket);
        Field dsField = DefaultSocketConnector.class.getDeclaredField("delayStrategy");
        dsField.setAccessible(true);
        Object ds = dsField.get(connector);
        assertNotNull(ds, "Default DelayStrategy should be non‑null after useDefaultsForMissingFields()");
        Socket result = connector.call();
        assertSame(mockSocket, result);
    }

    /**
     * Zero‑delay handling – DelayStrategy returns 0, loop should retry without pause.
     */
    @Test
    void testZeroDelayRetries() throws Exception {
        InetAddress address = InetAddress.getLoopbackAddress();
        int port = 12350;
        when(delayStrategy.nextDelay()).thenReturn(0L);
        connector = new TestableConnector(address, port, delayStrategy);
        Socket mockSocket = mock(Socket.class);
        ((TestableConnector) connector).thenReturn(null);
        ((TestableConnector) connector).thenReturn(null);
        ((TestableConnector) connector).thenReturn(mockSocket);
        long start = System.nanoTime();
        Socket result = connector.call();
        long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
        assertSame(mockSocket, result);
        verify(delayStrategy, times(2)).nextDelay();
        assertTrue(elapsedMs < 50, "With zero delay the method should return quickly");
    }

    /**
     * Negative delay – Thread.sleep should throw IllegalArgumentException.
     */
    @Test
    void testNegativeDelayThrowsIllegalArgumentException() {
        InetAddress address = InetAddress.getLoopbackAddress();
        int port = 12351;
        when(delayStrategy.nextDelay()).thenReturn(-5L);
        connector = new TestableConnector(address, port, delayStrategy);
        ((TestableConnector) connector).thenReturn(null);
        assertThrows(IllegalArgumentException.class, () -> connector.call(), "Negative delay should cause IllegalArgumentException from Thread.sleep");
    }

    /**
     * Multiple retries with varying delays – verify exact sleep values.
     */
    @Test
    void testMultipleRetriesWithVaryingDelays() throws Exception {
        InetAddress address = InetAddress.getLoopbackAddress();
        int port = 12352;
        when(delayStrategy.nextDelay()).thenReturn(10L, 20L, 30L);
        connector = new TestableConnector(address, port, delayStrategy);
        Socket mockSocket = mock(Socket.class);
        ((TestableConnector) connector).thenReturn(null);
        ((TestableConnector) connector).thenReturn(null);
        ((TestableConnector) connector).thenReturn(null);
        ((TestableConnector) connector).thenReturn(mockSocket);
        long start = System.nanoTime();
        Socket result = connector.call();
        long end = System.nanoTime();
        assertSame(mockSocket, result);
        verify(delayStrategy, times(3)).nextDelay();
        long totalElapsedMs = TimeUnit.NANOSECONDS.toMillis(end - start);
        assertTrue(totalElapsedMs >= 10 + 20 + 30, "Total elapsed time should be at least the sum of the configured delays");
    }

    /**
     * ExceptionHandler is invoked when createSocket throws IOException.
     */
    @Test
    void testExceptionHandlerInvocationOnIOException() throws Exception {
        InetAddress address = InetAddress.getLoopbackAddress();
        int port = 12353;
        when(delayStrategy.nextDelay()).thenReturn(SHORT_DELAY_MS);
        connector = new TestableConnector(address, port, delayStrategy);
        ((TestableConnector) connector).thenThrow(new IOException("simulated"));
        Socket mockSocket = mock(Socket.class);
        ((TestableConnector) connector).thenReturn(mockSocket);
        // Inject mocked ExceptionHandler via reflection
        Field ehField = DefaultSocketConnector.class.getDeclaredField("exceptionHandler");
        ehField.setAccessible(true);
        ehField.set(connector, exceptionHandler);
        Socket result = connector.call();
        assertSame(mockSocket, result);
        verify(exceptionHandler, times(1)).handle(any(IOException.class));
        verify(delayStrategy, times(1)).nextDelay();
    }

    /**
     * RuntimeException thrown by ExceptionHandler propagates out of call().
     */
    @Test
    void testExceptionHandlerRuntimeExceptionPropagation() {
        InetAddress address = InetAddress.getLoopbackAddress();
        int port = 12354;
        when(delayStrategy.nextDelay()).thenReturn(SHORT_DELAY_MS);
        connector = new TestableConnector(address, port, delayStrategy);
        ((TestableConnector) connector).thenThrow(new IOException("boom"));
        // Mock handler that throws RuntimeException
        doThrow(new IllegalStateException("handler failure")).when(exceptionHandler).handle(any(IOException.class));
        // Inject handler
        try {
            Field ehField = DefaultSocketConnector.class.getDeclaredField("exceptionHandler");
            ehField.setAccessible(true);
            ehField.set(connector, exceptionHandler);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> connector.call(), "RuntimeException from handler should propagate");
        assertEquals("handler failure", ex.getMessage());
    }

    /**
     * Unchecked exception from createSocket propagates directly.
     */
    @Test
    void testUncheckedExceptionFromCreateSocketPropagation() {
        InetAddress address = InetAddress.getLoopbackAddress();
        int port = 12355;
        connector = new TestableConnector(address, port, delayStrategy);
        ((TestableConnector) connector).thenThrow(new IllegalStateException("unchecked"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> connector.call(), "Unchecked exception from createSocket should propagate");
        assertEquals("unchecked", ex.getMessage());
    }

    /**
     * Exception from DelayStrategy.nextDelay() propagates.
     */
    @Test
    void testExceptionFromDelayStrategyPropagation() {
        InetAddress address = InetAddress.getLoopbackAddress();
        int port = 12356;
        when(delayStrategy.nextDelay()).thenThrow(new IllegalArgumentException("bad delay"));
        connector = new TestableConnector(address, port, delayStrategy);
        ((TestableConnector) connector).thenReturn(null);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> connector.call(), "Exception from nextDelay should propagate");
        assertEquals("bad delay", ex.getMessage());
    }

    /**
     * Null DelayStrategy leads to NPE when nextDelay() is called.
     */
    @Test
    void testNullDelayStrategyLeadsToNPE() throws Exception {
        InetAddress address = InetAddress.getLoopbackAddress();
        int port = 12357;
        connector = new TestableConnector(address, port, null);
        ((TestableConnector) connector).thenReturn(null);
        Field dsField = DefaultSocketConnector.class.getDeclaredField("delayStrategy");
        dsField.setAccessible(true);
        dsField.set(connector, null);
        NullPointerException ex = assertThrows(NullPointerException.class, () -> connector.call(), "Calling nextDelay on a null DelayStrategy should throw NPE");
    }

    /**
     * Null ExceptionHandler when createSocket throws IOException leads to NPE.
     */
    @Test
    void testNullExceptionHandlerWhenIOExceptionThrown() {
        InetAddress address = InetAddress.getLoopbackAddress();
        int port = 12358;
        connector = new TestableConnector(address, port, delayStrategy);
        ((TestableConnector) connector).thenThrow(new IOException("io"));
        // Ensure exceptionHandler field stays null (default)
        NullPointerException ex = assertThrows(NullPointerException.class, () -> connector.call(), "Null ExceptionHandler should cause NPE when handling IOException");
    }

    /**
     * Null SocketFactory causes NPE inside createSocket (default implementation).
     */
    @Test
    void testNullSocketFactoryLeadsToNPEInCreateSocket() throws Exception {
        InetAddress address = InetAddress.getLoopbackAddress();
        int port = 12359;
        connector = new DefaultSocketConnector(address, port, delayStrategy);
        Field sfField = DefaultSocketConnector.class.getDeclaredField("socketFactory");
        sfField.setAccessible(true);
        sfField.set(connector, null);
        when(delayStrategy.nextDelay()).thenReturn(SHORT_DELAY_MS);
        assertThrows(NullPointerException.class, () -> connector.call(), "Null SocketFactory should cause NPE inside createSocket");
    }

    /**
     * Verify that an interrupted thread before the first sleep throws
     *  InterruptedException (already covered but kept for completeness).
     */
    @Test
    void testInterruptedBeforeFirstSleepThrowsInterruptedException() {
        InetAddress address = InetAddress.getLoopbackAddress();
        int port = 12360;
        connector = new TestableConnector(address, port, delayStrategy);
        ((TestableConnector) connector).thenReturn(null);
        Thread.currentThread().interrupt();
        assertThrows(InterruptedException.class, () -> connector.call(), "InterruptedException should be thrown immediately if thread is interrupted");
        // clear flag
        Thread.interrupted();
    }
}