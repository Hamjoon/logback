package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.RemoteReceiverStreamClient;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Tests for {@link RemoteReceiverStreamClient#setQueue(java.util.concurrent.BlockingQueue)}.
 */
public class RemoteReceiverStreamClient_setQueue_1_SBTest {

    @Test
    public void testSetQueue() throws Exception {
        // Arrange: create a client using the available constructor
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("test-client", new Socket());

        BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();

        // Act: set the queue
        client.setQueue(queue);

        // Assert: the private field "queue" now references the same instance
        Field queueField = RemoteReceiverStreamClient.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        Object actual = queueField.get(client);
        assertSame("The queue field should reference the queue passed to setQueue()", queue, actual);

        // Act again: set the queue to null
        client.setQueue(null);

        // Assert: the field is now null
        actual = queueField.get(client);
        assertNull("The queue field should be null after setting null", actual);
    }
}
