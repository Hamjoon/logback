package ch.qos.logback.core.net.server;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.Serializable;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Tests for {@link RemoteReceiverStreamClient#offer(Serializable)}.
 */
public class RemoteReceiverStreamClient_offer_2_SDTest {

    @Test
    public void testOffer() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a client with a real (but tiny) queue and a mock socket
        // -----------------------------------------------------------------
        Socket mockSocket = org.mockito.Mockito.mock(Socket.class);
        // capacity 1 so we can also test the “full” behaviour if we wanted
        BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>(1);
        // RemoteReceiverStreamClient expects a name (String) as the first argument
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("test-client", mockSocket, queue);

        // -----------------------------------------------------------------
        // Act – offer an event while the client is open
        // -----------------------------------------------------------------
        boolean firstOfferResult = client.offer("first-event");

        // -----------------------------------------------------------------
        // Assert – the offer should succeed and the element must be in the queue
        // -----------------------------------------------------------------
        assertTrue("offer should return true when the client is open", firstOfferResult);
        assertEquals("queue should contain exactly one element after successful offer",
                1, queue.size());
        assertEquals("the element stored in the queue must be the offered object",
                "first-event", queue.peek());

        // -----------------------------------------------------------------
        // Act – close the client and try to offer another event
        // -----------------------------------------------------------------
        client.close();                     // marks the client as closed
        boolean secondOfferResult = client.offer("second-event");

        // -----------------------------------------------------------------
        // Assert – after close the offer must be rejected (return false) and
        // the queue must stay unchanged.
        // -----------------------------------------------------------------
        assertFalse("offer should return false after the client has been closed", secondOfferResult);
        assertEquals("queue size must remain unchanged after a failed offer", 
                1, queue.size());
        assertEquals("the original element must still be present in the queue",
                "first-event", queue.peek());
    }
}
