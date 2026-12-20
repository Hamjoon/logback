package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.RemoteReceiverStreamClient;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.Serializable;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.util.concurrent.BlockingQueue;
import org.mockito.Mockito;

/**
 * Tests for {@link RemoteReceiverStreamClient#setQueue(java.util.concurrent.BlockingQueue)}.
 */
public class RemoteReceiverStreamClient_setQueue_1_STest {

    @Test
    public void testSetQueue() throws Exception {
        // Arrange: create a client instance using the constructor that accepts an OutputStream
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient(
                "test-client", new ByteArrayOutputStream());

        @SuppressWarnings("unchecked")
        BlockingQueue<Serializable> mockQueue = (BlockingQueue<Serializable>) Mockito.mock(BlockingQueue.class);

        // Act: set the queue
        client.setQueue(mockQueue);

        // Assert: the private field 'queue' now references the mock we passed
        Field queueField = RemoteReceiverStreamClient.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        Object fieldValue = queueField.get(client);
        assertSame("The queue field should be set to the mock instance", mockQueue, fieldValue);
    }
}
