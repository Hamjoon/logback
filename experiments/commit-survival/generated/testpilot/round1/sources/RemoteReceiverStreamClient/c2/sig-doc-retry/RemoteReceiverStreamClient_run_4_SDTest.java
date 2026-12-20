package ch.qos.logback.core.net.server;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

import static org.mockito.Mockito.*;

/**
 * Tests the {@link RemoteReceiverStreamClient#run()} method.
 */
public class RemoteReceiverStreamClient_run_4_SDTest {

    /**
     * Minimal stub of the class that the production code expects.
     * The real Logback library provides a richer implementation, but for the
     * purpose of this unit test we only need the {@code add(Object)} method.
     */
    static class RemoteReceiverBase {
        public void add(Object o) {
            // no‑op – behaviour is verified via a Mockito mock
        }
    }

    @Test
    public void testRun() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a serialized payload ("test") that the client will read.
        // -----------------------------------------------------------------
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(baos);
        String payload = "test";
        oos.writeObject(payload);
        oos.flush();
        byte[] serialized = baos.toByteArray();

        // --------------------------------------------------------------
        // 2. Mock a Socket that returns the prepared InputStream.
        // --------------------------------------------------------------
        Socket socket = mock(Socket.class);
        when(socket.getInputStream()).thenReturn(new ByteArrayInputStream(serialized));
        // The client may try to close the socket; make sure close() does not throw.
        doNothing().when(socket).close();

        // --------------------------------------------------------------
        // 3. Mock the RemoteReceiverBase to verify that add(...) is called.
        // --------------------------------------------------------------
        RemoteReceiverBase receiver = mock(RemoteReceiverBase.class);
        // No additional behaviour required for this test.
        doNothing().when(receiver).add(any());

        // --------------------------------------------------------------
        // 4. Create the client and invoke run().
        // --------------------------------------------------------------
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient(socket, receiver);
        client.run();

        // --------------------------------------------------------------
        // 5. Verify interactions.
        // --------------------------------------------------------------
        // The receiver should have received exactly one call with the payload.
        verify(receiver, times(1)).add(eq(payload));

        // The socket should have been closed at the end of run().
        verify(socket, times(1)).close();
    }
}
