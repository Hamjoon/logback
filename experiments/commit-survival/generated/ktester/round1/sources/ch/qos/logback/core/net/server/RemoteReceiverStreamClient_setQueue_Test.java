package ch.qos.logback.core.net.server;

import java.io.ByteArrayOutputStream;
import java.io.Serializable;
import java.util.concurrent.BlockingQueue;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.ContextBase;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

@ExtendWith(MockitoExtension.class)
class RemoteReceiverStreamClient_setQueue_Test {

    /**
     * The client under test.
     */
    private RemoteReceiverStreamClient client;

    /**
     * Mocked queue used to verify interactions.
     */
    @Mock
    private BlockingQueue<Serializable> mockQueue1;

    /**
     * A second mocked queue to test re‑assignment.
     */
    @Mock
    private BlockingQueue<Serializable> mockQueue2;

    /**
     * A simple context – required because RemoteReceiverStreamClient extends ContextAwareBase.
     */
//     private MockContext context = new MockContext();

    /**
     * An output stream – required by the constructor that does not use a Socket.
     */
    private ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

    /**
     * Custom BlockingQueue implementation used for the “custom implementation” test.
     */
    private static class MyBlockingQueue extends LinkedBlockingQueue<Serializable> {

        private static final long serialVersionUID = 1L;
    }

    /**
     * Queue that overrides methods to detect any unexpected invocation during setQueue.
     */
    private static class OverrideMethodsQueue extends LinkedBlockingQueue<Serializable> {

        private static final long serialVersionUID = 1L;

        private boolean offerCalled = false;

        @Override
        public boolean offer(Serializable e) {
            offerCalled = true;
            return super.offer(e);
        }

        boolean isOfferCalled() {
            return offerCalled;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh client for each test.
        client = new RemoteReceiverStreamClient("testId", outputStream);
        client.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the client is closed after each test to release any resources.
        try {
            client.close();
        } catch (Exception ignored) {
            // Ignored – close is best‑effort for the test.
        }
    }

    /**
     * Helper to obtain the private {@code queue} field via reflection.
     */
    private BlockingQueue<Serializable> getInternalQueue() throws Exception {
        Field f = RemoteReceiverStreamClient.class.getDeclaredField("queue");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        BlockingQueue<Serializable> q = (BlockingQueue<Serializable>) f.get(client);
        return q;
    }

    @Test
    void setQueue_assignsQueueAndSubsequentCallsUseIt() throws Exception {
        // GIVEN: a client with a mocked queue
        client.setQueue(mockQueue1);
        // WHEN: an event is offered
        String event = "sample event";
        client.offer(event);
        // THEN: the mocked queue should have received the event via its offer method
        verify(mockQueue1, times(1)).offer(event);
        verifyNoMoreInteractions(mockQueue1);
    }

    @Test
    void setQueue_canReplaceExistingQueue() throws Exception {
        // GIVEN: a client initially configured with mockQueue1
        client.setQueue(mockQueue1);
        client.offer("first event");
        verify(mockQueue1, times(1)).offer("first event");
        // WHEN: we replace the queue with mockQueue2
        client.setQueue(mockQueue2);
        client.offer("second event");
        // THEN: mockQueue1 should not receive the second event,
        // and mockQueue2 should receive exactly one call.
        verifyNoMoreInteractions(mockQueue1);
        verify(mockQueue2, times(1)).offer("second event");
        verifyNoMoreInteractions(mockQueue2);
    }

    @Test
    void setQueue_normalOperation_storesExactReference() throws Exception {
        // GIVEN
        BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();
        // WHEN
        client.setQueue(queue);
        // THEN
        assertSame(queue, getInternalQueue(), "The internal queue should reference the exact instance passed to setQueue");
    }

    @Test
    void setQueue_nullArgument_clearsInternalReference() throws Exception {
        // GIVEN
        client.setQueue(new LinkedBlockingQueue<>());
        // WHEN
        client.setQueue(null);
        // THEN
        assertNull(getInternalQueue(), "After passing null, the internal queue reference must be cleared (null)");
    }

    @Test
    void setQueue_replaceExistingQueue_overwritesReference() throws Exception {
        // GIVEN
        BlockingQueue<Serializable> initialQueue = new LinkedBlockingQueue<>();
        BlockingQueue<Serializable> newQueue = new ArrayBlockingQueue<>(10);
        client.setQueue(initialQueue);
        assertSame(initialQueue, getInternalQueue(), "Pre‑condition: internal queue must be the initial one");
        // WHEN
        client.setQueue(newQueue);
        // THEN
        assertSame(newQueue, getInternalQueue(), "After replacement, the internal queue must reference the new instance");
    }

    @Test
    void setQueue_sameInstanceReassign_keepsReferenceUnchanged() throws Exception {
        // GIVEN
        BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();
        client.setQueue(queue);
        assertSame(queue, getInternalQueue(), "Pre‑condition: internal queue must be set to the provided instance");
        // WHEN
        client.setQueue(queue);
        // THEN
        assertSame(queue, getInternalQueue(), "Re‑assigning the same instance must not change the stored reference");
    }

    @Test
    void setQueue_customBlockingQueueImplementation_isAccepted() throws Exception {
        // GIVEN
        MyBlockingQueue customQueue = new MyBlockingQueue();
        // WHEN
        client.setQueue(customQueue);
        // THEN
        assertSame(customQueue, getInternalQueue(), "setQueue must accept any BlockingQueue implementation and store the exact reference");
    }

    @Test
    void setQueue_nullThenNonNull_transitionsCorrectly() throws Exception {
        // GIVEN: first assign null
        client.setQueue(null);
        assertNull(getInternalQueue(), "After first null assignment the internal queue must be null");
        // WHEN: assign a non‑null queue
        BlockingQueue<Serializable> secondQueue = new LinkedBlockingQueue<>();
        client.setQueue(secondQueue);
        // THEN
        assertSame(secondQueue, getInternalQueue(), "After assigning a non‑null queue, the internal reference must point to it");
    }

    @Test
    void setQueue_queueWithOverriddenMethods_doesNotInvokeMethods() throws Exception {
        // GIVEN
        OverrideMethodsQueue overrideQueue = new OverrideMethodsQueue();
        // WHEN
        client.setQueue(overrideQueue);
        // THEN
        assertSame(overrideQueue, getInternalQueue(), "The exact overridden queue instance must be stored");
        assertFalse(overrideQueue.isOfferCalled(), "setQueue must not call any method (e.g., offer) on the supplied queue");
    }
}