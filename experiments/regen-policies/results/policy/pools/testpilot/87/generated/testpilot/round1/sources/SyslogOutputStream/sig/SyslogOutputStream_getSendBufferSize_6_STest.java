package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.net.ServerSocket;
import java.net.Socket;

/**
 * Tests for {@link SyslogOutputStream#getSendBufferSize()}.
 */
public class SyslogOutputStream_getSendBufferSize_6_STest {

    @Test
    public void testGetSendBufferSize() throws Exception {
        // Set up a dummy server that simply accepts one connection.
        ServerSocket server = new ServerSocket(0); // 0 => any free port
        int port = server.getLocalPort();

        Thread acceptThread = new Thread(() -> {
            try (Socket ignored = server.accept()) {
                // keep the connection alive briefly so the client can query the socket
                Thread.sleep(200);
            } catch (Exception e) {
                // test failure will be reported by the main thread; ignore here
            }
        });
        acceptThread.start();

        // Create the SyslogOutputStream that connects to the dummy server.
        SyslogOutputStream out = new SyslogOutputStream("127.0.0.1", port);
        try {
            // The underlying socket should be connected; its send buffer size must be > 0.
            int sendBufferSize = out.getSendBufferSize();
            assertThat("Send buffer size should be a positive integer",
                    sendBufferSize, Matchers.greaterThan(0));
        } finally {
            // Clean up resources.
            out.close();
            server.close();
            acceptThread.join();
        }
    }
}
