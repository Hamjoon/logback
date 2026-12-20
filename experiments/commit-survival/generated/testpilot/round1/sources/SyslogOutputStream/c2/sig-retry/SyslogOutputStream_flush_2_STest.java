package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@link SyslogOutputStream#flush()} method.
 * The test creates a real UDP socket that receives the datagram sent by
 * {@code SyslogOutputStream}. After writing data and invoking {@code flush()},
 * the test verifies that the exact bytes are received.
 */
public class SyslogOutputStream_flush_2_STest {

    @Test
    public void testFlush() throws Exception {
        // Set up a UDP socket that will act as the syslog server.
        DatagramSocket receiver = new DatagramSocket(0); // bind to any free port
        receiver.setSoTimeout(2000); // 2‑second timeout for the test
        int receiverPort = receiver.getLocalPort();

        // Create the SyslogOutputStream that will send to the receiver.
        // SyslogOutputStream expects a host name (String), not an InetAddress.
        SyslogOutputStream syslogOut = new SyslogOutputStream(
                "127.0.0.1", receiverPort);

        try {
            // Write a known payload.
            String payload = "logback-test-message";
            syslogOut.write(payload.getBytes(StandardCharsets.UTF_8));

            // Flush forces the datagram to be sent.
            syslogOut.flush();

            // Receive the datagram on the other side.
            byte[] buf = new byte[1024];
            DatagramPacket packet = new DatagramPacket(buf, buf.length);
            receiver.receive(packet); // will throw SocketTimeoutException if nothing arrives

            // Extract the received data.
            String received = new String(
                    packet.getData(),
                    packet.getOffset(),
                    packet.getLength(),
                    StandardCharsets.UTF_8);

            // Verify that the received payload matches what was written.
            assertEquals("The payload received via UDP must match the written data",
                    payload, received);
        } finally {
            // Clean up resources.
            syslogOut.close();
            receiver.close();
        }
    }
}
