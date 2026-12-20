package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.mockito.InOrder;

import java.io.EOFException;
import java.io.InputStream;
import java.net.Socket;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests the {@link RemoteReceiverStreamClient#run()} method.
 * The test supplies a socket whose input stream immediately throws {@link EOFException},
 * which should cause the client to terminate gracefully and close the socket.
 */
public class RemoteReceiverStreamClient_run_4_SDTest {

    @Test
    public void testRun() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Mock the RemoteReceiver – no events are expected.
        RemoteReceiver mockReceiver = mock(RemoteReceiver.class);

        // Mock a Socket whose InputStream throws EOFException on the first read.
        Socket mockSocket = mock(Socket.class);
        InputStream eofInput = new InputStream() {
            @Override
            public int read() throws EOFException {
                throw new EOFException("simulated end of stream");
            }
        };
        when(mockSocket.getInputStream()).thenReturn(eofInput);

        // Create the client under test.
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient(mockSocket, mockReceiver);

        // ----- act -----------------------------------------------------------
        client.run(); // should return without propagating the EOFException

        // ----- assert --------------------------------------------------------
        // Verify that the socket was closed (CloseUtil.closeQuietly delegates to close()).
        InOrder inOrder = inOrder(mockSocket);
        inOrder.verify(mockSocket).getInputStream(); // first we obtain the stream
        inOrder.verify(mockSocket).close();          // then we close it in finally

        // No events should have been delivered to the receiver.
        verifyNoInteractions(mockReceiver);
    }
}
