package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.lang.reflect.Field;

/**
 * Tests for {@link RemoteReceiverStreamClient#close()}.
 */
public class RemoteReceiverStreamClient_close_3_STest {

    @Test
    public void testClose() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the low‑level resources that RemoteReceiverStreamClient will close.
        Socket mockSocket = Mockito.mock(Socket.class);
        InputStream mockInput = Mockito.mock(InputStream.class);
        OutputStream mockOutput = Mockito.mock(OutputStream.class);
        ContextAwareBase mockContext = new ContextAwareBase();

        // The public constructor of RemoteReceiverStreamClient expects a name and a
        // Socket (or an OutputStream).  We use the (String, Socket) variant.
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("test-client", mockSocket);
        // Set a context so that the client behaves like a real instance.
        client.setContext(mockContext);

        // Use reflection to inject the mocked streams into the client (they are
        // private fields named 'is' and 'os' in the actual implementation).
        Field isField = RemoteReceiverStreamClient.class.getDeclaredField("is");
        isField.setAccessible(true);
        isField.set(client, mockInput);

        Field osField = RemoteReceiverStreamClient.class.getDeclaredField("os");
        osField.setAccessible(true);
        osField.set(client, mockOutput);

        // ----- Act -----------------------------------------------------------
        client.close(); // first close – should close all resources

        // ----- Assert --------------------------------------------------------
        // Verify that each resource's close method was invoked exactly once.
        Mockito.verify(mockInput, Mockito.times(1)).close();
        Mockito.verify(mockOutput, Mockito.times(1)).close();
        Mockito.verify(mockSocket, Mockito.times(1)).close();

        // Calling close a second time must be a no‑op (resources already closed).
        client.close();

        // No additional invocations should have happened.
        Mockito.verifyNoMoreInteractions(mockInput, mockOutput, mockSocket);
    }
}
