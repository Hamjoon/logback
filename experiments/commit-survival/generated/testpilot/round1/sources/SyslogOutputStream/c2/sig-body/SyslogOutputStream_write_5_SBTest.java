package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Tests the {@code write(int)} method of {@link SyslogOutputStream}.
 * The test creates a real socket connection to a local {@link ServerSocket}
 * so that the constructor succeeds, then inspects the private {@code baos}
 * field to verify that the byte is correctly written.
 */
public class SyslogOutputStream_write_5_SBTest {

    @Test
    public void testWrite() throws Exception {
        // Set up a dummy server to accept the connection made by SyslogOutputStream.
        ServerSocket server = new ServerSocket(0); // 0 = any free port
        int port = server.getLocalPort();

        Thread acceptThread = new Thread(() -> {
            try (Socket ignored = server.accept()) {
                // Keep the connection open briefly; the test does not need to read/write.
                Thread.sleep(500);
            } catch (Exception e) {
                // Ignored – the test will fail elsewhere if a problem occurs.
            }
        });
        acceptThread.start();

        // Create the SyslogOutputStream – it will connect to the dummy server.
        SyslogOutputStream sos = new SyslogOutputStream("127.0.0.1", port);

        // Access the private ByteArrayOutputStream (baos) via reflection.
        Field baosField = SyslogOutputStream.class.getDeclaredField("baos");
        baosField.setAccessible(true);
        ByteArrayOutputStream baos = (ByteArrayOutputStream) baosField.get(sos);

        // Verify the buffer is initially empty.
        assertEquals("Baos should start empty", 0, baos.size());

        // Write a single byte and verify it appears in the buffer.
        int testByte = 0x41; // ASCII 'A'
        sos.write(testByte);

        byte[] written = baos.toByteArray();
        assertEquals("Exactly one byte should have been written", 1, written.length);
        assertEquals("The written byte should match the input", (byte) testByte, written[0]);

        // Clean up resources.
        sos.close();
        server.close();
        acceptThread.join();
    }
}
