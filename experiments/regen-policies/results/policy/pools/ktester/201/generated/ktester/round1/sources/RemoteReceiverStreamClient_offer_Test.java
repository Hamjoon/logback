package ch.qos.logback.core.net.server;

import java.io.ByteArrayOutputStream;
import java.io.Serializable;
import java.util.concurrent.BlockingQueue;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;

@ExtendWith(MockitoExtension.class)
class RemoteReceiverStreamClient_offer_Test {

    private static final String TEST_EVENT = "test event";

    private RemoteReceiverStreamClient client;

    @Mock
    private BlockingQueue<Serializable> mockQueue;

    @BeforeEach
    void setupBeforeEach() {
        // The constructor used in the original code base takes an id and an OutputStream.
        client = new RemoteReceiverStreamClient("someId", new ByteArrayOutputStream());
        client.setQueue(mockQueue);
    }

    /**
     * Supplies the various unchecked exceptions that the underlying queue might throw.
     */
    private static List<Arguments> queueExceptionProvider() {
        List<Arguments> args = new ArrayList<>();
        args.add(Arguments.of(ClassCastException.class));
        args.add(Arguments.of(IllegalArgumentException.class));
        args.add(Arguments.of(RuntimeException.class));
        return args;
    }

    @Test
    void offerReturnsTrueWhenQueueAccepts() {
        // given
        when(mockQueue.offer(TEST_EVENT)).thenReturn(true);
        // when
        boolean result = client.offer(TEST_EVENT);
        // then
        assertTrue(result, "offer should return true when the queue accepts the event");
        verify(mockQueue, times(1)).offer(TEST_EVENT);
    }

    @Test
    void offerReturnsFalseWhenQueueRejects() {
        // given
        when(mockQueue.offer(TEST_EVENT)).thenReturn(false);
        // when
        boolean result = client.offer(TEST_EVENT);
        // then
        assertFalse(result, "offer should return false when the queue rejects the event");
        verify(mockQueue, times(1)).offer(TEST_EVENT);
    }

    @Test
    void offerThrowsIllegalStateExceptionWhenQueueIsNull() {
        // given
        client.setQueue(null);
        // when / then
        assertThrows(IllegalStateException.class, () -> client.offer(TEST_EVENT), "offer should throw IllegalStateException when the internal queue is null");
    }

    @Test
    void offer_successfulOfferWithLinkedBlockingQueue_returnsTrue() {
        // Use a real, unbounded queue – offer always succeeds
        BlockingQueue<Serializable> realQueue = new LinkedBlockingQueue<>();
        client.setQueue(realQueue);
        boolean result = client.offer("hello");
        assertTrue(result, "offer should return true when a real LinkedBlockingQueue accepts the element");
        assertEquals(1, realQueue.size(), "Queue should contain exactly one element after successful offer");
    }

    @Test
    void offer_fullArrayBlockingQueue_returnsFalse() {
        // Capacity 1 queue already contains an element → subsequent offer returns false
        BlockingQueue<Serializable> realQueue = new ArrayBlockingQueue<>(1);
        // fill the queue
        realQueue.offer("firstEvent");
        client.setQueue(realQueue);
        boolean result = client.offer("secondEvent");
        assertFalse(result, "offer should return false when the underlying queue is full");
        assertEquals(1, realQueue.size(), "Queue size must remain unchanged after a failed offer");
    }

    @Test
    void offer_nullEvent_propagatesNullPointerException() {
        // LinkedBlockingQueue throws NPE when null is offered
        BlockingQueue<Serializable> realQueue = new LinkedBlockingQueue<>();
        client.setQueue(realQueue);
        assertThrows(NullPointerException.class, () -> client.offer(null), "offer should propagate NullPointerException thrown by the queue when event is null");
    }

    @ParameterizedTest(name = "{index} => exception={0}")
    @MethodSource("queueExceptionProvider")
    void offer_queueThrowsRuntimeException_propagatesException(Class<? extends RuntimeException> exceptionClass) {
        // given
        when(mockQueue.offer(TEST_EVENT)).thenThrow(exceptionClass);
        // when / then
        RuntimeException thrown = assertThrows(exceptionClass, () -> client.offer(TEST_EVENT), () -> "offer should propagate " + exceptionClass.getSimpleName());
        assertNotNull(thrown);
        verify(mockQueue, times(1)).offer(TEST_EVENT);
    }
}
