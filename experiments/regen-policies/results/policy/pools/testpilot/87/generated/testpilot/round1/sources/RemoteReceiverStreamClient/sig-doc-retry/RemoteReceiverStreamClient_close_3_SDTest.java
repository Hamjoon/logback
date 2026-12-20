package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.RemoteReceiverStreamClient;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.Socket;

/**
 * Tests for {@link RemoteReceiverStreamClient#close()}.
 */
public class RemoteReceiverStreamClient_close_3_SDTest {

    @Test
    public void testClose() throws Exception {
        // Arrange: create a mock Socket and the client under test.
        // The constructor requires a name (String) and a Socket.
        Socket mockSocket = Mockito.mock(Socket.class);
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("test-client", mockSocket);

        // Act: invoke the method under test.
        client.close();

        // Assert: the socket's close method must have been called exactly once.
        Mockito.verify(mockSocket, Mockito.times(1)).close();

        // Assert: the internal 'interrupted' flag must be true after close().
        Field interruptedField = RemoteReceiverStreamClient.class.getDeclaredField("interrupted");
        interruptedField.setAccessible(true);
        boolean interrupted = (Boolean) interruptedField.get(client);
        assertTrue("interrupted flag should be true after close()", interrupted);
    }
}
