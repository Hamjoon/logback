package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.Serializable;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

/**
 * Tests the {@code RemoteReceiverStreamClient#offer(Serializable)} method.
 *
 * The test creates a real {@code RemoteReceiverStreamClient} instance,
 * injects a tiny {@link BlockingQueue} via reflection and verifies that
 * {@code offer} returns {@code true} when the queue has capacity and
 * {@code false} when the queue is already full.
 */
public class RemoteReceiverStreamClient_offer_2_STest {

    @Test
    public void testOffer() throws Exception {
        // Create the client using a constructor that accepts a name and an OutputStream.
        // A ByteArrayOutputStream is sufficient because we never actually write to it in this test.
        RemoteReceiverStreamClient client =
                new RemoteReceiverStreamClient("test-client", new ByteArrayOutputStream());

        // Prepare a queue with capacity 1 and inject it into the client via reflection.
        BlockingQueue<Serializable> tinyQueue = new ArrayBlockingQueue<>(1);
        Field queueField = RemoteReceiverStreamClient.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        queueField.set(client, tinyQueue);

        // First offer should succeed because the queue is empty.
        Serializable firstEvent = "first-event";
        boolean firstResult = client.offer(firstEvent);
        assertTrue("First offer should succeed when the queue has space", firstResult);
        assertEquals("Queue should contain exactly one element after first offer",
                1, tinyQueue.size());

        // Second offer should fail because the queue capacity is exhausted.
        Serializable secondEvent = "second-event";
        boolean secondResult = client.offer(secondEvent);
        assertFalse("Second offer should fail when the queue is full", secondResult);
        assertEquals("Queue size must remain unchanged after a failed offer",
                1, tinyQueue.size());

        // Clean up – close the client to release any resources.
        client.close();
    }
}
