package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketTimeoutException;

/**
 * Tests for {@link SyslogOutputStream#write(int)}.
 */
public class SyslogOutputStream_write_5_STest {

    @Test
    public void testWrite() throws IOException {
        // Set up a UDP socket that will act as a fake syslog server.
        DatagramSocket server = new DatagramSocket(0); // bind to any free port
        server.setSoTimeout(200); // short timeout for the "no‑data‑yet" check
        int port = server.getLocalPort();

        // Create the SyslogOutputStream that will send to the fake server.
        // The current SyslogOutputStream implementation only provides a two‑argument
        // constructor (host, port). The default facility, prefix and other options
        // are set internally, which is sufficient for this test.
        SyslogOutputStream out = new SyslogOutputStream("127.0.0.1", port);

        try {
            // Write a few bytes without a terminating newline.
            out.write('t');
            out.write('e');
            out.write('s');
            out.write('t');

            // At this point nothing should have been sent yet.
            try {
                byte[] buf = new byte[1024];
                DatagramPacket pkt = new DatagramPacket(buf, buf.length);
                server.receive(pkt); // should time‑out
                fail("Expected a SocketTimeoutException because no packet should have been sent yet");
            } catch (SocketTimeoutException ignored) {
                // Expected – the stream buffers until a newline is written.
            }

            // Write the newline that triggers the send.
            out.write('\n');

            // Now a packet should be available.
            byte[] buf = new byte[1024];
            DatagramPacket pkt = new DatagramPacket(buf, buf.length);
            server.receive(pkt); // will block until the packet arrives or timeout

            String received = new String(pkt.getData(), 0, pkt.getLength(), "UTF-8");
            // The syslog message should contain the characters we wrote.
            assertThat(received, Matchers.containsString("test"));
        } finally {
            // Clean up resources.
            out.close();
            server.close();
        }
    }
}
