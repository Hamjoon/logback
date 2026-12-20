package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Test for {@link ServerSocketListener#acceptClient()}.
 */
public class ServerSocketListener_acceptClient_1_STest {

    @Test
    public void testAcceptClient() throws IOException {
        // Mock the low‑level networking objects
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);
        Socket mockSocket = Mockito.mock(Socket.class);
        Mockito.when(mockServerSocket.accept()).thenReturn(mockSocket);

        // A concrete listener that returns a known value from createClient(...)
        class TestListener extends ServerSocketListener<String> {
            TestListener(ServerSocket ss) {
                // ServerSocketListener declares this field as protected
                this.serverSocket = ss;
            }

            @Override
            protected String createClient(Socket socket) {
                // Verify that the socket passed to createClient is the one we mocked
                assertSame("Socket passed to createClient should be the mocked one", mockSocket, socket);
                return "mocked-client";
            }
        }

        TestListener listener = new TestListener(mockServerSocket);

        // Invoke the method under test
        String client = listener.acceptClient();

        // Verify the returned value is the one produced by createClient(...)
        assertEquals("mocked-client", client);

        // Ensure that ServerSocket.accept() was invoked exactly once
        Mockito.verify(mockServerSocket, Mockito.times(1)).accept();
    }
}
