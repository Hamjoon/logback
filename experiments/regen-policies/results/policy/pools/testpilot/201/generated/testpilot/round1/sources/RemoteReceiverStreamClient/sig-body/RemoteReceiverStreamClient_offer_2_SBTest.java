package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.RemoteReceiverStreamClient;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.io.Serializable;
import java.lang.reflect.Field;
import java.util.Queue;

/**
 * Tests for {@link RemoteReceiverStreamClient#offer(Serializable)}.
 */
public class RemoteReceiverStreamClient_offer_2_SBTest {

    @Test
    public void testOffer() throws Exception {
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient();

        // -----------------------------------------------------------------
        // 1. When the internal queue is null the method must throw
        //    IllegalStateException with the expected message.
        // -----------------------------------------------------------------
        try {
            client.offer((Serializable) "event-when-queue-null");
            fail("Expected IllegalStateException because queue is null");
        } catch (IllegalStateException ise) {
            assertThat(ise.getMessage(), is("client has no event queue"));
        }

        // -----------------------------------------------------------------
        // 2. When a queue is present the method should delegate to it and
        //    return the value supplied by the queue.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Queue<Serializable> mockQueue = (Queue<Serializable>) Mockito.mock(Queue.class);
        // make the mock return true for any offered event
        Mockito.when(mockQueue.offer(Mockito.any(Serializable.class))).thenReturn(true);

        // inject the mock queue into the client via reflection
        Field queueField = RemoteReceiverStreamClient.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        queueField.set(client, mockQueue);

        // invoke offer and verify the result and interaction
        Serializable testEvent = "test-event";
        boolean result = client.offer(testEvent);
        assertTrue("The offer method should return the value from the queue", result);
        Mockito.verify(mockQueue, Mockito.times(1)).offer(testEvent);
    }
}
