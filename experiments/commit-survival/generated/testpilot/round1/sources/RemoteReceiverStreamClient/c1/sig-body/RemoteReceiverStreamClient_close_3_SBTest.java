package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Tests the {@link RemoteReceiverStreamClient#close()} method.
 *
 * The method should close the underlying socket when it is non‑null and
 * should simply return when the socket reference is {@code null}.
 */
public class RemoteReceiverStreamClient_close_3_SBTest {

    @Test
    public void testClose() throws Exception {
        // ---------- scenario 1 : socket is non‑null ----------
        ServerSocket server = new ServerSocket(0); // bind to an arbitrary free port
        Socket clientSocket = null;
        RemoteReceiverStreamClient client = null;
        try {
            clientSocket = new Socket("localhost", server.getLocalPort());

            // RemoteReceiverStreamClient has a constructor (Socket, RemoteReceiver)
            // The second argument is not used by close(), so we can safely pass null.
            client = new RemoteReceiverStreamClient(clientSocket, null);

            // invoke close() – it should delegate to CloseUtil.closeQuietly(socket)
            client.close();

            // the socket must be closed after the call
            assertTrue("Socket should be closed after close()", clientSocket.isClosed());
        } finally {
            // clean up resources in case the test fails before close()
            if (clientSocket != null && !clientSocket.isClosed()) {
                CloseUtil.closeQuietly(clientSocket);
            }
            server.close();
        }

        // ---------- scenario 2 : socket field is null ----------
        // Create a fresh instance (socket will be replaced with null)
        ServerSocket dummyServer = new ServerSocket(0);
        Socket dummySocket = new Socket("localhost", dummyServer.getLocalPort());
        RemoteReceiverStreamClient clientWithNullSocket = new RemoteReceiverStreamClient(dummySocket, null);

        // Use reflection to set the private 'socket' field to null
        Field socketField = RemoteReceiverStreamClient.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        socketField.set(clientWithNullSocket, null);

        // No exception should be thrown and the method should simply return
        clientWithNullSocket.close();

        // Verify that the field is still null (i.e., close() did not re‑assign it)
        assertNull("Socket field should remain null after close()", socketField.get(clientWithNullSocket));

        // clean up the dummy resources
        dummySocket.close();
        dummyServer.close();
    }
}
