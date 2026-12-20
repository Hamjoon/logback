package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.Serializable;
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

        // mock the internal queue that RemoteReceiverStreamClient delegates to
        @SuppressWarnings("unchecked")
        BlockingQueue<Serializable> mockQueue = (BlockingQueue<Serializable>) Mockito.mock(BlockingQueue.class);

        // first scenario – queue.offer returns true
        Mockito.when(mockQueue.offer(Mockito.any(Serializable.class))).thenReturn(true);
        RemoteReceiverStreamClient clientTrue = new RemoteReceiverStreamClient(mockSocket, mockQueue);

        // second scenario – queue.offer returns false
        Mockito.when(mockQueue.offer(Mockito.any(Serializable.class))).thenReturn(false);
        RemoteReceiverStreamClient clientFalse = new RemoteReceiverStreamClient(mockSocket, mockQueue);

        // a simple serializable payload
        String payload = "test-event";

        // ----- act -----------------------------------------------------------
        boolean resultTrue = clientTrue.offer(payload);
        boolean resultFalse = clientFalse.offer(payload);

        // ----- assert ---------------------------------------------------------
        assertTrue("offer should return true when the underlying queue accepts the element", resultTrue);
        assertFalse("offer should return false when the underlying queue rejects the element", resultFalse);

        // verify that the queue was indeed called twice (once per client)
        Mockito.verify(mockQueue, Mockito.times(2)).offer(payload);
    }
}
