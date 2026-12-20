package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.Serializable;
import java.lang.reflect.Field;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;

/**
 * Tests for {@link RemoteReceiverStreamClient#offer(Serializable)}.
 */
public class RemoteReceiverStreamClient_offer_2_SDTest {

    @Test
    public void testOffer() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock a socket – the client does not use it for the offer() logic
        Socket mockSocket = Mockito.mock(Socket.class);

        // mock the internal queues that RemoteReceiverStreamClient delegates to
        @SuppressWarnings("unchecked")
        BlockingQueue<Serializable> mockQueueTrue = (BlockingQueue<Serializable>) Mockito.mock(BlockingQueue.class);
        @SuppressWarnings("unchecked")
        BlockingQueue<Serializable> mockQueueFalse = (BlockingQueue<Serializable>) Mockito.mock(BlockingQueue.class);

        // first scenario – queue.offer returns true
        Mockito.when(mockQueueTrue.offer(Mockito.any(Serializable.class))).thenReturn(true);
        // second scenario – queue.offer returns false
        Mockito.when(mockQueueFalse.offer(Mockito.any(Serializable.class))).thenReturn(false);

        // create two client instances using the public constructor (String, Socket)
        RemoteReceiverStreamClient clientTrue = new RemoteReceiverStreamClient("clientTrue", mockSocket);
        RemoteReceiverStreamClient clientFalse = new RemoteReceiverStreamClient("clientFalse", mockSocket);

        // inject the mocked queues via reflection
        Field queueField = RemoteReceiverStreamClient.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        queueField.set(clientTrue, mockQueueTrue);
        queueField.set(clientFalse, mockQueueFalse);

        // a simple serializable payload
        String payload = "test-event";

        // ----- act -----------------------------------------------------------
        boolean resultTrue = clientTrue.offer(payload);
        boolean resultFalse = clientFalse.offer(payload);

        // ----- assert ---------------------------------------------------------
        assertTrue("offer should return true when the underlying queue accepts the element", resultTrue);
        assertFalse("offer should return false when the underlying queue rejects the element", resultFalse);

        // verify that each mocked queue was called exactly once with the payload
        Mockito.verify(mockQueueTrue, Mockito.times(1)).offer(payload);
        Mockito.verify(mockQueueFalse, Mockito.times(1)).offer(payload);
    }
}
