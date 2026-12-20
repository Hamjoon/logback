package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;

import static org.junit.Assert.*;

/**
 * Tests the {@link RemoteReceiverStreamClient#run()} method.
 * The test forces an {@link IOException} while the client is trying to read from the socket.
 * It then verifies that the client closes the socket and does not forward any events to the
 * {@link RemoteReceiverBase}.
 */
public class RemoteReceiverStreamClient_run_4_STest {

    @Test
    public void testRun() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock a socket and its streams.
        Socket socket = Mockito.mock(Socket.class);
        InputStream input = Mockito.mock(InputStream.class);
        OutputStream output = Mockito.mock(OutputStream.class);

        // The client obtains the streams from the socket.
        Mockito.when(socket.getInputStream()).thenReturn(input);
        Mockito.when(socket.getOutputStream()).thenReturn(output);

        // Force an IOException on any read attempt – this will make the run()
        // method exit quickly.
        Mockito.when(input.read(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt()))
               .thenThrow(new IOException("forced read failure"));
        Mockito.when(input.read()).thenThrow(new IOException("forced read failure"));

        // Mock the receiver – we expect it never to receive an event.
        RemoteReceiverBase receiver = Mockito.mock(RemoteReceiverBase.class);

        // Create the client under test.
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient(socket, receiver);

        // ----- Act -----------------------------------------------------------
        client.run(); // should terminate after the forced IOException

        // ----- Assert --------------------------------------------------------
        // Verify that the socket was closed exactly once.
        Mockito.verify(socket, Mockito.times(1)).close();

        // Verify that no interaction with the receiver occurred.
        Mockito.verifyNoInteractions(receiver);
    }
}
