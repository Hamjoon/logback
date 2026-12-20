package ch.qos.logback.core.net.server;

import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;

import static org.junit.Assert.*;

public class ServerSocketListener_acceptClient_1_SBDTest {

    @Test
    public void testAcceptClient() throws IOException {
        // ----- arrange -------------------------------------------------------
        // Mock the low‑level networking objects
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);
        Socket mockSocket = Mockito.mock(Socket.class);
        InetSocketAddress remoteAddr = new InetSocketAddress("127.0.0.1", 12345);

        // serverSocket.accept() should return our mocked socket
        Mockito.when(mockServerSocket.accept()).thenReturn(mockSocket);
        // socket.getRemoteSocketAddress() should return the address we defined
        Mockito.when(mockSocket.getRemoteSocketAddress()).thenReturn(remoteAddr);

        // Mock a Client instance that will be returned by createClient
        Client dummyClient = Mockito.mock(Client.class);

        // Concrete listener that records the arguments passed to createClient
        class TestListener extends ServerSocketListener<Client> {
            String capturedRemote;
            Socket capturedSocket;
            final Client clientToReturn;

            TestListener(ServerSocket serverSocket, Client clientToReturn) {
                // ServerSocketListener has a constructor that takes the ServerSocket.
                super(serverSocket);
                this.clientToReturn = clientToReturn;
            }

            @Override
            protected Client createClient(String remoteAddress, Socket socket) {
                this.capturedRemote = remoteAddress;
                this.capturedSocket = socket;
                return clientToReturn;
            }
        }

        TestListener listener = new TestListener(mockServerSocket, dummyClient);

        // ----- act -----------------------------------------------------------
        Client actualClient = listener.acceptClient();

        // ----- assert --------------------------------------------------------
        // The returned client must be the one we supplied
        assertEquals("acceptClient should return the object created by createClient",
                dummyClient, actualClient);

        // The remote address string passed to createClient must match the socket address
        assertEquals("Remote address passed to createClient is incorrect",
                remoteAddr.toString(), listener.capturedRemote);

        // The socket passed to createClient must be the same socket returned by accept()
        assertSame("Socket passed to createClient is not the one returned by ServerSocket.accept()",
                mockSocket, listener.capturedSocket);

        // Verify that ServerSocket.accept() was indeed invoked once
        Mockito.verify(mockServerSocket, Mockito.times(1)).accept();
    }
}
