package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.RemoteReceiverStreamClient;
import org.junit.Test;

import java.io.Serializable;
import java.lang.reflect.Field;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import static org.junit.Assert.*;

public class RemoteReceiverStreamClient_setQueue_1_SBDTest {

    @Test
    public void testSetQueue() throws Exception {
        // create the client instance (uses the default constructor)
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient();

        // first, set a non‑null queue and verify the private field is updated
        BlockingQueue<Serializable> queue1 = new LinkedBlockingQueue<>();
        client.setQueue(queue1);

        Field queueField = RemoteReceiverStreamClient.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        Object storedQueue = queueField.get(client);
        assertSame("The queue field should reference the queue passed to setQueue()", queue1, storedQueue);

        // second, set the queue to null and verify the field becomes null
        client.setQueue(null);
        assertNull("The queue field should be null after setting a null queue", queueField.get(client));
    }
}
