package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.Serializable;
import java.lang.reflect.Field;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import static org.junit.Assert.*;

public class RemoteReceiverStreamClient_setQueue_1_STest {

    @Test
    public void testSetQueue() throws Exception {
        // Arrange: create a client with mocked dependencies
        Socket mockSocket = Mockito.mock(Socket.class);
        ContextAwareBase context = new ContextAwareBase();
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient(mockSocket, context);

        // Create a queue to be set
        BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();

        // Act: set the queue
        client.setQueue(queue);

        // Assert: the private field that holds the queue now references the same instance
        Field queueField = RemoteReceiverStreamClient.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        Object actualQueue = queueField.get(client);
        assertSame("The queue set via setQueue should be stored internally", queue, actualQueue);
    }
}
