package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.RemoteReceiverStreamClient;
import org.junit.Test;
import static org.junit.Assert.*;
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
        // 1. Verify that an IllegalStateException is thrown when the queue is null.
        // -----------------------------------------------------------------
        // Use a constructor that matches the available API.
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient(
                "dummy-name", Mockito.mock(Socket.class));

        // Ensure the internal queue field is null (it is by default, but we set it explicitly).
        Field queueField = RemoteReceiverStreamClient.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        queueField.set(client, null);

        try {
            client.offer("test-event");
            fail("Expected IllegalStateException when queue is null");
        } catch (IllegalStateException e) {
            // expected
        }

        // -----------------------------------------------------------------
        // 2. Verify normal operation when a queue is present.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        BlockingQueue<Serializable> mockQueue = (BlockingQueue<Serializable>) Mockito.mock(BlockingQueue.class);
        Mockito.when(mockQueue.offer(Mockito.any(Serializable.class))).thenReturn(true);

        // Inject the mock queue into the client instance.
        queueField.set(client, mockQueue);

        // Call offer and assert the returned value matches the mock's behaviour.
        boolean result = client.offer("another-event");
        assertTrue("offer should return true as per the mocked queue", result);

        // Verify that the queue's offer method was invoked with the exact argument.
        Mockito.verify(mockQueue).offer("another-event");
    }
}
