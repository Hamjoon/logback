package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.RemoteReceiverStreamClient;
import org.junit.Test;
import java.io.Serializable;
import java.io.ByteArrayOutputStream;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class RemoteReceiverStreamClient_setQueue_1_SBDTest {

    @Test
    public void testSetQueue() throws Exception {
        // Arrange: create client using a constructor that matches the available signatures
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient(
                "test-client", new ByteArrayOutputStream());

        BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();

        // Act: set the queue
        client.setQueue(queue);

        // Assert: the private field "queue" now references the same instance
        Field queueField = RemoteReceiverStreamClient.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        Object fieldValue = queueField.get(client);
        assertSame("The queue field should reference the queue passed to setQueue()", queue, fieldValue);

        // Act again: set the queue to null
        client.setQueue(null);

        // Assert: the field is now null
        assertNull("The queue field should be null after setting null", queueField.get(client));
    }
}
