package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketAddress;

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

        // Concrete listener that records the arguments passed to createClient
        class TestListener extends ServerSocketListener<String> {
            String capturedRemote;
            Socket capturedSocket;
            final String clientToReturn;

            TestListener(ServerSocket serverSocket, String clientToReturn) {
                // ServerSocketListener has a protected field `serverSocket`.
                // The superclass does not expose a public constructor that takes a ServerSocket,
                // so we set the field via reflection.
                super();
                this.clientToReturn = clientToReturn;
                try {
                    java.lang.reflect.Field f = ServerSocketListener.class.getDeclaredField("serverSocket");
                    f.setAccessible(true);
                    f.set(this, serverSocket);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }

            @Override
            protected String createClient(String remoteAddress, Socket socket) {
                this.capturedRemote = remoteAddress;
                this.capturedSocket = socket;
                return clientToReturn;
            }
        }

        final String expectedClient = "dummy-client";
        TestListener listener = new TestListener(mockServerSocket, expectedClient);

        // ----- act -----------------------------------------------------------
        String actualClient = listener.acceptClient();

        // ----- assert --------------------------------------------------------
        // The returned client must be the one we supplied
        assertEquals("acceptClient should return the object created by createClient",
                expectedClient, actualClient);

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
