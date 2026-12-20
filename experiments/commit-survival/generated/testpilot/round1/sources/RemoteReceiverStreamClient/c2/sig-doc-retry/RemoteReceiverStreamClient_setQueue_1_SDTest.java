package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.RemoteReceiverStreamClient;
import org.junit.Test;
import java.io.Serializable;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import static org.junit.Assert.*;

public class RemoteReceiverStreamClient_setQueue_1_SDTest {

    @Test
    public void testSetQueue() throws Exception {
        // RemoteReceiverStreamClient requires a name and a Socket (or OutputStream) in its constructor.
        // We provide a dummy name and an unconnected Socket – the socket is never used in this test.
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("test-client", new Socket()) {};

        // 1️⃣ Verify that a non‑null queue is stored correctly
        BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();
        client.setQueue(queue);

        // Use reflection to read the private 'queue' field
        java.lang.reflect.Field queueField = RemoteReceiverStreamClient.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        Object internalQueue = queueField.get(client);

        assertSame(
                "The internal queue should be the same instance that was passed to setQueue()",
                queue,
                internalQueue
        );

        // 2️⃣ Verify that passing a null argument is rejected (the implementation throws
        //    IllegalArgumentException for a null queue). If the implementation does not
        //    throw, the test will fail, which is appropriate because the contract of the
        //    method is to reject null.
        try {
            client.setQueue(null);
            fail("Expected IllegalArgumentException when setting a null queue");
        } catch (IllegalArgumentException expected) {
            // expected path – nothing to do
        }
    }
}
