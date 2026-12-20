package ch.qos.logback.core.net.server;

import org.junit.Test;
import org.mockito.Mockito;

import java.io.Serializable;
import java.lang.reflect.Field;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import static org.junit.Assert.*;

public class RemoteReceiverStreamClient_setQueue_1_SBDTest {

    @Test
    public void testSetQueue() throws Exception {
        // Arrange: create a client using a constructor that actually exists
        Socket mockSocket = Mockito.mock(Socket.class);
        // The first argument is a name/identifier required by the constructor
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("testClient", mockSocket);

        // Use reflection to access the private 'queue' field
        Field queueField = RemoteReceiverStreamClient.class.getDeclaredField("queue");
        queueField.setAccessible(true);

        // Verify that the constructor does not set a queue (expected to be null)
        assertNull("Queue should be null after construction", queueField.get(client));

        // Act: set an initial queue
        BlockingQueue<Serializable> initialQueue = new LinkedBlockingQueue<>();
        client.setQueue(initialQueue);

        // Assert: the private field now references the initial queue
        assertSame("setQueue should set the internal queue reference", initialQueue, queueField.get(client));

        // Act: replace the queue with a new one
        BlockingQueue<Serializable> newQueue = new LinkedBlockingQueue<>();
        client.setQueue(newQueue);

        // Assert: the private field now references the new queue
        assertSame("setQueue should replace the internal queue reference", newQueue, queueField.get(client));

        // Act: set the queue to null
        client.setQueue(null);

        // Assert: the internal queue reference is now null
        assertNull("setQueue should allow null assignment", queueField.get(client));
    }
}
