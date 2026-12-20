package ch.qos.logback.core.net.server;

import java.io.ByteArrayOutputStream;
import java.io.Serializable;
import java.util.concurrent.BlockingQueue;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RemoteReceiverStreamClient_setQueue_Test {

    private RemoteReceiverStreamClient client;

    @Mock
    private BlockingQueue<Serializable> mockQueue;

    /**
     * Create a client instance that does not try to use a real socket.
     * The output stream is a dummy one because the {@code run()} method
     * will never be started in these tests – we only verify the interaction
     * with the queue set via {@code setQueue()}.
     */
    @BeforeEach
    void setupBeforeEach() {
        client = new RemoteReceiverStreamClient("testId", new ByteArrayOutputStream());
        // The client extends ContextAwareBase; a context is not required for
        // the behaviour we are testing, so we skip it.
        client.setQueue(mockQueue);
    }

    @Test
    void setQueue_assignsQueue_and_offerDelegatesToQueue() {
        // Given
        String event = "sample event";
        // When
        client.offer(event);
        // Then
        verify(mockQueue, times(1)).offer(event);
        verifyNoMoreInteractions(mockQueue);
    }

    @Test
    void setQueue_canBeReplacedAndSubsequentOffersUseNewQueue() {
        // Given a second mock queue
        @SuppressWarnings("unchecked")
        BlockingQueue<Serializable> secondMock = mock(BlockingQueue.class);
        String firstEvent = "first";
        String secondEvent = "second";
        // When: first offer goes to the initially injected queue
        client.offer(firstEvent);
        // Replace the queue at runtime
        client.setQueue(secondMock);
        // Offer another event
        client.offer(secondEvent);
        // Then: verify each queue received exactly the events intended for it
        verify(mockQueue, times(1)).offer(firstEvent);
        verifyNoMoreInteractions(mockQueue);
        verify(secondMock, times(1)).offer(secondEvent);
        verifyNoMoreInteractions(secondMock);
    }

    @Test
    void setQueue_nullQueue_causesOfferToThrowNullPointerException() {
        // Given a null queue
        client.setQueue(null);
        // When / Then
        Assertions.assertThrows(NullPointerException.class, () -> client.offer("anything"));
    }

    @Test
    @DisplayName("offer propagates exception thrown by the underlying queue")
    void offer_propagatesQueueException() {
        // Given: the mock queue throws an exception on offer()
        doThrow(new IllegalStateException("queue failure")).when(mockQueue).offer(any());
        // When / Then: the exception should bubble up unchanged
        IllegalStateException ex = Assertions.assertThrows(IllegalStateException.class, () -> client.offer("event"));
        Assertions.assertEquals("queue failure", ex.getMessage());
        verify(mockQueue, times(1)).offer("event");
    }
}
