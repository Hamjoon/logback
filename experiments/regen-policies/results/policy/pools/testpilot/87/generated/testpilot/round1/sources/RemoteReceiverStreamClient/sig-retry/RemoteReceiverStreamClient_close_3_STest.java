package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;

import static org.mockito.Mockito.*;

public class RemoteReceiverStreamClient_close_3_STest {

    @Test
    public void testClose() throws Exception {
        // Arrange: create mocks for the socket and its streams
        Socket mockSocket = mock(Socket.class);
        InputStream mockIn = mock(InputStream.class);
        OutputStream mockOut = mock(OutputStream.class);

        // Stub the socket to return the mocked streams
        when(mockSocket.getInputStream()).thenReturn(mockIn);
        when(mockSocket.getOutputStream()).thenReturn(mockOut);

        // RemoteReceiverStreamClient expects a name (String) and a Socket in its constructor
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("test-client", mockSocket);

        // The client inherits ContextAwareBase, so we can set a context if needed
        ContextAwareBase context = new ContextAwareBase();
        client.setContext(context);

        // Act: invoke the method under test
        client.close();

        // Assert: verify that each resource was closed exactly once
        verify(mockIn, times(1)).close();
        verify(mockOut, times(1)).close();
        verify(mockSocket, times(1)).close();
    }
}
