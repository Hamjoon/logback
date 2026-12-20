package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.Serializable;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;

import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.verify;

/**
 * Tests for {@link RemoteReceiverStreamClient#setQueue(java.util.concurrent.BlockingQueue)}.
 */
public class RemoteReceiverStreamClient_setQueue_1_SDTest {

    @Test
    public void testSetQueue() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock a socket – the client does not use it in this test
        Socket mockSocket = Mockito.mock(Socket.class);
        // a minimal ContextAwareBase implementation
        ContextAwareBase context = new ContextAwareBase() {};

        // create the client instance
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient(mockSocket, context);

        // mock a BlockingQueue<Serializable>
        @SuppressWarnings("unchecked")
        BlockingQueue<Serializable> mockQueue = (BlockingQueue<Serializable>) Mockito.mock(BlockingQueue.class);

        // ----- act -----------------------------------------------------------
        // set the queue
        client.setQueue(mockQueue);

        // ----- assert --------------------------------------------------------
        // 1) the internal field must reference the same queue instance
        Field queueField = RemoteReceiverStreamClient.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        Object actualQueue = queueField.get(client);
        assertSame("The queue field should be the same instance passed to setQueue()", mockQueue, actualQueue);

        // 2) a call that enqueues an object must delegate to the supplied queue
        //    RemoteReceiverStreamClient has a protected method addToQueue(Serializable)
        Method addToQueue = RemoteReceiverStreamClient.class.getDeclaredMethod("addToQueue", Serializable.class);
        addToQueue.setAccessible(true);
        String payload = "test-payload";
        addToQueue.invoke(client, payload);

        // verify that the mock queue received the payload via offer()
        verify(mockQueue).offer(payload);
    }
}
