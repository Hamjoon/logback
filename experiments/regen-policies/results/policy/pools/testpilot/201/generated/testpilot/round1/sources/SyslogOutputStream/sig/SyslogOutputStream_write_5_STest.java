package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.ServerSocket;
import java.net.Socket;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@code write(int)} method of {@link SyslogOutputStream}.
 * <p>
 * The test starts a local TCP server, creates a {@code SyslogOutputStream}
 * that connects to this server, writes a few bytes (including a newline)
 * using the {@code write(int)} method and finally verifies that the exact
 * byte sequence is received on the server side.
 * </p>
 */
public class SyslogOutputStream_write_5_STest {

    @Test
    public void testWrite() throws Exception {
        // 1. Set up a simple TCP server that records everything it receives.
        ServerSocket serverSocket = new ServerSocket(0); // 0 = any free port
        final ByteArrayOutputStream received = new ByteArrayOutputStream();

        Thread serverThread = new Thread(() -> {
            try (Socket client = serverSocket.accept();
                 InputStream in = client.getInputStream()) {
                int b;
                while ((b = in.read()) != -1) {
                    received.write(b);
                }
            } catch (IOException ignored) {
                // Ignored for test – any exception here just means the client closed early.
            }
        });
        serverThread.start();

        // 2. Create the SyslogOutputStream that will connect to the server.
        //    Parameters: host, port, facility (any valid int), suffixPattern (null), useTcp = true.
        SyslogOutputStream syslog = new SyslogOutputStream(
                "127.0.0.1",
                serverSocket.getLocalPort(),
                1,          // facility – not relevant for this test
                null,       // suffixPattern – not used here
                true        // useTcp – we want a plain TCP socket
        );

        // 3. Write bytes one‑by‑one using the method under test.
        syslog.write('H');
        syslog.write('i');
        syslog.write('\n');   // newline is part of the payload
        syslog.close();       // close to terminate the server‑side read loop

        // 4. Wait for the server thread to finish reading.
        serverThread.join(2000);

        // 5. Verify that the exact sequence was transmitted.
        assertEquals("Hi\n", received.toString("UTF-8"));
    }
}
