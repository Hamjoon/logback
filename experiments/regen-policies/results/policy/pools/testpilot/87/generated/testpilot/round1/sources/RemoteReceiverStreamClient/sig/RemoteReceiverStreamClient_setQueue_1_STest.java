package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.RemoteReceiverStreamClient;
import org.junit.Test;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import static org.junit.Assert.*;

public class RemoteReceiverStreamClient_setQueue_1_STest {

    @Test
    public void testSetQueue() throws Exception {
        // Arrange: create a client instance and a queue
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient();
        BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();

        // Act: set the queue on the client
        client.setQueue(queue);

        // Assert: the private field 'queue' inside the client now references the same instance
        Field queueField = RemoteReceiverStreamClient.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        Object actualQueue = queueField.get(client);
        assertSame("The queue set via setQueue should be stored internally", queue, actualQueue);
    }
}
