package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.net.Socket;

import static org.junit.Assert.*;

public class RemoteReceiverStreamClient_close_3_SBDTest {

    @Test
    public void testClose() throws Exception {
        // ---------- scenario 1: socket is non‑null ----------
        // mock a Socket that will be passed to the constructor
        Socket mockSocket = Mockito.mock(Socket.class);

        // create a client instance using the (String, Socket) constructor
        RemoteReceiverStreamClient clientWithSocket = new RemoteReceiverStreamClient("test-client-1", mockSocket);

        // replace the internal socket field with the same mock (ensures the field is set via reflection)
        Field socketField = RemoteReceiverStreamClient.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        socketField.set(clientWithSocket, mockSocket);

        // invoke close()
        clientWithSocket.close();

        // verify that CloseUtil.closeQuietly ultimately called socket.close()
        Mockito.verify(mockSocket, Mockito.times(1)).close();

        // ---------- scenario 2: socket is null ----------
        // create a client instance using the (String, OutputStream) constructor
        RemoteReceiverStreamClient clientWithNullSocket =
                new RemoteReceiverStreamClient("test-client-2", new ByteArrayOutputStream());

        // ensure the socket field is null (it is by default, but set explicitly for clarity)
        socketField.set(clientWithNullSocket, null);

        // invoking close() should not throw any exception
        try {
            clientWithNullSocket.close();
        } catch (Exception e) {
            fail("close() should not throw when socket is null, but threw: " + e);
        }

        // no further interactions with the mock socket should have occurred
        Mockito.verifyNoMoreInteractions(mockSocket);
    }
}
