package ch.qos.logback.core.net.server;

import java.io.ByteArrayOutputStream;
import java.io.Serializable;
import java.util.concurrent.BlockingQueue;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Date;
import java.util.concurrent.LinkedBlockingQueue;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.*;
import org.mockito.*;

@ExtendWith(MockitoExtension.class)
class RemoteReceiverStreamClient_offer_Test {

    private static final String TEST_EVENT = "test event";

    // constructor that takes a Socket is not needed for the offer() tests.
    private RemoteReceiverStreamClient client;

    // A mock queue that allows us to control the result of offer().
    @Mock
    private BlockingQueue<Serializable> mockQueue;

    // method is executed, which is outside the scope of these tests.
    private ByteArrayOutputStream dummyOutputStream = new ByteArrayOutputStream();

    private static final String DUMMY_ID = "someId";

    /**
     * Simple {@link Serializable} implementation used in a few test cases.
     */
    private static class CustomSerializable implements Serializable {

        private static final long serialVersionUID = 1L;

        private final String payload;

        CustomSerializable(String payload) {
            this.payload = payload;
        }

        @Override
        public String toString() {
            return "CustomSerializable{" + "payload='" + payload + '\'' + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the client with a dummy output stream.
        client = new RemoteReceiverStreamClient(DUMMY_ID, dummyOutputStream);
        // Required by ContextAwareBase
        client.setContext(new ContextBase());
        // Inject the mocked queue.
        client.setQueue(mockQueue);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid cross‑test interference.
        reset(mockQueue);
    }

    @Test
    @DisplayName("offer() delegates to the queue and returns true when the queue accepts the event")
    void testOfferReturnsTrue() {
        // Arrange
        when(mockQueue.offer(TEST_EVENT)).thenReturn(true);
        // Act
        boolean result = client.offer(TEST_EVENT);
        // Assert
        assertTrue(result, "offer() should return true when the underlying queue returns true");
        verify(mockQueue, times(1)).offer(TEST_EVENT);
    }

    @Test
    @DisplayName("offer() delegates to the queue and returns false when the queue rejects the event")
    void testOfferReturnsFalse() {
        // Arrange
        when(mockQueue.offer(TEST_EVENT)).thenReturn(false);
        // Act
        boolean result = client.offer(TEST_EVENT);
        // Assert
        assertFalse(result, "offer() should return false when the underlying queue returns false");
        verify(mockQueue, times(1)).offer(TEST_EVENT);
    }

    @Test
    @DisplayName("offer() throws IllegalStateException when no queue has been set")
    void testOfferWithoutQueueThrows() {
        // Arrange: create a fresh client without calling setQueue()
        RemoteReceiverStreamClient clientWithoutQueue = new RemoteReceiverStreamClient(DUMMY_ID, dummyOutputStream);
        clientWithoutQueue.setContext(new ContextBase());
        // Act & Assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> clientWithoutQueue.offer(TEST_EVENT), "offer() should throw IllegalStateException when the queue is null");
        assertEquals("client has no event queue", ex.getMessage());
    }

    /* -------------------------------------------------------------
     *  1. queue == null → IllegalStateException
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("offer() throws IllegalStateException when internal queue is null")
    void offer_throwsWhenQueueIsNull() {
        // Arrange: a fresh client without calling setQueue()
        RemoteReceiverStreamClient clientWithoutQueue = new RemoteReceiverStreamClient(DUMMY_ID, dummyOutputStream);
        clientWithoutQueue.setContext(new ContextBase());
        // Act & Assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> clientWithoutQueue.offer(new Date()), "Expected IllegalStateException when queue is null");
        assertEquals("client has no event queue", ex.getMessage());
    }

    /* -------------------------------------------------------------
     *  2. queue non‑null → offer returns true
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("offer() returns true when underlying queue returns true")
    void offer_returnsTrue() {
        when(mockQueue.offer("test-event-true")).thenReturn(true);
        assertTrue(client.offer("test-event-true"));
        verify(mockQueue, times(1)).offer("test-event-true");
    }

    /* -------------------------------------------------------------
     *  3. queue non‑null → offer returns false
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("offer() returns false when underlying queue returns false")
    void offer_returnsFalse() {
        when(mockQueue.offer("test-event-false")).thenReturn(false);
        assertFalse(client.offer("test-event-false"));
        verify(mockQueue, times(1)).offer("test-event-false");
    }

    /* -------------------------------------------------------------
     *  4. queue non‑null, null event → true
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("offer() forwards null event and returns true when queue accepts it")
    void offer_nullEvent_returnsTrue() {
        when(mockQueue.offer(null)).thenReturn(true);
        assertTrue(client.offer(null));
        verify(mockQueue, times(1)).offer(null);
    }

    /* -------------------------------------------------------------
     *  5. queue throws RuntimeException → propagate
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("offer() propagates RuntimeException thrown by the queue")
    void offer_propagatesRuntimeException() {
        RuntimeException failure = new RuntimeException("mock queue failure");
        when(mockQueue.offer("runtime-exception-event")).thenThrow(failure);
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> client.offer("runtime-exception-event"), "Expected RuntimeException to be propagated");
        assertSame(failure, thrown);
    }

    /* -------------------------------------------------------------
     *  6. custom Serializable → true / false
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] queue returns {1} for CustomSerializable")
    @CsvSource({ "'payload-true', true", "'payload-false', false" })
    @DisplayName("offer() forwards CustomSerializable and returns the queue's response")
    void offer_customSerializable(String payload, boolean queueResult) {
        CustomSerializable event = new CustomSerializable(payload);
        when(mockQueue.offer(event)).thenReturn(queueResult);
        boolean result = client.offer(event);
        assertEquals(queueResult, result);
        verify(mockQueue, times(1)).offer(event);
    }

    /* -------------------------------------------------------------
     *  7. multiple successive calls with varying responses
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("offer() returns true then false on successive calls")
    void offer_successiveCallsVaryingResponses() {
        // Configure the mock to return true on first call, false on second.
        when(mockQueue.offer(any())).thenReturn(true).thenReturn(false);
        assertTrue(client.offer("first-event"));
        assertFalse(client.offer("second-event"));
        verify(mockQueue).offer("first-event");
        verify(mockQueue).offer("second-event");
        verify(mockQueue, times(2)).offer(any());
    }

    /* -------------------------------------------------------------
     *  8. real LinkedBlockingQueue integration – successful offer
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("offer() works with a real LinkedBlockingQueue (event present after offer)")
    void offer_realQueue_success() {
        BlockingQueue<Serializable> realQueue = new LinkedBlockingQueue<>();
        client.setQueue(realQueue);
        String event = "real-queue-event";
        assertTrue(client.offer(event), "offer() should return true for a real queue");
        assertEquals(event, realQueue.peek(), "The event should be present in the queue after offer");
    }

    /* -------------------------------------------------------------
     *  9. real LinkedBlockingQueue integration – null event → NPE
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("offer() propagates NullPointerException from real queue when event is null")
    void offer_realQueue_nullEvent_throwsNPE() {
        BlockingQueue<Serializable> realQueue = new LinkedBlockingQueue<>();
        client.setQueue(realQueue);
        assertThrows(NullPointerException.class, () -> client.offer(null), "Offering null to a real LinkedBlockingQueue should throw NullPointerException");
    }
}