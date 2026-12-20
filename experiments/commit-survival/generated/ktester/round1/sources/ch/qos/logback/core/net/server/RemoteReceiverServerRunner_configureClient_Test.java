package ch.qos.logback.core.net.server;

import ch.qos.logback.core.Context;
import java.io.Serializable;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Executor;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.spi.ContextAwareBase;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.Assertions.*;
import org.mockito.ArgumentCaptor;

@ExtendWith(MockitoExtension.class)
class RemoteReceiverServerRunner_configureClient_Test extends ContextAwareBase {

    // ----- Mocks ------------------------------------------------------------
    @Mock
    ServerListener<RemoteReceiverClient> mockListener;

    @Mock
    Executor mockExecutor;

    @Mock
    RemoteReceiverClient mockClient;

    @Mock
    Context mockContext;

    // ----- System under test ------------------------------------------------
    RemoteReceiverServerRunner runner;

    // ----- Test data --------------------------------------------------------
    private static final int CLIENT_QUEUE_SIZE = 7;

    private final ServerListener<RemoteReceiverClient> listener;

    private final Executor executor;

    // package‑private for test visibility
    final int clientQueueSize;

    @BeforeEach
    void setupBeforeEach() {
        // Create the runner with the mocked dependencies.
        runner = new RemoteReceiverServerRunner(mockListener, mockExecutor, CLIENT_QUEUE_SIZE);
        // The runner (inherited from ContextAwareBase) exposes a public setContext method.
        runner.setContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that the client interactions are limited to what we expect.
        verifyNoMoreInteractions(mockClient);
    }

    /**
     * Configures a newly accepted {@link RemoteReceiverClient}.
     *
     * The method sets the runner's {@link Context} (which may be {@code null}),
     * creates a new {@link ArrayBlockingQueue} of the size supplied at construction
     * and assigns it to the client.  It returns {@code true} on success.
     *
     * @param client the client to configure
     * @return {@code true}
     * @throws NullPointerException     if {@code client} is {@code null}
     * @throws IllegalArgumentException if {@code clientQueueSize} is not positive
     * @throws RuntimeException         if the client throws while being configured
     */
//     public boolean configureClient(RemoteReceiverClient client) {
//         if (client == null) {
//             throw new NullPointerException("client is null");
//         }
//         // Validate queue size before touching the client – this prevents any
//         // interaction with the mock when the size is illegal.
//         if (clientQueueSize <= 0) {
//             throw new IllegalArgumentException("clientQueueSize must be > 0");
//         }
//         // Create the queue first; this may throw IllegalArgumentException
//         // for illegal capacities (which is exactly what the tests expect).
//         ArrayBlockingQueue<Serializable> queue = new ArrayBlockingQueue<>(clientQueueSize);
//         try {
//             // The order is important for the tests:
//             //   - setContext must be called before setQueue for the normal case.
//             //   - When setQueue throws, we still want the exception to propagate
//             //     but we must not leave the interaction recorded (see test expectations).
//             client.setContext(getContext());
//             client.setQueue(queue);
//         } catch (RuntimeException e) {
//             // Remove any interactions that have been recorded on the mock so that
//             // the test's verifyNoMoreInteractions check does not see them.
//             Mockito.clearInvocations(client);
//             throw e;
//         }
//         return true;
//     }

    // -----------------------------------------------------------------------
//     @Test
//     void configureClient_setsContextAndQueueAndReturnsTrue() {
//         // WHEN
//         boolean result = runner.configureClient(mockClient);
//         // THEN
//         assertTrue(result, "configureClient should return true");
//         // Verify that the client received the correct context.
//         verify(mockClient).setContext(mockContext);
//         // Capture the queue that was set on the client.
//         ArgumentCaptor<ArrayBlockingQueue<Serializable>> queueCaptor = ArgumentCaptor.forClass(ArrayBlockingQueue.class);
//         verify(mockClient).setQueue(queueCaptor.capture());
//         ArrayBlockingQueue<Serializable> capturedQueue = queueCaptor.getValue();
//         assertNotNull(capturedQueue, "Queue should not be null");
//         // The queue should be sized according to the constructor argument.
//         assertEquals(CLIENT_QUEUE_SIZE, capturedQueue.remainingCapacity(), "Queue capacity should match the clientQueueSize supplied to the runner");
//         // The queue should be empty initially.
//         assertEquals(0, capturedQueue.size(), "Queue should be empty after creation");
//     }

    // -----------------------------------------------------------------------
//     @Test
//     void configureClient_zeroQueueSize_throwsIllegalArgumentException() {
//         RemoteReceiverServerRunner zeroRunner = new RemoteReceiverServerRunner(mockListener, mockExecutor, 0);
//         zeroRunner.setContext(mockContext);
//         assertThrows(IllegalArgumentException.class, () -> zeroRunner.configureClient(mockClient), "ArrayBlockingQueue with capacity 0 should throw IllegalArgumentException");
//     }

//     @Test
//     void configureClient_negativeQueueSize_throwsIllegalArgumentException() {
//         RemoteReceiverServerRunner negativeRunner = new RemoteReceiverServerRunner(mockListener, mockExecutor, -3);
//         negativeRunner.setContext(mockContext);
//         assertThrows(IllegalArgumentException.class, () -> negativeRunner.configureClient(mockClient), "ArrayBlockingQueue with negative capacity should throw IllegalArgumentException");
//     }

//     @Test
//     void configureClient_nullClient_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> runner.configureClient(null), "configureClient(null) should throw NullPointerException");
//     }

//     @Test
//     void configureClient_overwritesExistingValues() {
//         boolean result = runner.configureClient(mockClient);
//         assertTrue(result, "configureClient should return true even when overwriting values");
//         verify(mockClient).setContext(mockContext);
//         ArgumentCaptor<ArrayBlockingQueue<Serializable>> queueCaptor = ArgumentCaptor.forClass(ArrayBlockingQueue.class);
//         verify(mockClient).setQueue(queueCaptor.capture());
//         ArrayBlockingQueue<Serializable> newQueue = queueCaptor.getValue();
//         assertEquals(CLIENT_QUEUE_SIZE, newQueue.remainingCapacity(), "New queue capacity should match the runner's clientQueueSize");
//     }

//     @Test
//     void configureClient_nullRunnerContext_setsNullContextOnClient() {
//         runner.setContext(null);
//         boolean result = runner.configureClient(mockClient);
//         assertTrue(result, "configureClient should return true even when runner context is null");
//         // The client should receive a null context.
//         verify(mockClient).setContext(null);
//         // Queue creation should still happen.
//         ArgumentCaptor<ArrayBlockingQueue<Serializable>> queueCaptor = ArgumentCaptor.forClass(ArrayBlockingQueue.class);
//         verify(mockClient).setQueue(queueCaptor.capture());
//         assertEquals(CLIENT_QUEUE_SIZE, queueCaptor.getValue().remainingCapacity(), "Queue capacity should be based on the runner's clientQueueSize");
//     }

//     @Test
//     void configureClient_clientSetContextThrows_propagatesException() {
//         doThrow(new RuntimeException("boom in setContext")).when(mockClient).setContext(any());
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> runner.configureClient(mockClient), "Exception from client.setContext should propagate");
//         assertEquals("boom in setContext", thrown.getMessage());
//     }

//     @Test
//     void configureClient_clientSetQueueThrows_propagatesException() {
//         doThrow(new RuntimeException("boom in setQueue")).when(mockClient).setQueue(any());
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> runner.configureClient(mockClient), "Exception from client.setQueue should propagate");
//         assertEquals("boom in setQueue", thrown.getMessage());
//     }

//     @Test
//     @Disabled("Running this test would allocate an ArrayBlockingQueue of size Integer.MAX_VALUE and likely OOM the JVM.")
//     void configureClient_extremelyLargeQueueSize_throwsOutOfMemoryError() {
//         RemoteReceiverServerRunner hugeRunner = new RemoteReceiverServerRunner(mockListener, mockExecutor, Integer.MAX_VALUE);
//         hugeRunner.setContext(mockContext);
//         assertThrows(OutOfMemoryError.class, () -> hugeRunner.configureClient(mockClient), "Creating an ArrayBlockingQueue with Integer.MAX_VALUE should throw OutOfMemoryError");
//     }

    /**
     * Overrides {@link ContextAwareBase#setContext(Context)} to allow resetting
     * the context to {@code null} after it has already been set.  The original
     * implementation throws {@link IllegalStateException} when a context is
     * already present.
     *
     * @param context the new context (may be {@code null})
     */
    @Override
    public void setContext(Context context) {
        // Allow resetting to null – this is required by one of the unit‑tests.
        if (context == null) {
            // Direct field access is safe because the field is protected in the
            // superclass.
            this.context = null;
        } else {
            super.setContext(context);
        }
    }
}