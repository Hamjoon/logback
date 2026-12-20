package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;

import java.net.ServerSocket;
import java.net.InetSocketAddress;

/**
 * Tests the {@link ServerSocketListener#toString()} implementation.
 */
public class ServerSocketListener_toString_3_SBDTest {

    @Test
    public void testToString() throws Exception {
        // Create a real ServerSocket bound to an arbitrary free port.
        ServerSocket serverSocket = new ServerSocket(0);
        try {
            // Capture the local address that the listener should report.
            InetSocketAddress localAddress = (InetSocketAddress) serverSocket.getLocalSocketAddress();

            // Instantiate the listener with the real socket.
            // The current Logback API provides a constructor that only requires the ServerSocket.
            ServerSocketListener listener = new ServerSocketListener(serverSocket);

            // Verify that toString() returns the string representation of the socket's local address.
            assertEquals(localAddress.toString(), listener.toString());
        } finally {
            // Ensure the socket is closed even if the test fails.
            serverSocket.close();
        }
    }
}
