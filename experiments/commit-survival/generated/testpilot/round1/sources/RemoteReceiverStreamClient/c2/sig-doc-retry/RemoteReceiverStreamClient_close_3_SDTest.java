package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.net.Socket;

import static org.junit.Assert.*;

public class RemoteReceiverStreamClient_close_3_SDTest {

    @Test
    public void testClose() throws Exception {
        // ----- arrange -------------------------------------------------------
        Socket mockSocket = Mockito.mock(Socket.class);
        InputStream mockIn = Mockito.mock(InputStream.class);
        OutputStream mockOut = Mockito.mock(OutputStream.class);

        Mockito.when(mockSocket.getInputStream()).thenReturn(mockIn);
        Mockito.when(mockSocket.getOutputStream()).thenReturn(mockOut);

        // RemoteReceiverStreamClient expects a name (String) and a Socket
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("test-client", mockSocket);

        // sanity check – client should not be closed yet
        Field closedField = RemoteReceiverStreamClient.class.getDeclaredField("closed");
        closedField.setAccessible(true);
        assertFalse((Boolean) closedField.get(client));

        // ----- act -----------------------------------------------------------
        client.close();

        // ----- assert --------------------------------------------------------
        // 1. the internal closed flag must be true
        assertTrue((Boolean) closedField.get(client));

        // 2. the input stream, output stream and socket must have been closed
        Mockito.verify(mockIn).close();
        Mockito.verify(mockOut).close();
        Mockito.verify(mockSocket).close();

        // 3. calling close() a second time must be a no‑op (no additional close calls)
        client.close(); // second invocation
        Mockito.verify(mockIn, Mockito.times(1)).close();
        Mockito.verify(mockOut, Mockito.times(1)).close();
        Mockito.verify(mockSocket, Mockito.times(1)).close();
    }
}
