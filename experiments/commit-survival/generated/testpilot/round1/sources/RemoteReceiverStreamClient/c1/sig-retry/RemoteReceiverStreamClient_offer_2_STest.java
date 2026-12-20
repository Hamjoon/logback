package ch.qos.logback.core.net.server;

import ch.qos.logback.core.ContextBase;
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
public class RemoteReceiverStreamClient_offer_2_STest {

    @Test
    public void testOffer() throws Exception {
        // Arrange: mock the socket and the internal queue
        Socket mockSocket = Mockito.mock(Socket.class);
        @SuppressWarnings("unchecked")
        BlockingQueue<Serializable> mockQueue = (BlockingQueue<Serializable>) Mockito.mock(BlockingQueue.class);

        // RemoteReceiverStreamClient does not expose a constructor that takes a queue,
        // so we create it with the (String, Socket) constructor and inject the mock queue via reflection.
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("test-client", mockSocket);
        client.setContext(new ContextBase());

        // Inject the mocked queue into the private field named "queue"
        Field queueField = RemoteReceiverStreamClient.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        queueField.set(client, mockQueue);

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
