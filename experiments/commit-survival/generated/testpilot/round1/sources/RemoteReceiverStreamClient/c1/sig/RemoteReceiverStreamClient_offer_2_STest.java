package ch.qos.logback.core.net.server;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.Serializable;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;

/**
 * Tests for {@link RemoteReceiverStreamClient#offer(Serializable)}.
 */
public class RemoteReceiverStreamClient_offer_2_STest {

    @Test
    public void testOffer() {
        // Arrange: mock the socket and the internal queue
        Socket mockSocket = Mockito.mock(Socket.class);
        @SuppressWarnings("unchecked")
        BlockingQueue<Serializable> mockQueue = (BlockingQueue<Serializable>) Mockito.mock(BlockingQueue.class);

        // Create the client with the mocked dependencies
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient(mockSocket, mockQueue);
        // Provide a minimal context to satisfy ContextAwareBase
        client.setContext(new ContextBase());

        // The event to be offered
        String event = "test-event";

        // Stub the queue to return true when the event is offered
        Mockito.when(mockQueue.offer(event)).thenReturn(true);

        // Act: invoke the method under test
        boolean result = client.offer(event);

        // Assert: the method should return true and delegate to the queue
        assertTrue("offer should return true when the underlying queue accepts the event", result);
        Mockito.verify(mockQueue).offer(event);
    }
}
