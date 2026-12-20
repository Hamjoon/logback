package ch.qos.logback.core.net.server;

import java.io.Serializable;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Executor;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.ArgumentCaptor;
// Logback context type (used by RemoteReceiverServerRunner)
import ch.qos.logback.core.Context;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class RemoteReceiverServerRunner_configureClient_Test {

    // Mocks that are shared across all tests
    private static ServerListener<RemoteReceiverClient> mockListener;

    private static Executor mockExecutor;

    @BeforeAll
    static void setupBeforeAll() {
        mockListener = mock(ServerListener.class);
        mockExecutor = mock(Executor.class);
        mockListener = mock(ServerListener.class);
        mockExecutor = mock(Executor.class);
    }

    private static Stream<Arguments> provideSuccessfulConfigurations() {
        Context mockContext = mock(Context.class);
        return Stream.of(// positive size, non‑null context
        Arguments.of(5, mockContext, "mock Context"), // size 1, null context
        Arguments.of(1, null, "null Context"), // size 3, null context (additional group in JSON)
        Arguments.of(3, null, "null Context"), // size 1000, non‑null context (large queue)
        Arguments.of(1000, mockContext, "mock Context"));
    }

    private static Stream<Arguments> provideInvalidQueueSizes() {
        return Stream.of(Arguments.of(-3), Arguments.of(-1), // zero capacity is illegal for ArrayBlockingQueue
        Arguments.of(0));
    }

    @Test
    void configureClient_setsContextAndQueue_andReturnsTrue() {
        // GIVEN
        final int clientQueueSize = 10;
        RemoteReceiverServerRunner runner = spy(new RemoteReceiverServerRunner(mockListener, mockExecutor, clientQueueSize));
        // Stub the protected getContext() method to return a mock Context
        Context mockContext = mock(Context.class);
        doReturn(mockContext).when(runner).getContext();
        RemoteReceiverClient mockClient = mock(RemoteReceiverClient.class);
        // WHEN
        boolean result = runner.configureClient(mockClient);
        // THEN
        assertTrue(result, "configureClient should return true");
        // Verify that the client received the expected context
        verify(mockClient, times(1)).setContext(mockContext);
        // Capture the queue that was set on the client
        ArgumentCaptor<ArrayBlockingQueue<Serializable>> queueCaptor = ArgumentCaptor.forClass(ArrayBlockingQueue.class);
        verify(mockClient, times(1)).setQueue(queueCaptor.capture());
        ArrayBlockingQueue<Serializable> capturedQueue = queueCaptor.getValue();
        assertNotNull(capturedQueue, "Queue should not be null");
        // The queue should be empty initially and have the configured capacity
        assertEquals(0, capturedQueue.size(), "Newly created queue should be empty");
        assertEquals(clientQueueSize, capturedQueue.remainingCapacity(), "Queue capacity should match the clientQueueSize supplied to the runner");
    }

    /**
     * Parameterized test that verifies a successful configuration for
     * positive queue sizes and both non‑null and null contexts.
     *
     * The runner should:
     * <ul>
     *   <li>set the (possibly null) context on the client,</li>
     *   <li>create an {@link ArrayBlockingQueue} with the requested capacity,</li>
     *   <li>return {@code true}.</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] size={0}, context={2}")
    @MethodSource("provideSuccessfulConfigurations")
    void configureClient_successful(int clientQueueSize, Context stubbedContext, String contextDescription) {
        // GIVEN
        RemoteReceiverServerRunner runner = spy(new RemoteReceiverServerRunner(mockListener, mockExecutor, clientQueueSize));
        // Stub protected getContext() to return the desired context (may be null)
        doReturn(stubbedContext).when(runner).getContext();
        RemoteReceiverClient mockClient = mock(RemoteReceiverClient.class);
        // WHEN
        boolean result = runner.configureClient(mockClient);
        // THEN
        assertTrue(result, "configureClient should return true");
        // Verify that the client received the expected context (null is allowed)
        verify(mockClient, times(1)).setContext(stubbedContext);
        // Capture the queue that was set on the client
        ArgumentCaptor<ArrayBlockingQueue<Serializable>> queueCaptor = ArgumentCaptor.forClass(ArrayBlockingQueue.class);
        verify(mockClient, times(1)).setQueue(queueCaptor.capture());
        ArrayBlockingQueue<Serializable> capturedQueue = queueCaptor.getValue();
        assertNotNull(capturedQueue, "Queue should not be null");
        assertEquals(0, capturedQueue.size(), "Newly created queue should be empty");
        assertEquals(clientQueueSize, capturedQueue.remainingCapacity(), "Queue capacity should match the clientQueueSize supplied to the runner");
    }

    /**
     * Verify that an {@link IllegalArgumentException} is thrown when the
     * runner is constructed with a non‑positive queue size.
     *
     * The exception originates from {@link ArrayBlockingQueue}'s constructor.
     */
    @ParameterizedTest(name = "[{index}] size={0}")
    @MethodSource("provideInvalidQueueSizes")
    void configureClient_invalidQueueSize_throwsIllegalArgumentException(int clientQueueSize) {
        // GIVEN
        RemoteReceiverServerRunner runner = spy(new RemoteReceiverServerRunner(mockListener, mockExecutor, clientQueueSize));
        // Stub getContext() – value does not matter because construction will fail first
        doReturn(mock(Context.class)).when(runner).getContext();
        RemoteReceiverClient mockClient = mock(RemoteReceiverClient.class);
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> runner.configureClient(mockClient), "ArrayBlockingQueue should reject non‑positive capacity");
    }

    /**
     * Verify that a {@link NullPointerException} is thrown when a {@code null}
     * client is passed to {@code configureClient}.
     */
    @Test
    void configureClient_nullClient_throwsNullPointerException() {
        // GIVEN
        int clientQueueSize = 4;
        RemoteReceiverServerRunner runner = spy(new RemoteReceiverServerRunner(mockListener, mockExecutor, clientQueueSize));
        doReturn(mock(Context.class)).when(runner).getContext();
        RemoteReceiverClient nullClient = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> runner.configureClient(nullClient), "Calling configureClient with a null client should throw NPE");
    }
}
