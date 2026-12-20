package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.net.Socket;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link RemoteReceiverStreamClient#close()}.
 */
public class RemoteReceiverStreamClient_close_3_STest {

    @Test
    public void testClose() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Mock the socket and the streams that the client will manage.
        Socket mockSocket = mock(Socket.class);
        InputStream mockIn = mock(InputStream.class);
        OutputStream mockOut = mock(OutputStream.class);

        // RemoteReceiverStreamClient expects a ContextAwareBase (or subclass) for logging.
        ContextAwareBase context = new ContextAwareBase() {};

        // Construct the client using the constructor that takes a name and a Socket.
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("test", mockSocket);
        // Set the context so that any logging inside the client does not fail.
        client.setContext(context);

        // Use reflection to inject the mocked streams into the private fields.
        // The field names are taken from the Logback source (inputStream, outputStream).
        Field inField = RemoteReceiverStreamClient.class.getDeclaredField("inputStream");
        inField.setAccessible(true);
        inField.set(client, mockIn);

        Field outField = RemoteReceiverStreamClient.class.getDeclaredField("outputStream");
        outField.setAccessible(true);
        outField.set(client, mockOut);

        // ----- act -----------------------------------------------------------
        client.close();

        // ----- assert --------------------------------------------------------
        // Verify that the socket and both streams were asked to close exactly once.
        verify(mockSocket, times(1)).close();
        verify(mockIn, times(1)).close();
        verify(mockOut, times(1)).close();

        // The close method should be idempotent – a second call must not attempt
        // to close the resources again.
        client.close();

        verify(mockSocket, times(1)).close(); // still only one invocation
        verify(mockIn, times(1)).close();
        verify(mockOut, times(1)).close();
    }
}
