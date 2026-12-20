package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.io.Serializable;
import java.lang.reflect.Field;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.mock;

public class RemoteReceiverStreamClient_setQueue_1_SBTest {

    @Test
    public void testSetQueue() throws Exception {
        // Arrange: create a client with a mocked socket and a simple ContextAwareBase
        Socket mockSocket = mock(Socket.class);
        ContextAwareBase context = new ContextAwareBase();
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient(mockSocket, context);

        // Act & Assert 1: set a non‑null queue and verify the internal field is updated
        BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();
        client.setQueue(queue);

        Field queueField = RemoteReceiverStreamClient.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        Object internalQueue = queueField.get(client);
        assertSame("The queue field should reference the queue passed to setQueue()", queue, internalQueue);

        // Act & Assert 2: set a null queue and verify the internal field becomes null
        client.setQueue(null);
        Object internalQueueAfterNull = queueField.get(client);
        assertNull("The queue field should be null after setQueue(null)", internalQueueAfterNull);
    }
}
