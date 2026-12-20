package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.RemoteReceiverStreamClient;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;

/**
 * Tests for {@link RemoteReceiverStreamClient#offer(Serializable)}.
 * The test covers both the illegal‑state path (queue == null) and the
 * normal path where the underlying queue is mocked.
 */
public class RemoteReceiverStreamClient_offer_2_SBTest {

    @Test
    public void testOffer() throws Exception {
        // -----------------------------------------------------------------
        // 1. Verify that an IllegalStateException is thrown when the queue is null
        // -----------------------------------------------------------------
        // RemoteReceiverStreamClient does not have a no‑arg constructor.
        // Use a dummy constructor (String, Socket) – the actual arguments are
        // irrelevant for the behaviour we are testing, so we mock them.
        Socket mockSocket = Mockito.mock(Socket.class);
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("dummy", mockSocket);

        // Force the internal queue field to be null (in case the constructor
        // initialises it to a non‑null value).
        Field queueField = RemoteReceiverStreamClient.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        queueField.set(client, null);

        try {
            client.offer("test-event");
            fail("Expected IllegalStateException when queue is null");
        } catch (IllegalStateException ise) {
            // expected
            assertThat(ise.getMessage(), containsString("client has no event queue"));
        }

        // -----------------------------------------------------------------
        // 2. Verify normal behaviour when a queue is present
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        BlockingQueue<Serializable> mockQueue = (BlockingQueue<Serializable>) Mockito.mock(BlockingQueue.class);
        // Simulate a successful offer
        Mockito.when(mockQueue.offer(Mockito.any(Serializable.class))).thenReturn(true);

        // Inject the mock queue into the client
        queueField.set(client, mockQueue);

        // Call offer and assert the returned value
        boolean result = client.offer("another-event");
        assertTrue("offer should return true as per the mocked queue", result);

        // Verify that the mock queue received the exact object we passed
        Mockito.verify(mockQueue, Mockito.times(1)).offer("another-event");
    }
}
