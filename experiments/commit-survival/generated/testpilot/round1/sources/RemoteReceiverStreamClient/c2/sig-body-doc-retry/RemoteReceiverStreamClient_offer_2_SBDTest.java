package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.RemoteReceiverStreamClient;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.io.Serializable;
import java.lang.reflect.Field;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;

/**
 * Tests for {@link RemoteReceiverStreamClient#offer(Serializable)}.
 */
public class RemoteReceiverStreamClient_offer_2_SBDTest {

    @Test
    public void testOffer() throws Exception {
        // -----------------------------------------------------------------
        // 1. Verify that an IllegalStateException is thrown when the queue is null
        // -----------------------------------------------------------------
        // RemoteReceiverStreamClient does not have a no‑arg constructor.
        // Use the (String, Socket) constructor with dummy values.
        Socket dummySocket = Mockito.mock(Socket.class);
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("dummy-name", dummySocket);

        // Ensure the private field 'queue' is null (it is by default, but we set it explicitly)
        Field queueField = RemoteReceiverStreamClient.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        queueField.set(client, null);

        try {
            client.offer("dummy-event");
            fail("Expected IllegalStateException when queue is null");
        } catch (IllegalStateException ise) {
            assertThat(ise.getMessage(), containsString("client has no event queue"));
        }

        // -----------------------------------------------------------------
        // 2. Verify normal operation when a queue is present
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        BlockingQueue<Serializable> mockQueue = (BlockingQueue<Serializable>) Mockito.mock(BlockingQueue.class);
        // Stub the mock to return true for any offered event
        Mockito.when(mockQueue.offer(Mockito.any(Serializable.class))).thenReturn(true);

        // Inject the mock queue into the client
        queueField.set(client, mockQueue);

        String testEvent = "test-event";
        boolean result = client.offer(testEvent);

        // The method should return the value supplied by the mock (true)
        assertTrue("offer should return true as stubbed by the mock queue", result);

        // Verify that the mock queue's offer method was called exactly once with the same event
        Mockito.verify(mockQueue, Mockito.times(1)).offer(testEvent);
    }
}
