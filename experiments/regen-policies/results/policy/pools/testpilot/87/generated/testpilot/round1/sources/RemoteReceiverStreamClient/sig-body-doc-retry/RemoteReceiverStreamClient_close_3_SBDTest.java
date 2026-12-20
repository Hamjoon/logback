package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.Socket;

import static org.junit.Assert.fail;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Tests for {@link RemoteReceiverStreamClient#close()}.
 */
public class RemoteReceiverStreamClient_close_3_SBDTest {

    @Test
    public void testClose() throws Exception {
        // -----------------------------------------------------------------
        // 1. Verify that when a non‑null socket is present, closeQuietly is
        //    invoked (which in turn calls Socket#close()).
        // -----------------------------------------------------------------
        // RemoteReceiverStreamClient does not have a no‑arg constructor.
        // Use the (String, Socket) constructor with a dummy name and a null
        // socket – we will inject the mock socket via reflection.
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("test-client", null);

        // create a mock Socket
        Socket mockSocket = Mockito.mock(Socket.class);

        // inject the mock into the private 'socket' field
        Field socketField = RemoteReceiverStreamClient.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        socketField.set(client, mockSocket);

        // invoke close()
        client.close();

        // verify that the socket's close method was called exactly once
        verify(mockSocket, times(1)).close();

        // -----------------------------------------------------------------
        // 2. Verify that when the socket field is null, close() returns
        //    silently without throwing an exception or attempting a close.
        // -----------------------------------------------------------------
        // set the socket field to null (it is already null after the first close,
        // but we set it explicitly for clarity)
        socketField.set(client, null);

        try {
            client.close(); // should be a no‑op
        } catch (Exception e) {
            fail("close() should not throw when socket is null, but threw: " + e);
        }

        // No further interactions with the mock socket should have occurred
        verify(mockSocket, times(1)).close(); // still only the first call
    }
}
