package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.RemoteReceiverStreamClient;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.fail;

public class RemoteReceiverStreamClient_offer_2_SBTest {

    @Test
    public void testOffer() throws Exception {
        // -----------------------------------------------------------------
        // 1) When the internal queue is null the method must throw
        //    IllegalStateException.
        // -----------------------------------------------------------------
        // Create a client instance using a constructor that matches the
        // available API. We use a dummy name and a mocked Socket (or
        // OutputStream) – the actual values are irrelevant for this test.
        Socket mockSocket = Mockito.mock(Socket.class);
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("dummy", mockSocket);

        // Ensure the private field 'queue' is null (it is by default, but we
        // set it explicitly for clarity).
        Field queueField = RemoteReceiverStreamClient.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        queueField.set(client, null);

        try {
            client.offer((Serializable) "event");
            fail("Expected IllegalStateException when queue is null");
        } catch (IllegalStateException ise) {
            // expected
        }

        // -----------------------------------------------------------------
        // 2) When the queue is present the method should delegate to
        //    queue.offer(event) and return its result.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        BlockingQueue<Serializable> mockQueue = (BlockingQueue<Serializable>) Mockito.mock(BlockingQueue.class);
        // Stub the mock to return true for any offered event
        Mockito.when(mockQueue.offer(Mockito.any(Serializable.class))).thenReturn(true);

        // Inject the mock queue into the client
        queueField.set(client, mockQueue);

        // Call offer and verify the returned value
        boolean result = client.offer((Serializable) "myEvent");
        assertThat(result, is(true));

        // Verify that the mock queue's offer method was invoked with the exact argument
        Mockito.verify(mockQueue).offer("myEvent");
    }
}
