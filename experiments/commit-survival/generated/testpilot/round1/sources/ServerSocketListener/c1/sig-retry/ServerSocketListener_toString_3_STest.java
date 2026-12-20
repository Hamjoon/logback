package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Test for {@link ServerSocketListener#toString()}.
 */
public class ServerSocketListener_toString_3_STest {

    @Test
    public void testToString() throws Exception {
        // Create a real ServerSocket on an arbitrary free port.
        ServerSocket serverSocket = new ServerSocket(0);
        try {
            int port = serverSocket.getLocalPort();
            String threadName = "testThread";

            // Construct the listener using an anonymous concrete subclass,
            // because ServerSocketListener is abstract.
            ServerSocketListener listener = new ServerSocketListener(serverSocket, threadName) {
                @Override
                protected void acceptConnection(Socket socket) {
                    // No‑op implementation for the purpose of the test.
                }
            };

            // Invoke toString and verify its content.
            String result = listener.toString();

            assertNotNull("toString() must not return null", result);
            assertThat("toString() should contain class name and key fields",
                    result,
                    Matchers.allOf(
                            Matchers.containsString("ServerSocketListener"),
                            Matchers.containsString("port=" + port),
                            Matchers.containsString("threadName=" + threadName)
                    ));
        } finally {
            // Ensure the socket is closed even if the test fails.
            CloseUtil.closeQuietly(serverSocket);
        }
    }
}
