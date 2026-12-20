package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.net.Socket;
import java.util.Queue;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;

public class RemoteReceiverStreamClient_offer_2_SDTest {

    @Test
    public void testOffer() throws Exception {
        // -----------------------------------------------------------------
        // 1️⃣  Mock a socket – the client only needs the streams, no real I/O.
        // -----------------------------------------------------------------
        Socket mockSocket = Mockito.mock(Socket.class);
        Mockito.when(mockSocket.getInputStream())
               .thenReturn(new ByteArrayInputStream(new byte[0]));
        Mockito.when(mockSocket.getOutputStream())
               .thenReturn(new ByteArrayOutputStream());

        // -----------------------------------------------------------------
        // 2️⃣  Minimal ContextAwareBase implementation (required for logging).
        // -----------------------------------------------------------------
        ContextAwareBase context = new ContextAwareBase() {};

        // -----------------------------------------------------------------
        // 3️⃣  Construct the client using the constructor that actually exists:
        //    RemoteReceiverStreamClient(String name, Socket socket)
        // -----------------------------------------------------------------
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("test-client", mockSocket);
        client.setContext(context);          // give the client a context

        // -----------------------------------------------------------------
        // 4️⃣  The event to offer – any Serializable will do.
        // -----------------------------------------------------------------
        String event = "test-event";

        // -----------------------------------------------------------------
        // 5️⃣  Verify that the offer method returns true.
        // -----------------------------------------------------------------
        boolean offered = client.offer(event);
        assertTrue("offer should return true for a non‑closed client", offered);

        // -----------------------------------------------------------------
        // 6️⃣  Use reflection to inspect the internal queue and ensure the
        //    event was queued.
        // -----------------------------------------------------------------
        Field queueField = RemoteReceiverStreamClient.class.getDeclaredField("eventQueue");
        queueField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Queue<Serializable> queue = (Queue<Serializable>) queueField.get(client);

        assertThat("eventQueue should contain the offered event", queue, contains(event));
    }
}
