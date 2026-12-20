package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.RemoteReceiverStreamClient;
import org.junit.Test;

import java.io.Serializable;
import java.lang.reflect.Field;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import static org.junit.Assert.*;

public class RemoteReceiverStreamClient_setQueue_1_STest {

    @Test
    public void testSetQueue() throws Exception {
        // Arrange: create a client instance using a constructor that matches the class definition
        // The RemoteReceiverStreamClient class provides a constructor that takes a String and a Socket.
        // We supply a dummy name and an unconnected Socket (which can be instantiated with the no‑arg constructor).
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("test-client", new Socket());

        // Create a queue that will be injected into the client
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
