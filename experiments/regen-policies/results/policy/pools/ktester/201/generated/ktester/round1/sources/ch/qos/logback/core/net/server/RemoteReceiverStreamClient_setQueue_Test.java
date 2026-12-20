package ch.qos.logback.core.net.server;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.Serializable;
import java.util.concurrent.BlockingQueue;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.concurrent.LinkedBlockingQueue;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.mockito.Mock;

@ExtendWith(MockitoExtension.class)
class RemoteReceiverStreamClient_setQueue_Test {

    private static final String TEST_EVENT = "test event";

    private RemoteReceiverStreamClient client;

//     private MockContext context;

    private OutputStream outputStream;

    @Mock
    private BlockingQueue<Serializable> firstQueueMock;

    @Mock
    private BlockingQueue<Serializable> secondQueueMock;

    @BeforeEach
    void setupBeforeEach() {
        // Use the constructor that accepts an OutputStream – the actual stream is not used
        // by the setQueue/offer interaction we are testing, but it must be non‑null.
        outputStream = new ByteArrayOutputStream();
        client = new RemoteReceiverStreamClient("someId", outputStream);
        // Provide a simple Context implementation (the client extends ContextAwareBase).
        context = new ContextBase();
        client.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the client is closed after each test to release any socket resources
        // that might have been allocated in other constructors (not used here).
        client.close();
    }

    @Test
    void setQueue_assignsQueue_usedByOffer() {
        // GIVEN
        client.setQueue(firstQueueMock);
        // WHEN
        client.offer(TEST_EVENT);
        // THEN
        verify(firstQueueMock, times(1)).offer(TEST_EVENT);
        verifyNoMoreInteractions(firstQueueMock);
    }

    @Test
    void setQueue_canReplaceExistingQueue() {
        // GIVEN: first queue is set and used
        client.setQueue(firstQueueMock);
        client.offer(TEST_EVENT);
        verify(firstQueueMock, times(1)).offer(TEST_EVENT);
        // WHEN: replace with a second mock queue
        client.setQueue(secondQueueMock);
        client.offer(TEST_EVENT);
        // THEN: the second queue receives the call, the first queue does not receive any further calls
        verify(secondQueueMock, times(1)).offer(TEST_EVENT);
        verifyNoMoreInteractions(secondQueueMock);
        // firstQueueMock should still have only the first interaction
        verifyNoMoreInteractions(firstQueueMock);
    }

    @Test
    void setQueue_nullQueue_resultsInNullPointerExceptionWhenOffering() {
        // GIVEN
        client.setQueue(null);
        // WHEN / THEN
        Assertions.assertThrows(NullPointerException.class, () -> client.offer(TEST_EVENT));
    }

    @Test
    void setQueue_storesProvidedNonNullQueueReference() throws Exception {
        // GIVEN a concrete BlockingQueue instance
        BlockingQueue<Serializable> realQueue = new LinkedBlockingQueue<>();
        // WHEN setQueue is invoked
        client.setQueue(realQueue);
        // THEN the private field `queue` must reference the same object
        Field queueField = RemoteReceiverStreamClient.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        Object storedQueue = queueField.get(client);
        Assertions.assertSame(realQueue, storedQueue, "The internal queue field should reference the exact instance passed to setQueue");
    }

    @Test
    void setQueue_allowsNullAndResultsInNullPointerExceptionOnOffer() throws Exception {
        // GIVEN a null argument
        client.setQueue(null);
        // THEN the private field must be null
        Field queueField = RemoteReceiverStreamClient.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        Object storedQueue = queueField.get(client);
        Assertions.assertNull(storedQueue, "The internal queue field should be null after setQueue(null)");
        // AND offering an event should throw NPE because the implementation dereferences the queue
        Assertions.assertThrows(NullPointerException.class, () -> client.offer(TEST_EVENT), "Offering an event when the queue is null should throw NullPointerException");
    }
}