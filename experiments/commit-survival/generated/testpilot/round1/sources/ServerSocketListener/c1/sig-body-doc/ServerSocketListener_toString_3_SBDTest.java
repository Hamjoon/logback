package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ServerSocketListener;
import ch.qos.logback.core.net.server.ServerSocketReceiver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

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

            // Mock the receiver – its behaviour is irrelevant for this test.
            ServerSocketReceiver mockReceiver = Mockito.mock(ServerSocketReceiver.class);

            // Instantiate the listener with the real socket and the mocked receiver.
            ServerSocketListener listener = new ServerSocketListener(serverSocket, mockReceiver);

            // Verify that toString() returns the string representation of the socket's local address.
            assertEquals(localAddress.toString(), listener.toString());
        } finally {
            // Ensure the socket is closed even if the test fails.
            serverSocket.close();
        }
    }
}
