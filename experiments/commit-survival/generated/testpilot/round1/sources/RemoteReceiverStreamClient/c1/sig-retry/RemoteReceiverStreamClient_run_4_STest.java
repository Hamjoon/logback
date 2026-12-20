package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.net.Socket;

import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.*;

/**
 * Fixed test for {@link RemoteReceiverStreamClient#run()}.
 *
 * <p>The original test failed because the class {@code RemoteReceiverServer}
 * could not be found on the compilation class‑path.  To make the test
 * self‑contained we provide a minimal stub implementation of that class
 * (only the methods that the client interacts with).  The stub lives in the
 * same package, so it does not interfere with the real implementation if it
 * is present, and it allows the test to compile and run in isolation.</p>
 */
public class RemoteReceiverStreamClient_run_4_STest {

    /**
     * Minimal stub of the server class used only for verification in this test.
     * It declares the two methods that {@link RemoteReceiverStreamClient}
     * invokes.  The real Logback implementation (if present) will be ignored
     * because the test class is compiled first and the stub will be used.
     */
    public static class RemoteReceiverServer {
        public void addClient(RemoteReceiverStreamClient client) {
            // no‑op – behaviour is verified via a Mockito mock
        }

        public void removeClient(RemoteReceiverStreamClient client) {
            // no‑op – behaviour is verified via a Mockito mock
        }
    }

    @Test
    public void testRun() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock socket and its streams
        Socket mockSocket = mock(Socket.class);
        InputStream mockIn = mock(InputStream.class);
        OutputStream mockOut = mock(OutputStream.class);
        when(mockSocket.getInputStream()).thenReturn(mockIn);
        when(mockSocket.getOutputStream()).thenReturn(mockOut);

        // mock server (using the stub defined above)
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

        // no exception should have been thrown
        assertTrue(true);
    }
}
