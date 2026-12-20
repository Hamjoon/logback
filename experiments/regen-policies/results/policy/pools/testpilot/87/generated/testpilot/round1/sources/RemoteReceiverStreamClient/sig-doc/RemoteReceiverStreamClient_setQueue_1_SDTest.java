package ch.qos.logback.core.net.server;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.Serializable;
import java.lang.reflect.Field;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;

/**
 * Tests for {@link RemoteReceiverStreamClient#setQueue(java.util.concurrent.BlockingQueue)}.
 */
public class RemoteReceiverStreamClient_setQueue_1_SDTest {

    @Test
    public void testSetQueue() throws Exception {
        // Arrange: create a client with mocked dependencies
        Socket mockSocket = Mockito.mock(Socket.class);
        ContextAwareBase mockContext = Mockito.mock(ContextAwareBase.class);
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient(mockSocket, mockContext);

        // Act: set a mock queue
        @SuppressWarnings("unchecked")
        BlockingQueue<Serializable> firstQueue = (BlockingQueue<Serializable>) Mockito.mock(BlockingQueue.class);
        client.setQueue(firstQueue);

        // Assert: the internal field "queue" now references the firstQueue instance
        Field queueField = RemoteReceiverStreamClient.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        Object fieldValue = queueField.get(client);
        assertSame("Queue should be set to the first mock instance", firstQueue, fieldValue);

        // Act: replace the queue with a second mock
        @SuppressWarnings("unchecked")
        BlockingQueue<Serializable> secondQueue = (BlockingQueue<Serializable>) Mockito.mock(BlockingQueue.class);
        client.setQueue(secondQueue);

        // Assert: the internal field now references the secondQueue instance
        Object fieldValueAfterReplace = queueField.get(client);
        assertSame("Queue should be replaced with the second mock instance", secondQueue, fieldValueAfterReplace);
    }
}
