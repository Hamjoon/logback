package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.RemoteReceiverStreamClient;
import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.Socket;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests the {@link RemoteReceiverStreamClient#run()} method.
 * The test forces an {@link IOException} when the client tries to obtain the
 * input stream from the socket and then verifies that the socket is closed
 * in the {@code finally} block.
 */
public class RemoteReceiverStreamClient_run_4_SDTest {

    /**
     * Minimal stub of {@code RemoteReceiverBase}. The real Logback class is not
     * available in the test class‑path, so we provide just enough of its API for
     * the {@link RemoteReceiverStreamClient} constructor and the test to compile.
     */
    static class RemoteReceiverBase {
        /** Called by {@link RemoteReceiverStreamClient} when an object is received. */
        public void receive(Object obj) {
            // no‑op – the test never reaches this point
        }
    }

    @Test
    public void testRun() throws Exception {
        // Arrange ------------------------------------------------------------
        // Mock a socket that throws IOException on getInputStream()
        Socket mockSocket = mock(Socket.class);
        when(mockSocket.getInputStream()).thenThrow(new IOException("forced I/O error"));
        // getOutputStream() is not expected to be called, but stub it anyway
        when(mockSocket.getOutputStream()).thenReturn(Mockito.mock(java.io.OutputStream.class));

        // Mock a RemoteReceiverBase – it will never be used because the
        // exception occurs before any data is read.
        RemoteReceiverBase mockReceiver = mock(RemoteReceiverBase.class);

        // Create the client under test
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient(mockSocket, mockReceiver);

        // Act ----------------------------------------------------------------
        client.run();

        // Assert -------------------------------------------------------------
        // Verify that the socket was closed despite the exception.
        verify(mockSocket, times(1)).close();

        // Verify that the receiver never received any object.
        verifyNoInteractions(mockReceiver);
    }
}
