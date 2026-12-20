package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.Socket;

import static org.junit.Assert.*;

public class RemoteReceiverStreamClient_close_3_SBDTest {

    @Test
    public void testClose() throws Exception {
        // ---------- scenario 1: socket is non‑null ----------
        // create a client instance
        RemoteReceiverStreamClient clientWithSocket = new RemoteReceiverStreamClient();

        // mock a Socket and inject it into the client via reflection
        Socket mockSocket = Mockito.mock(Socket.class);
        Field socketField = RemoteReceiverStreamClient.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        socketField.set(clientWithSocket, mockSocket);

        // invoke close()
        clientWithSocket.close();

        // verify that CloseUtil.closeQuietly ultimately called socket.close()
        Mockito.verify(mockSocket, Mockito.times(1)).close();

        // ---------- scenario 2: socket is null ----------
        RemoteReceiverStreamClient clientWithNullSocket = new RemoteReceiverStreamClient();

        // ensure the socket field is null (it is by default, but set explicitly)
        socketField.set(clientWithNullSocket, null);

        // invoking close() should not throw any exception
        try {
            clientWithNullSocket.close();
        } catch (Exception e) {
            fail("close() should not throw when socket is null, but threw: " + e);
        }

        // no interactions with any socket should have occurred
        // (the mock from the first scenario is untouched)
        Mockito.verifyNoMoreInteractions(mockSocket);
    }
}
