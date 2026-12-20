package ch.qos.logback.core.net.server;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.OutputStream;
import java.io.Serializable;
import java.util.concurrent.BlockingQueue;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RemoteReceiverStreamClient_offer_Test {

    private RemoteReceiverStreamClient client;

    @Mock
    private BlockingQueue<Serializable> mockQueue;

    private static final String TEST_EVENT = "test event";

    @BeforeEach
    void setupBeforeEach() {
        // Use the constructor that accepts an OutputStream; we don't need a real stream for offer()
        client = new RemoteReceiverStreamClient("someId", (OutputStream) null);
        client.setQueue(mockQueue);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interaction bleed‑through between tests
        reset(mockQueue);
    }

    @Test
    void offer_WithNullQueue_ThrowsIllegalStateException() {
        // Arrange: a client without a queue
        RemoteReceiverStreamClient clientWithoutQueue = new RemoteReceiverStreamClient("id", (OutputStream) null);
        // Act & Assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> clientWithoutQueue.offer(TEST_EVENT));
        assertEquals("client has no event queue", ex.getMessage());
    }

    @Test
    void offer_QueueAcceptsEvent_ReturnsTrue() {
        // Arrange
        when(mockQueue.offer(TEST_EVENT)).thenReturn(true);
        // Act
        boolean result = client.offer(TEST_EVENT);
        // Assert
        assertTrue(result, "offer should return true when the underlying queue returns true");
        verify(mockQueue, times(1)).offer(TEST_EVENT);
    }

    @Test
    void offer_QueueRejectsEvent_ReturnsFalse() {
        // Arrange
        when(mockQueue.offer(TEST_EVENT)).thenReturn(false);
        // Act
        boolean result = client.offer(TEST_EVENT);
        // Assert
        assertFalse(result, "offer should return false when the underlying queue returns false");
        verify(mockQueue, times(1)).offer(TEST_EVENT);
    }

    @Test
    void offer_NullEvent_PropagatesNullPointerException() {
        // Arrange: the mock queue throws NPE when offered a null element
        when(mockQueue.offer(null)).thenThrow(new NullPointerException("null element"));
        // Act & Assert
        NullPointerException ex = assertThrows(NullPointerException.class, () -> client.offer(null));
        assertEquals("null element", ex.getMessage());
        verify(mockQueue, times(1)).offer(null);
    }

    @Test
    void offer_QueueThrowsIllegalArgumentException_Propagates() {
        // Arrange: simulate a queue that rejects the element with an IllegalArgumentException
        when(mockQueue.offer("event-3")).thenThrow(new IllegalArgumentException("bad argument"));
        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> client.offer("event-3"));
        assertEquals("bad argument", ex.getMessage());
        verify(mockQueue, times(1)).offer("event-3");
    }

    @Test
    void offer_QueueThrowsClassCastException_Propagates() {
        // Arrange: create a dummy Serializable that the queue treats as the wrong type
        Serializable badEvent = mock(Serializable.class);
        when(mockQueue.offer(badEvent)).thenThrow(new ClassCastException("cannot cast"));
        // Act & Assert
        ClassCastException ex = assertThrows(ClassCastException.class, () -> client.offer(badEvent));
        assertEquals("cannot cast", ex.getMessage());
        verify(mockQueue, times(1)).offer(badEvent);
    }

    @Test
    void offer_QueueFull_ReturnsFalse() {
        // This test mirrors the "offer_queueFull" scenario from the JSON.
        // The mock queue is configured to return false, which is the typical
        // behaviour of a bounded queue when it is full.
        when(mockQueue.offer("event-2")).thenReturn(false);
        boolean result = client.offer("event-2");
        assertFalse(result, "When the queue is full, offer should return false");
        verify(mockQueue, times(1)).offer("event-2");
    }

    @Test
    void offer_Successful_WithUnboundedQueue_ReturnsTrue() {
        // Mirrors the "offer_successful" scenario: an unbounded queue accepts the event.
        when(mockQueue.offer("event-1")).thenReturn(true);
        boolean result = client.offer("event-1");
        assertTrue(result, "Unbounded queue should accept the event and return true");
        verify(mockQueue, times(1)).offer("event-1");
    }
}
