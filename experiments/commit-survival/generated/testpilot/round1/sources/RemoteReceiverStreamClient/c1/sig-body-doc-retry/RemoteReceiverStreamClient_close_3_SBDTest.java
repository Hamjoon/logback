package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.net.Socket;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class RemoteReceiverStreamClient_close_3_SBDTest {

    @Test
    public void testClose() throws Exception {
        // -----------------------------------------------------------------
        // 1) When the internal socket is null, close() should simply return
        //    without invoking CloseUtil.closeQuietly(...)
        // -----------------------------------------------------------------
        RemoteReceiverStreamClient clientNull = new RemoteReceiverStreamClient("test-client", null);
        // force the private 'socket' field to null (it is already null, but we set it explicitly for clarity)
        setSocketField(clientNull, null);

        try (MockedStatic<CloseUtil> mockedCloseUtil = Mockito.mockStatic(CloseUtil.class)) {
            clientNull.close();
            // No interaction with CloseUtil should have happened
            mockedCloseUtil.verifyNoInteractions();
        }

        // -----------------------------------------------------------------
        // 2) When the internal socket is non‑null, close() must delegate to
        //    CloseUtil.closeQuietly(socket)
        // -----------------------------------------------------------------
        RemoteReceiverStreamClient clientWithSocket = new RemoteReceiverStreamClient("test-client", null);
        Socket mockSocket = Mockito.mock(Socket.class);
        setSocketField(clientWithSocket, mockSocket);

        try (MockedStatic<CloseUtil> mockedCloseUtil = Mockito.mockStatic(CloseUtil.class)) {
            clientWithSocket.close();
            // Verify that CloseUtil.closeQuietly was called exactly once with the mock socket
            mockedCloseUtil.verify(() -> CloseUtil.closeQuietly(mockSocket));
        }
    }

    /**
     * Utility that uses reflection to set the private {@code socket} field of
     * {@link RemoteReceiverStreamClient}. The field name is known from the
     * source code of the class under test.
     */
    private static void setSocketField(RemoteReceiverStreamClient client, Socket socket) throws Exception {
        Field socketField = RemoteReceiverStreamClient.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        socketField.set(client, socket);
    }
}
