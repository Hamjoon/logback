package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.Serializable;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;
import java.lang.reflect.Field;

/**
 * Tests for {@link RemoteReceiverStreamClient#setQueue(java.util.concurrent.BlockingQueue)}.
 */
public class RemoteReceiverStreamClient_setQueue_1_SBDTest {

    @Test
    public void testSetQueue() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Mock a Socket – the real client only stores it, it is not used in this test.
        Socket mockSocket = Mockito.mock(Socket.class);
        // A real ContextAwareBase is cheap and sufficient.
        ContextAwareBase context = new ContextAwareBase();

        // Create the client instance with the mocked dependencies.
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient(mockSocket, context);

        // Mock a BlockingQueue<Serializable> that will be injected.
        @SuppressWarnings("unchecked")
        BlockingQueue<Serializable> mockQueue = (BlockingQueue<Serializable>) Mockito.mock(BlockingQueue.class);

        // ----- act -----------------------------------------------------------
        client.setQueue(mockQueue);

        // ----- assert ---------------------------------------------------------
        // Use reflection to read the private 'queue' field and verify it was set.
        Field queueField = RemoteReceiverStreamClient.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        Object actualQueue = queueField.get(client);

        assertSame("RemoteReceiverStreamClient#setQueue should store the provided queue",
                mockQueue, actualQueue);
    }
}
