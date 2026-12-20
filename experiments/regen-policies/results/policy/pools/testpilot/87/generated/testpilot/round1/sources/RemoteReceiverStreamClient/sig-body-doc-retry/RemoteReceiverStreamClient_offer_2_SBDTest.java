package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.RemoteReceiverStreamClient;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.util.concurrent.BlockingQueue;

import static org.junit.Assert.*;

public class RemoteReceiverStreamClient_offer_2_SBDTest {

    @Test
    public void testOffer() throws Exception {
        // -----------------------------------------------------------------
        // 1️⃣  Create a client instance – its internal queue is initially null.
        // -----------------------------------------------------------------
        // RemoteReceiverStreamClient does not have a no‑arg constructor.
        // It requires an identifier and an OutputStream (or a Socket).  We
        // provide a mock OutputStream because the test never writes to it.
        OutputStream mockOut = Mockito.mock(OutputStream.class);
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("test-client", mockOut);

        // ---------------------------------------------------------------
        // 2️⃣  Verify that calling offer when the queue is null throws the
        //     expected IllegalStateException.
        // ---------------------------------------------------------------
        try {
            client.offer("first-event");
            fail("Expected IllegalStateException because the queue is null");
        } catch (IllegalStateException e) {
            assertEquals("client has no event queue", e.getMessage());
        }

        // ---------------------------------------------------------------
        // 3️⃣  Prepare a mock queue that will return true for any offered event.
        // ---------------------------------------------------------------
        @SuppressWarnings("unchecked")
        BlockingQueue<Serializable> mockQueue = Mockito.mock(BlockingQueue.class);
        Mockito.when(mockQueue.offer(Mockito.any(Serializable.class))).thenReturn(true);

        // ---------------------------------------------------------------
        // 4️⃣  Inject the mock queue into the client via reflection.
        // ---------------------------------------------------------------
        Field queueField = RemoteReceiverStreamClient.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        queueField.set(client, mockQueue);

        // ---------------------------------------------------------------
        // 5️⃣  Call offer again – it should delegate to the mock queue and
        //     return true.
        // ---------------------------------------------------------------
        boolean result = client.offer("second-event");
        assertTrue("The offer method should return the value from the underlying queue", result);
        Mockito.verify(mockQueue).offer("second-event");
    }
}
