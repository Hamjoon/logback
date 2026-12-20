package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.RemoteReceiverStreamClient;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.Serializable;
import java.lang.reflect.Field;
import java.util.concurrent.BlockingQueue;

import static org.junit.Assert.*;

public class RemoteReceiverStreamClient_offer_2_SBDTest {

    @Test
    public void testOffer() throws Exception {
        // Create a client instance – its internal queue is initially null.
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient();

        // 1️⃣ Verify that calling offer when the queue is null throws the expected exception.
        try {
            client.offer("first-event");
            fail("Expected IllegalStateException because the queue is null");
        } catch (IllegalStateException e) {
            assertEquals("client has no event queue", e.getMessage());
        }

        // 2️⃣ Prepare a mock queue that will return true for any offered event.
        @SuppressWarnings("unchecked")
        BlockingQueue<Serializable> mockQueue = Mockito.mock(BlockingQueue.class);
        Mockito.when(mockQueue.offer(Mockito.any(Serializable.class))).thenReturn(true);

        // Inject the mock queue into the client via reflection.
        Field queueField = RemoteReceiverStreamClient.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        queueField.set(client, mockQueue);

        // 3️⃣ Call offer again – it should delegate to the mock queue and return true.
        boolean result = client.offer("second-event");
        assertTrue("The offer method should return the value from the underlying queue", result);
        Mockito.verify(mockQueue).offer("second-event");
    }
}
