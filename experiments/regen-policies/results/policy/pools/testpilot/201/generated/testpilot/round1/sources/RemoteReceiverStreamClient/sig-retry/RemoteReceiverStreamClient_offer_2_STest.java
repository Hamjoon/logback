package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.Serializable;
import java.lang.reflect.Field;
import java.net.Socket;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

import static org.junit.Assert.*;

public class RemoteReceiverStreamClient_offer_2_STest {

    @Test
    public void testOffer() throws Exception {
        // Arrange: create a mock socket (no real I/O needed) and a tiny queue with capacity 1
        Socket mockSocket = Mockito.mock(Socket.class);
        BlockingQueue<Serializable> tinyQueue = new ArrayBlockingQueue<>(1);

        // RemoteReceiverStreamClient has a constructor (String, Socket)
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("test-client", mockSocket);

        // The queue used by RemoteReceiverStreamClient is private; inject our tinyQueue via reflection
        Field queueField = RemoteReceiverStreamClient.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        queueField.set(client, tinyQueue);

        // Act & Assert: first offer should succeed (queue not full)
        Serializable firstEvent = "first-event";
        assertTrue("First offer should return true when queue has space", client.offer(firstEvent));
        assertEquals("Queue should contain exactly one element after first offer", 1, tinyQueue.size());

        // Act & Assert: second offer should fail because the queue is at capacity
        Serializable secondEvent = "second-event";
        assertFalse("Second offer should return false when queue is full", client.offer(secondEvent));
        assertEquals("Queue size should remain unchanged after failed offer", 1, tinyQueue.size());

        // Clean‑up: close the client if it provides a close method (optional)
        try {
            client.getClass().getMethod("close").invoke(client);
        } catch (NoSuchMethodException ignored) {
            // No close method – nothing to do
        }

        CloseUtil.closeQuietly(mockSocket);
    }
}
