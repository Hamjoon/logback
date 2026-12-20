package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.ServerSocket;
import java.net.Socket;

import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.*;

public class ServerSocketListener_acceptClient_1_SDTest {

    @Test
    public void testAcceptClient() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock the ServerSocket and the client Socket it should return
        ServerSocket mockServerSocket = mock(ServerSocket.class);
        Socket mockClientSocket = mock(Socket.class);
        when(mockServerSocket.accept()).thenReturn(mockClientSocket);

        // mock a Client that will be returned by the concrete implementation
        Client mockClient = mock(Client.class);

        // create a concrete listener by providing an implementation of the
        // abstract createClient method.  The implementation simply returns the
        // mocked Client irrespective of the arguments.
        ServerSocketListener listener = new ServerSocketListener() {
            @Override
            protected Client createClient(String clientName, Socket socket) {
                return mockClient;
            }
        };

        // inject the mocked ServerSocket into the listener via reflection
        Field serverSocketField = ServerSocketListener.class.getDeclaredField("serverSocket");
        serverSocketField.setAccessible(true);
        serverSocketField.set(listener, mockServerSocket);

        // ----- act -----------------------------------------------------------
        Client returnedClient = listener.acceptClient();

        // ----- assert ---------------------------------------------------------
        // the client returned by acceptClient() must be the same instance that
        // the overridden createClient method supplied
        assertSame("acceptClient should return the client supplied by createClient()",
                mockClient, returnedClient);

        // verify that ServerSocket.accept() was indeed invoked exactly once
        verify(mockServerSocket, times(1)).accept();
    }
}
