package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@link SyslogOutputStream#write(byte[], int, int)} method.
 * The test verifies that the method forwards exactly the requested slice
 * of the supplied byte array to the underlying socket output stream.
 *
 * The original test tried to use a constructor that does not exist.
 * This version creates a real {@link ServerSocket} listening on a free
 * port, captures the bytes written by {@link SyslogOutputStream}, and
 * then asserts that only the expected slice was transmitted.
 */
public class SyslogOutputStream_write_1_STest {

    @Test
    public void testWrite() throws Exception {
        // ------------------------------------------------------------
        // Arrange: data to be written and the expected slice
        // ------------------------------------------------------------
        byte[] source = "HelloWorld".getBytes(StandardCharsets.UTF_8);
        int offset = 2;               // start at 'l' (0‑based)
        int len = 5;                  // "lloWo"
        byte[] expected = new byte[len];
        System.arraycopy(source, offset, expected, 0, len);

        // ------------------------------------------------------------
        // Arrange: a ServerSocket that records everything it receives
        // ------------------------------------------------------------
        try (ServerSocket server = new ServerSocket(0)) { // 0 → any free port
            int port = server.getLocalPort();

            ByteArrayOutputStream received = new ByteArrayOutputStream();

            Thread serverThread = new Thread(() -> {
                try (Socket socket = server.accept()) {
                    InputStream in = socket.getInputStream();
                    byte[] buf = new byte[1024];
                    int read;
                    while ((read = in.read(buf)) != -1) {
                        received.write(buf, 0, read);
                    }
                } catch (IOException ignored) {
                    // In a test environment we simply ignore any I/O errors
                }
            });
            serverThread.start();

            // ------------------------------------------------------------
            // Act: create the SyslogOutputStream and write the slice
            // ------------------------------------------------------------
            SyslogOutputStream syslogOut = new SyslogOutputStream("127.0.0.1", port);
            syslogOut.write(source, offset, len);
            syslogOut.flush();   // ensure data is sent
            syslogOut.close();   // close to let the server thread finish reading

            // ------------------------------------------------------------
            // Wait for the server side to finish processing
            // ------------------------------------------------------------
            serverThread.join(2000); // generous timeout for CI environments

            // ------------------------------------------------------------
            // Assert: the server received exactly the expected bytes
            // ------------------------------------------------------------
            byte[] actual = received.toByteArray();
            assertArrayEquals(
                    "The bytes written to the socket do not match the expected slice",
                    expected,
                    actual
            );
        }
    }
}
