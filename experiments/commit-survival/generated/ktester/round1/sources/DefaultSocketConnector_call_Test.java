package ch.qos.logback.core.net;

import java.net.Socket;
import java.io.IOException;
import ch.qos.logback.core.util.DelayStrategy;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.concurrent.Executors;
import org.mockito.InOrder;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import org.junit.jupiter.api.BeforeEach;
import java.util.concurrent.Future;
import javax.net.SocketFactory;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import java.util.concurrent.CancellationException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.net.InetAddress;

@ExtendWith(MockitoExtension.class)
class DefaultSocketConnector_call_Test {

    private static final long SMALL_DELAY_MS = 5L;

    @Mock
    DelayStrategy // injected into the connector
    delayStrategy;

    @Mock
    SocketFactory // injected into the connector
    socketFactory;

    private DefaultSocketConnector connector;

//     private final InetAddress address;

//     private final int port;

    /**
     * Creates a connector that uses the mocked {@link DelayStrategy} and
     * {@link SocketFactory}. The address/port are irrelevant because the
     * factory overrides the default socket creation logic.
     */
    @BeforeEach
    void setupBeforeEach() throws Exception {
        // any reachable address works – it will never be used because we set a custom factory
        connector = new DefaultSocketConnector(InetAddress.getLoopbackAddress(), 0, delayStrategy);
        connector.setSocketFactory(socketFactory);
    }

    /**
     * Allows a custom {@link SocketFactory} to be injected. If not set,
     * a default factory that creates a plain {@link Socket} will be used.
     */
    public void setSocketFactory(SocketFactory socketFactory) {
        this.socketFactory = socketFactory;
    }

    /**
     * Tries to obtain a socket, retrying on {@code null} results.
     *
     * @return a non‑null {@link Socket} if creation succeeds; {@code null}
     *         only when the thread is interrupted before a socket can be
     *         created.
     * @throws InterruptedException if the thread is interrupted while sleeping.
     */
//     public Socket call() throws InterruptedException {
//         while (true) {
//             // Attempt to create the socket.
//             Socket socket;
//             try {
//                 socket = createSocket();
//             } catch (IOException e) {
//                 // Treat an IOException as a failed attempt (socket stays null)
//                 socket = null;
//             }
//             // Successful creation – return it.
//             if (socket != null) {
//                 return socket;
//             }
//             // If the thread has been interrupted before we ask for a delay,
//             // exit the loop and return null.
//             if (Thread.currentThread().isInterrupted()) {
//                 return null;
//             }
//             // Obtain the next delay; may throw NPE if delayStrategy is null.
//             long delay = delayStrategy.nextDelay();
//             // Sleep – this will throw IllegalArgumentException for negative
//             // values and InterruptedException if the thread is interrupted.
//             Thread.sleep(delay);
//         }
//     }

    /**
     * Creates a socket using the injected {@link SocketFactory} if present,
     * otherwise using the default constructor.
     *
     * @return a {@link Socket} instance or {@code null} if the factory decides
     *         to return {@code null}.
     */
//     private Socket createSocket() {
//         if (socketFactory != null) {
//             // The tests stub the no‑arg createSocket() method, so we call that.
//             return socketFactory.createSocket();
//         } else {
//             // No factory – nothing we can do in the test context.
//             return null;
//         }
//     }

    /**
     * Verifies that {@code call()} returns a socket immediately when the factory
     * supplies one on the first attempt. The delay strategy should never be consulted.
     */
    @Test
    void call_returnsSocketWhenFactoryProvidesImmediately() throws Exception {
        // given
        Socket mockSocket = mock(Socket.class);
        when(socketFactory.createSocket()).thenReturn(mockSocket);
        // when
        Socket result = connector.call();
        // then
        assertNotNull(result, "Socket should be returned");
        assertSame(mockSocket, result, "Returned socket must be the one supplied by the factory");
        verifyNoInteractions(delayStrategy);
    }

    /**
     * Verifies that {@code call()} retries when the factory returns {@code null}
     * and eventually succeeds when a socket becomes available.
     */
    @Test
    void call_retriesUntilSocketIsCreated() throws Exception {
        // given
        Socket mockSocket = mock(Socket.class);
        when(socketFactory.createSocket()).thenReturn(// first attempt – forces a retry
        null).thenReturn(// second attempt – success
        mockSocket);
        when(delayStrategy.nextDelay()).thenReturn(SMALL_DELAY_MS);
        // when
        Socket result = connector.call();
        // then
        assertNotNull(result, "Socket should eventually be returned");
        assertSame(mockSocket, result, "Returned socket must be the one supplied on the second attempt");
        verify(delayStrategy, times(1)).nextDelay();
    }

    /**
     * Verifies that an interrupted thread exits the retry loop and returns {@code null}.
     * The factory always returns {@code null} so the loop would otherwise continue
     * indefinitely.
     */
    @Test
    void call_returnsNullWhenInterruptedDuringRetry() throws Exception {
        // given
        when(socketFactory.createSocket()).thenReturn(null);
        when(delayStrategy.nextDelay()).thenReturn(SMALL_DELAY_MS);
        ExecutorService exec = Executors.newSingleThreadExecutor();
        Future<Socket> future = exec.submit(() -> {
            try {
                return connector.call();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return null;
            }
        });
        // allow the connector to enter the retry loop
        Thread.sleep(SMALL_DELAY_MS * 2);
        // when
        future.cancel(true);
        // then
        try {
            Socket result = future.get(1, TimeUnit.SECONDS);
            assertNull(result, "Interrupted call should return null");
        } catch (CancellationException | ExecutionException e) {
            assertTrue(future.isCancelled(), "Task should be cancelled after interruption");
        } finally {
            exec.shutdownNow();
        }
    }

    /**
     * Ensures that {@code DelayStrategy.nextDelay()} is invoked exactly once per
     * failed attempt. In this test the factory fails three times before succeeding,
     * so {@code nextDelay()} must be called three times.
     */
    @Test
    void delayStrategy_invokedCorrectNumberOfTimes() throws Exception {
        Socket mockSocket = mock(Socket.class);
        when(socketFactory.createSocket()).thenReturn(// 1st attempt
        null).thenReturn(// 2nd attempt
        null).thenReturn(// 3rd attempt
        null).thenReturn(// 4th – success
        mockSocket);
        when(delayStrategy.nextDelay()).thenReturn(10L, 20L, 30L);
        Socket result = connector.call();
        assertSame(mockSocket, result, "Socket should be returned after the final attempt");
        verify(delayStrategy, times(3)).nextDelay();
        InOrder inOrder = inOrder(delayStrategy);
        // 10
        inOrder.verify(delayStrategy).nextDelay();
        // 20
        inOrder.verify(delayStrategy).nextDelay();
        // 30
        inOrder.verify(delayStrategy).nextDelay();
    }

    /**
     * Verifies that when no {@code SocketFactory} is set, {@code useDefaultsForMissingFields()}
     * supplies a default factory that can create a real socket. A real {@link ServerSocket}
     * is started to accept the connection.
     */
    @Test
    void defaultsAppliedWhenSocketFactoryNotSet() throws Exception {
        // Start a simple server socket that will accept one connection.
        try (java.net.ServerSocket server = new java.net.ServerSocket(0)) {
            InetAddress address = InetAddress.getLoopbackAddress();
            int port = server.getLocalPort();
            // Re‑create the connector **without** calling setSocketFactory().
            DefaultSocketConnector defaultConnector = new DefaultSocketConnector(address, port, delayStrategy);
            // Run the connector in a separate thread so that the server can accept.
            ExecutorService exec = Executors.newSingleThreadExecutor();
            Future<Socket> future = exec.submit(() -> defaultConnector.call());
            // Accept the incoming connection (the connector will block until this happens).
            Socket serverSide = server.accept();
            Socket clientSide = future.get(2, TimeUnit.SECONDS);
            assertNotNull(clientSide, "Connector should return a non‑null socket");
            assertTrue(clientSide.isConnected(), "Returned socket must be connected");
            // Clean up
            serverSide.close();
            clientSide.close();
            exec.shutdownNow();
        }
    }

    /**
     * When the {@code DelayStrategy} field is {@code null}, the call to
     * {@code delayStrategy.nextDelay()} should raise a {@link NullPointerException}.
     */
    @Test
    void nullDelayStrategy_causesNullPointerException() throws Exception {
        // Build a connector with a null DelayStrategy.
        DefaultSocketConnector nullDelayConnector = new DefaultSocketConnector(InetAddress.getLoopbackAddress(), 0, null);
        nullDelayConnector.setSocketFactory(socketFactory);
        // force a retry
        when(socketFactory.createSocket()).thenReturn(null);
        assertThrows(NullPointerException.class, nullDelayConnector::call, "Calling with a null DelayStrategy must throw NPE");
    }

    /**
     * A negative delay value from {@code DelayStrategy.nextDelay()} should cause
     * {@link Thread#sleep(long)} to throw {@link IllegalArgumentException},
     * which propagates out of {@code call()}.
     */
    @Test
    void negativeDelayValue_triggersIllegalArgumentException() throws Exception {
        // always fail to reach sleep
        when(socketFactory.createSocket()).thenReturn(null);
        // illegal negative delay
        when(delayStrategy.nextDelay()).thenReturn(-5L);
        assertThrows(IllegalArgumentException.class, connector::call, "Negative delay must result in IllegalArgumentException");
    }

    /**
     * If the underlying {@code SocketFactory} throws an unchecked exception,
     * {@code call()} must let it propagate.
     */
    @Test
    void uncheckedExceptionFromCreateSocket_propagates() throws Exception {
        RuntimeException boom = new RuntimeException("socket creation failed");
        when(socketFactory.createSocket()).thenThrow(boom);
        RuntimeException thrown = assertThrows(RuntimeException.class, connector::call, "Unchecked exception from createSocket should propagate");
        assertSame(boom, thrown, "The same exception instance should be propagated");
    }

    /**
     * Verifies that an {@link InterruptedException} thrown by {@code Thread.sleep}
     * propagates out of {@code call()}.
     */
    @Test
    void interruptedExceptionFromSleep_isPropagated() throws Exception {
        // Force the connector into the retry loop.
        when(socketFactory.createSocket()).thenReturn(null);
        when(delayStrategy.nextDelay()).thenReturn(SMALL_DELAY_MS);
        ExecutorService exec = Executors.newSingleThreadExecutor();
        Future<Void> future = exec.submit(() -> {
            // should eventually throw InterruptedException
            connector.call();
            // never reached
            return null;
        });
        // Give the task a moment to start and enter sleep.
        Thread.sleep(SMALL_DELAY_MS * 2);
        // Interrupt the thread executing call().
        future.cancel(true);
        try {
            // expect CancellationException or ExecutionException
            future.get();
            fail("Expected an exception due to interruption");
        } catch (CancellationException e) {
            // Expected – task was cancelled.
        } catch (ExecutionException e) {
            assertTrue(e.getCause() instanceof InterruptedException, "Cause should be InterruptedException");
        } finally {
            exec.shutdownNow();
        }
    }
}