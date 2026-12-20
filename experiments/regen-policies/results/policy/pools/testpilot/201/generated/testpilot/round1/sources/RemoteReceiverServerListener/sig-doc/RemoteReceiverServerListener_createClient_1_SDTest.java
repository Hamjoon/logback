package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.RemoteReceiverServerListener;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.net.Socket;

/**
 * Tests the protected {@code createClient(String,Socket)} method of
 * {@link RemoteReceiverServerListener}.
 *
 * The method is exercised via a concrete instance of the listener; the
 * protected method is therefore accessible. A mocked {@link Socket} supplies
 * deterministic input and output streams so that no real network activity is
 * performed.
 */
public class RemoteReceiverServerListener_createClient_1_SDTest {

    @Test
    public void testCreateClient() throws Exception {
        // ------------------------------------------------------------
        // Arrange – a mock socket that returns simple in/out streams
        // ------------------------------------------------------------
        Socket mockSocket = Mockito.mock(Socket.class);
        ByteArrayInputStream dummyIn = new ByteArrayInputStream(new byte[0]);
        ByteArrayOutputStream dummyOut = new ByteArrayOutputStream();

        Mockito.when(mockSocket.getInputStream()).thenReturn(dummyIn);
        Mockito.when(mockSocket.getOutputStream()).thenReturn(dummyOut);

        // ------------------------------------------------------------
        // Act – invoke the protected method on a real listener instance
        // ------------------------------------------------------------
        RemoteReceiverServerListener listener = new RemoteReceiverServerListener();
        RemoteReceiverServerListener.RemoteReceiverClient client =
                listener.createClient("testClient", mockSocket);

        // ------------------------------------------------------------
        // Assert – basic contract checks
        // ------------------------------------------------------------
        assertNotNull("createClient must not return null", client);
        // The client is a Thread; its name is set to contain the supplied id.
        assertThat("Thread name should contain the client id",
                client.getName(), Matchers.containsString("testClient"));
        // Verify that the listener indeed asked the socket for its streams.
        Mockito.verify(mockSocket).getInputStream();
        Mockito.verify(mockSocket).getOutputStream();

        // ------------------------------------------------------------
        // Clean‑up – stop the client thread to avoid stray background threads
        // ------------------------------------------------------------
        client.interrupt();   // safe termination for the test
    }
}
