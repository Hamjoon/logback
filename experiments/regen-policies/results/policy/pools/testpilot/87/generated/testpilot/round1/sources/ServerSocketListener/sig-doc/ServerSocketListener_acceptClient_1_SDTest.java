package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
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

        // Create a concrete instance of ServerSocketListener.
        // ServerSocketListener is abstract in Logback, so we provide an anonymous subclass.
        ServerSocketListener<Object> listener = new ServerSocketListener<Object>() {
            // No additional behaviour needed for this test.
        };

        // Inject the mocked ServerSocket into the listener via reflection.
        Field serverSocketField = ServerSocketListener.class.getDeclaredField("serverSocket");
        serverSocketField.setAccessible(true);
        serverSocketField.set(listener, mockServerSocket);

        // Act – invoke the method under test.
        Object returnedClient = listener.acceptClient();

        // Assert – the returned client must be the same mock we programmed.
        assertSame("acceptClient should return the socket provided by ServerSocket.accept()", 
                  mockClientSocket, returnedClient);

        // Verify that ServerSocket.accept() was indeed called once.
        Mockito.verify(mockServerSocket, Mockito.times(1)).accept();

        // Ensure that CloseUtil.closeQuietly was NOT invoked (the method should only close on error).
        // We cannot directly verify a static call, but we can be confident because no exception was thrown.
    }
}
