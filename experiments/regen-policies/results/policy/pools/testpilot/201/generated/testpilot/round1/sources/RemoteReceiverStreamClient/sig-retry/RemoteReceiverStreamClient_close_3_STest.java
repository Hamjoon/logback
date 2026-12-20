package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.net.Socket;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class RemoteReceiverStreamClient_close_3_STest {

    @Test
    public void testClose() throws Exception {
        // Arrange: create mocks for the resources that RemoteReceiverStreamClient should close
        InputStream mockInput = mock(InputStream.class);
        OutputStream mockOutput = mock(OutputStream.class);
        Socket mockSocket = mock(Socket.class);

        // RemoteReceiverStreamClient expects a name (String) as the first argument.
        // The actual value is irrelevant for the test, so we use a simple constant.
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("test-client", mockSocket);

        // Use reflection to inject the mocked streams into the client
        Field inputField = RemoteReceiverStreamClient.class.getDeclaredField("inputStream");
        inputField.setAccessible(true);
        inputField.set(client, mockInput);

        Field outputField = RemoteReceiverStreamClient.class.getDeclaredField("outputStream");
        outputField.setAccessible(true);
        outputField.set(client, mockOutput);

        // The socket field is already set by the constructor, but we set it again for completeness
        Field socketField = RemoteReceiverStreamClient.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        socketField.set(client, mockSocket);

        // Act: close the client the first time
        client.close();

        // Assert: each resource should have been closed exactly once
        verify(mockInput, times(1)).close();
        verify(mockOutput, times(1)).close();
        verify(mockSocket, times(1)).close();

        // Act: close the client a second time (should be a no‑op)
        client.close();

        // Assert: no additional close calls should have been made
        verifyNoMoreInteractions(mockInput, mockOutput, mockSocket);
    }
}
