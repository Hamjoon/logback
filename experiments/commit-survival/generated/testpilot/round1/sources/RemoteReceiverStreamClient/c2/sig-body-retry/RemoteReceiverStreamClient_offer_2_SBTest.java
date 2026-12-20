package ch.qos.logback.core.net.server;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;

/**
 * Tests for {@link RemoteReceiverStreamClient#offer(Serializable)}.
 * The test verifies that an {@link IllegalStateException} is thrown when the internal
 * queue is {@code null} and that the method correctly delegates to the queue when it is present.
 */
public class RemoteReceiverStreamClient_offer_2_SBTest {

    @Test
    public void testOffer() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a client instance.
        //    RemoteReceiverStreamClient does not have a no‑arg constructor.
        //    Use the (String, Socket) constructor with a mocked Socket.
        // --------------------------------------------------------------------
        Socket mockSocket = Mockito.mock(Socket.class);
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("test-client", mockSocket);

        // Access the private 'queue' field via reflection.
        Field queueField = RemoteReceiverStreamClient.class.getDeclaredField("queue");
        queueField.setAccessible(true);

        // --------------------------------------------------------------------
        // 2. When the queue is null the method must throw IllegalStateException.
        // --------------------------------------------------------------------
        queueField.set(client, null); // ensure the field is null
        try {
            client.offer("anyEvent");
            fail("Expected IllegalStateException because the queue is null");
        } catch (IllegalStateException e) {
            assertEquals("client has no event queue", e.getMessage());
        }

        // --------------------------------------------------------------------
        // 3. When the queue is present the method should delegate to queue.offer().
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        BlockingQueue<Serializable> mockQueue = Mockito.mock(BlockingQueue.class);
        Serializable testEvent = "testEvent";

        // Configure the mock to return true for the specific event.
        Mockito.when(mockQueue.offer(testEvent)).thenReturn(true);

        // Inject the mock queue into the client.
        queueField.set(client, mockQueue);

        // Invoke the method under test.
        boolean offered = client.offer(testEvent);

        // Verify the result and interaction with the mock.
        assertTrue("The offer method should return the value from queue.offer()", offered);
        Mockito.verify(mockQueue, Mockito.times(1)).offer(testEvent);
    }
}
