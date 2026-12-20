package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.Serializable;
import java.lang.reflect.Field;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link RemoteReceiverStreamClient#setQueue(java.util.concurrent.BlockingQueue)}.
 */
public class RemoteReceiverStreamClient_setQueue_1_STest {

    @Test
    public void testSetQueue() throws Exception {
        // Arrange: create a client with a mocked socket and a real ContextAwareBase.
        // The constructor expects a name (String) as the first argument.
        Socket mockSocket = Mockito.mock(Socket.class);
        ContextAwareBase context = new ContextAwareBase();
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("test-client", mockSocket);

        // Create a mock BlockingQueue<Serializable>
        @SuppressWarnings("unchecked")
        BlockingQueue<Serializable> mockQueue = (BlockingQueue<Serializable>) Mockito.mock(BlockingQueue.class);

        // Act: set the queue on the client
        client.setQueue(mockQueue);

        // Assert: the private field 'queue' now references the mockQueue instance
        Field queueField = RemoteReceiverStreamClient.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        Object actualQueue = queueField.get(client);
        assertSame("The queue field should be set to the provided instance", mockQueue, actualQueue);
    }
}
