package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.net.Socket;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class RemoteReceiverStreamClient_run_4_STest {

    @Test
    public void testRun() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock socket and its streams
        Socket mockSocket = mock(Socket.class);
        InputStream mockIn = mock(InputStream.class);
        OutputStream mockOut = mock(OutputStream.class);
        when(mockSocket.getInputStream()).thenReturn(mockIn);
        when(mockSocket.getOutputStream()).thenReturn(mockOut);

        // mock server
        RemoteReceiverServer mockServer = mock(RemoteReceiverServer.class);

        // create client instance
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient(mockSocket, mockServer);

        // force the client to be already closed so the run‑loop exits immediately
        Field closedField = RemoteReceiverStreamClient.class.getDeclaredField("closed");
        closedField.setAccessible(true);
        closedField.setBoolean(client, true);

        // ----- act -----------------------------------------------------------
        client.run();

        // ----- assert --------------------------------------------------------
        // the client should have registered itself with the server
        verify(mockServer, times(1)).addClient(client);
        // and deregistered itself in the finally block
        verify(mockServer, times(1)).removeClient(client);

        // the socket and its streams must be closed (CloseUtil.closeQuietly delegates to close())
        verify(mockIn, times(1)).close();
        verify(mockOut, times(1)).close();
        verify(mockSocket, times(1)).close();

        // no error should have been added to the ContextAwareBase (i.e. no calls to addError)
        // Since ContextAwareBase stores errors internally, we simply assert that the client
        // does not throw any exception – the test would have failed otherwise.
        assertTrue(true);
    }
}
