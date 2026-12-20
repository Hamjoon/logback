package ch.qos.logback.core.net.server;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.Serializable;
import java.lang.reflect.Field;
import java.net.Socket;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

import static org.junit.Assert.*;

public class RemoteReceiverStreamClient_offer_2_SDTest {

    @Test
    public void testOffer() throws Exception {
        // Mock the required constructor arguments
        Socket mockSocket = Mockito.mock(Socket.class);
        Context mockContext = Mockito.mock(Context.class);

        // The real constructor expects a name (String) as the first argument
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("test-client", mockSocket);

        // Replace the internal queue with a tiny (capacity‑1) queue so we can test overflow
        Field queueField = RemoteReceiverStreamClient.class.getDeclaredField("eventQueue");
        queueField.setAccessible(true);
        BlockingQueue<Serializable> tinyQueue = new ArrayBlockingQueue<>(1);
        queueField.set(client, tinyQueue);

        // Ensure the client is not stopped
        Field stoppedField = RemoteReceiverStreamClient.class.getDeclaredField("stopped");
        stoppedField.setAccessible(true);
        stoppedField.setBoolean(client, false);

        // 1️⃣ First offer should succeed (queue is empty)
        assertTrue("First offer should be accepted", client.offer("first-event"));

        // 2️⃣ Second offer should be rejected because the queue is full
        assertFalse("Second offer should be rejected (queue full)", client.offer("second-event"));

        // 3️⃣ When the client is marked as stopped, any offer must be rejected
        stoppedField.setBoolean(client, true);
        assertFalse("Offer after stop should be rejected", client.offer("third-event"));
    }
}
