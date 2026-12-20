package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.ServerSocket;
import java.net.Socket;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ServerSocketListener_acceptClient_1_SDTest {

    @Test
    public void testAcceptClient() throws Exception {
        // Arrange – create mocks for ServerSocket and the client Socket it should return
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);
        Socket mockClientSocket = Mockito.mock(Socket.class);
        Mockito.when(mockServerSocket.accept()).thenReturn(mockClientSocket);

        // Mock a Client instance that the listener will return
        Client mockClient = Mockito.mock(Client.class);

        // Create a concrete instance of ServerSocketListener.
        // ServerSocketListener is abstract and requires a type that extends Client.
        ServerSocketListener<Client> listener = new ServerSocketListener<Client>(mockServerSocket) {
            @Override
            protected Client createClient(String name, Socket socket) {
                // Verify that the socket passed to createClient is the one we mocked
                assertSame("Socket passed to createClient must be the mocked socket",
                           mockClientSocket, socket);
                // Return the mocked client
                return mockClient;
            }
        };

        // Act – invoke the method under test.
        Client returnedClient = listener.acceptClient();

        // Assert – the returned client must be the same mock we programmed.
        assertSame("acceptClient should return the client created by createClient()",
                   mockClient, returnedClient);

        // Verify that ServerSocket.accept() was indeed called once.
        Mockito.verify(mockServerSocket, Mockito.times(1)).accept();

        // Ensure that CloseUtil.closeQuietly was NOT invoked (the method should only close on error).
        // We cannot directly verify a static call, but the absence of an exception indicates normal flow.
    }
}
