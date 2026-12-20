package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.Socket;

/**
 * Tests for {@link RemoteReceiverStreamClient#close()}.
 */
public class RemoteReceiverStreamClient_close_3_SBTest {

    @Test
    public void testClose() throws Exception {
        // Create the client instance
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient();

        // Access the private 'socket' field via reflection
        Field socketField = RemoteReceiverStreamClient.class.getDeclaredField("socket");
        socketField.setAccessible(true);

        // -----------------------------------------------------------------
        // 1) When socket is null, close() should simply return without error
        // -----------------------------------------------------------------
        socketField.set(client, null);
        // No exception should be thrown
        client.close();

        // -----------------------------------------------------------------
        // 2) When socket is non‑null, close() must delegate to CloseUtil,
        //    which ultimately calls Socket.close()
        // -----------------------------------------------------------------
        Socket mockSocket = Mockito.mock(Socket.class);
        socketField.set(client, mockSocket);

        client.close();

        // Verify that the socket's close method was invoked exactly once
        Mockito.verify(mockSocket, Mockito.times(1)).close();
    }
}
