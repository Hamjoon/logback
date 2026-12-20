package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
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

        // create a real listener (the constructor may try to open a real socket,
        // but we will replace that socket with our mock immediately)
        ServerSocketListener listener = new ServerSocketListener(0) {
            // no extra behaviour – we only need the concrete class
        };

        // inject the mocked ServerSocket into the listener via reflection
        Field serverSocketField = ServerSocketListener.class.getDeclaredField("serverSocket");
        serverSocketField.setAccessible(true);
        serverSocketField.set(listener, mockServerSocket);

        // ----- act -----------------------------------------------------------
        Socket returnedSocket = listener.acceptClient();

        // ----- assert ---------------------------------------------------------
        // the socket returned by acceptClient() must be the same instance that
        // the mocked ServerSocket produced
        assertSame("acceptClient should return the socket supplied by ServerSocket.accept()",
                mockClientSocket, returnedSocket);

        // verify that accept() was indeed invoked exactly once
        verify(mockServerSocket, times(1)).accept();
    }
}
