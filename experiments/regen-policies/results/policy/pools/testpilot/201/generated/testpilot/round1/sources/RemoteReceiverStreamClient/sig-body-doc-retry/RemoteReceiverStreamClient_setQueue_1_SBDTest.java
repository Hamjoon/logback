package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.RemoteReceiverStreamClient;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import static org.junit.Assert.*;

public class RemoteReceiverStreamClient_setQueue_1_SBDTest {

    @Test
    public void testSetQueue() throws Exception {
        // RemoteReceiverStreamClient does not have a no‑arg constructor.
        // Use the (String, OutputStream) constructor – the actual values are irrelevant
        // for the purpose of this test because we only exercise setQueue().
        RemoteReceiverStreamClient client =
                new RemoteReceiverStreamClient("test-client", new ByteArrayOutputStream());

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
