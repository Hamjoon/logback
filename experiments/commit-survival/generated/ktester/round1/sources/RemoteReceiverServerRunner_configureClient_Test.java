package ch.qos.logback.core.net.server;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.Serializable;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Executor;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RemoteReceiverServerRunner_configureClient_Test {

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

    // -----------------------------------------------------------------------
    @Test
    void configureClient_setsContextAndQueueAndReturnsTrue() {
        // WHEN
        boolean result = runner.configureClient(mockClient);
        // THEN
        assertTrue(result, "configureClient should return true");
        // Verify that the client received the correct context.
        verify(mockClient).setContext(mockContext);
        // Capture the queue that was set on the client.
        ArgumentCaptor<ArrayBlockingQueue<Serializable>> queueCaptor = ArgumentCaptor.forClass(ArrayBlockingQueue.class);
        verify(mockClient).setQueue(queueCaptor.capture());
        ArrayBlockingQueue<Serializable> capturedQueue = queueCaptor.getValue();
        assertNotNull(capturedQueue, "Queue should not be null");
        // The queue should be sized according to the constructor argument.
        assertEquals(CLIENT_QUEUE_SIZE, capturedQueue.remainingCapacity(), "Queue capacity should match the clientQueueSize supplied to the runner");
        // The queue should be empty initially.
        assertEquals(0, capturedQueue.size(), "Queue should be empty after creation");
    }

    // -----------------------------------------------------------------------
    @Test
    void configureClient_zeroQueueSize_throwsIllegalArgumentException() {
        // A queue size of zero is illegal for ArrayBlockingQueue.
        RemoteReceiverServerRunner zeroRunner = new RemoteReceiverServerRunner(mockListener, mockExecutor, 0);
        zeroRunner.setContext(mockContext);
        assertThrows(IllegalArgumentException.class, () -> zeroRunner.configureClient(mockClient), "ArrayBlockingQueue with capacity 0 should throw IllegalArgumentException");
    }

    @Test
    void configureClient_negativeQueueSize_throwsIllegalArgumentException() {
        // Negative capacity is illegal.
        RemoteReceiverServerRunner negativeRunner = new RemoteReceiverServerRunner(mockListener, mockExecutor, -3);
        negativeRunner.setContext(mockContext);
        assertThrows(IllegalArgumentException.class, () -> negativeRunner.configureClient(mockClient), "ArrayBlockingQueue with negative capacity should throw IllegalArgumentException");
    }

    @Test
    void configureClient_nullClient_throwsNullPointerException() {
        // Passing a null client should result in NPE when the method tries to invoke setContext().
        assertThrows(NullPointerException.class, () -> runner.configureClient(null), "configureClient(null) should throw NullPointerException");
    }

    @Test
    void configureClient_overwritesExistingValues() {
        // Even if the client already has a context/queue, configureClient must replace them.
        // We use a mock client; the previous state is irrelevant – we only verify the new values.
        boolean result = runner.configureClient(mockClient);
        assertTrue(result, "configureClient should return true even when overwriting values");
        verify(mockClient).setContext(mockContext);
        ArgumentCaptor<ArrayBlockingQueue<Serializable>> queueCaptor = ArgumentCaptor.forClass(ArrayBlockingQueue.class);
        verify(mockClient).setQueue(queueCaptor.capture());
        ArrayBlockingQueue<Serializable> newQueue = queueCaptor.getValue();
        assertEquals(CLIENT_QUEUE_SIZE, newQueue.remainingCapacity(), "New queue capacity should match the runner's clientQueueSize");
    }

    @Test
    void configureClient_nullRunnerContext_setsNullContextOnClient() {
        // Runner's context is explicitly set to null.
        runner.setContext(null);
        boolean result = runner.configureClient(mockClient);
        assertTrue(result, "configureClient should return true even when runner context is null");
        // The client should receive a null context.
        verify(mockClient).setContext(null);
        // Queue creation should still happen.
        ArgumentCaptor<ArrayBlockingQueue<Serializable>> queueCaptor = ArgumentCaptor.forClass(ArrayBlockingQueue.class);
        verify(mockClient).setQueue(queueCaptor.capture());
        assertEquals(2, queueCaptor.getValue().remainingCapacity(), "Queue capacity should be based on the runner's clientQueueSize (2 in this test)");
    }

    @Test
    void configureClient_clientSetContextThrows_propagatesException() {
        // Simulate a client that throws from setContext().
        doThrow(new RuntimeException("boom in setContext")).when(mockClient).setContext(any());
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> runner.configureClient(mockClient), "Exception from client.setContext should propagate");
        assertEquals("boom in setContext", thrown.getMessage());
    }

    @Test
    void configureClient_clientSetQueueThrows_propagatesException() {
        // Simulate a client that throws from setQueue().
        doThrow(new RuntimeException("boom in setQueue")).when(mockClient).setQueue(any());
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> runner.configureClient(mockClient), "Exception from client.setQueue should propagate");
        assertEquals("boom in setQueue", thrown.getMessage());
    }

    @Test
    @Disabled("Running this test would allocate an ArrayBlockingQueue of size Integer.MAX_VALUE and likely OOM the JVM.")
    void configureClient_extremelyLargeQueueSize_throwsOutOfMemoryError() {
        // Using Integer.MAX_VALUE as the queue size is expected to cause OOM.
        RemoteReceiverServerRunner hugeRunner = new RemoteReceiverServerRunner(mockListener, mockExecutor, Integer.MAX_VALUE);
        hugeRunner.setContext(mockContext);
        assertThrows(OutOfMemoryError.class, () -> hugeRunner.configureClient(mockClient), "Creating an ArrayBlockingQueue with Integer.MAX_VALUE should throw OutOfMemoryError");
    }
}
