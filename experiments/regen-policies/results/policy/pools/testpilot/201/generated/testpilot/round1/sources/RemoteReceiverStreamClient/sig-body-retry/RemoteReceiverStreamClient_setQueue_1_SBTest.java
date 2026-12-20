package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.RemoteReceiverStreamClient;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import static org.junit.Assert.*;

public class RemoteReceiverStreamClient_setQueue_1_SBTest {

    @Test
    public void testSetQueue() throws Exception {
        // Arrange: create a client instance using a constructor that is actually available
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient(
                "test-client", new ByteArrayOutputStream());

        BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();

        // Act: set the queue
        client.setQueue(queue);

        // Assert: the private field 'queue' now references the same instance
        Field queueField = RemoteReceiverStreamClient.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        Object actualQueue = queueField.get(client);
        assertSame("The queue field should be set to the provided instance", queue, actualQueue);

        // Also verify that setting a null queue works (no exception and field becomes null)
        client.setQueue(null);
        Object nullQueue = queueField.get(client);
        assertNull("The queue field should be null after setting null", nullQueue);
    }
}
