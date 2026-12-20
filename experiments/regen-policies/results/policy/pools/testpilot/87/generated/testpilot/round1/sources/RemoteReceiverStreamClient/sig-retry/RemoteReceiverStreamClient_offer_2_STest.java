package ch.qos.logback.core.net.server;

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
 * Tests for {@link RemoteReceiverStreamClient#offer(Serializable)}.
 */
public class RemoteReceiverStreamClient_offer_2_STest {

    @Test
    public void testOffer() throws Exception {
        // Arrange: create mocks for the socket and the internal event queue
        Socket mockSocket = Mockito.mock(Socket.class);
        @SuppressWarnings("unchecked")
        BlockingQueue<Serializable> mockQueue = (BlockingQueue<Serializable>) Mockito.mock(BlockingQueue.class);

        // Stub the queue to return true when an element is offered
        Mockito.when(mockQueue.offer(Mockito.any(Serializable.class))).thenReturn(true);

        // Create the client instance with the mocked socket (the first argument is a name)
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("test-client", mockSocket);

        // Inject the mocked queue into the client via reflection
        Field queueField = RemoteReceiverStreamClient.class.getDeclaredField("eventQueue");
        queueField.setAccessible(true);
        queueField.set(client, mockQueue);

        // Act: call the method under test
        String testEvent = "test-event";
        boolean result = client.offer(testEvent);

        // Assert: the method should return the value from the queue and the queue should have been invoked
        assertTrue("offer should return true when the underlying queue accepts the element", result);
        Mockito.verify(mockQueue, Mockito.times(1)).offer(testEvent);
    }
}
