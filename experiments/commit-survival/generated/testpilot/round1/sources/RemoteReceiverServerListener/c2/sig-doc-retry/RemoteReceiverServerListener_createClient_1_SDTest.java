package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;
import java.net.Socket;
import java.net.ServerSocket;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code createClient(String, Socket)} method of
 * {@link RemoteReceiverServerListener}.
 */
public class RemoteReceiverServerListener_createClient_1_SDTest {

    /**
     * A minimal concrete implementation of {@link RemoteReceiverServerListener}
     * required for instantiating the abstract class.
     */
    private static class TestListener extends RemoteReceiverServerListener {
        /**
         * Constructs the listener with a dummy {@link ServerSocket}. The
         * {@code RemoteReceiverServerListener} constructor requires a
         * {@code ServerSocket} instance, so we create one bound to an
         * automatically‑assigned free port.
         */
        TestListener() throws IOException {
            super(new ServerSocket(0));
        }

        @Override
        protected void onMessage(Object msg) {
            // no‑op for test
        }

        @Override
        protected void onException(Throwable t) {
            // no‑op for test
        }
    }

    /**
     * A simple {@link Socket} implementation that returns supplied streams.
     */
    private static class DummySocket extends Socket {
        private final InputStream in;
        private final OutputStream out;

        DummySocket(InputStream in, OutputStream out) {
            this.in = in;
            this.out = out;
        }

        @Override
        public InputStream getInputStream() {
            return in;
        }

        @Override
        public OutputStream getOutputStream() {
            return out;
        }
    }

    @Test
    public void testCreateClient() throws Exception {
        // --------------------------------------------------------------------
        // Prepare a valid ObjectInputStream header – RemoteReceiverClient
        // creates an ObjectInputStream in its constructor, which expects the
        // stream header.
        // --------------------------------------------------------------------
        ByteArrayOutputStream headerOut = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(headerOut);
        oos.flush();                     // writes the serialization header
        byte[] headerBytes = headerOut.toByteArray();

        InputStream fakeIn = new ByteArrayInputStream(headerBytes);
        OutputStream fakeOut = new ByteArrayOutputStream();

        // --------------------------------------------------------------------
        // Build the dummy socket and the concrete listener.
        // --------------------------------------------------------------------
        DummySocket socket = new DummySocket(fakeIn, fakeOut);
        TestListener listener = new TestListener();

        // --------------------------------------------------------------------
        // Invoke the method under test.
        // --------------------------------------------------------------------
        RemoteReceiverClient client = listener.createClient("client-123", socket);
        assertNotNull("createClient must not return null", client);

        // --------------------------------------------------------------------
        // Verify that the returned client contains the expected state.
        // --------------------------------------------------------------------
        // clientId
        Field clientIdField = RemoteReceiverClient.class.getDeclaredField("clientId");
        clientIdField.setAccessible(true);
        String clientId = (String) clientIdField.get(client);
        assertEquals("clientId should be the one passed to createClient", "client-123", clientId);

        // socket reference
        Field socketField = RemoteReceiverClient.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        Socket storedSocket = (Socket) socketField.get(client);
        assertSame("socket stored in client must be the same instance supplied", socket, storedSocket);

        // listener reference
        Field listenerField = RemoteReceiverClient.class.getDeclaredField("listener");
        listenerField.setAccessible(true);
        RemoteReceiverServerListener storedListener = (RemoteReceiverServerListener) listenerField.get(client);
        assertSame("listener stored in client must be the same instance that created it", listener, storedListener);
    }
}
