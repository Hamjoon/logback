package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.IOException;
import java.net.*;

public class SyslogOutputStreamTest {

    /**
     * Helper method that creates a pair of sockets:
     * - a receiving DatagramSocket bound to a free port on localhost,
     * - a SyslogOutputStream that sends to that same port.
     *
     * The receiving socket is returned so the test can call receive().
     */
    private static class SocketPair {
        final DatagramSocket receiver;
        final SyslogOutputStream syslogOut;

        SocketPair(DatagramSocket receiver, SyslogOutputStream syslogOut) {
            this.receiver = receiver;
            this.syslogOut = syslogOut;
        }
    }

    private SocketPair createSocketPair() throws IOException {
        // Bind a receiver to an OS‑chosen free port on the loop‑back interface
        DatagramSocket receiver = new DatagramSocket(0, InetAddress.getByName("127.0.0.1"));
        int port = receiver.getLocalPort();

        // Create the SyslogOutputStream that will send to the same host/port
        SyslogOutputStream syslogOut = new SyslogOutputStream("127.0.0.1", port);
        return new SocketPair(receiver, syslogOut);
    }

    @Test
    public void testWriteAndFlushSimpleMessage() throws Exception {
        SocketPair pair = createSocketPair();
        try (DatagramSocket receiver = pair.receiver;
             SyslogOutputStream out = pair.syslogOut) {

            String msg = "Hello Syslog";
            out.write(msg.getBytes("UTF-8"));
            out.flush();

            // receive the packet
            byte[] buf = new byte[2048];
            DatagramPacket packet = new DatagramPacket(buf, buf.length);
            receiver.setSoTimeout(2000);
            receiver.receive(packet);

            String received = new String(packet.getData(), packet.getOffset(), packet.getLength(), "UTF-8");
            assertEquals("The payload sent must be received unchanged", msg, received);
        }
    }

    @Test
    public void testWriteWithOffsetAndLength() throws Exception {
        SocketPair pair = createSocketPair();
        try (DatagramSocket receiver = pair.receiver;
             SyslogOutputStream out = pair.syslogOut) {

            byte[] data = "ABCDEFGHIJ".getBytes("UTF-8"); // 10 bytes
            // Write only the middle 4 bytes: "DEF"
            out.write(data, 3, 3);
            out.flush();

            byte[] buf = new byte[64];
            DatagramPacket packet = new DatagramPacket(buf, buf.length);
            receiver.setSoTimeout(2000);
            receiver.receive(packet);

            String received = new String(packet.getData(), packet.getOffset(), packet.getLength(), "UTF-8");
            assertEquals("DEF", received);
        }
    }

    @Test
    public void testWriteIntWritesSingleByte() throws Exception {
        SocketPair pair = createSocketPair();
        try (DatagramSocket receiver = pair.receiver;
             SyslogOutputStream out = pair.syslogOut) {

            out.write('X'); // single byte
            out.flush();

            byte[] buf = new byte[64];
            DatagramPacket packet = new DatagramPacket(buf, buf.length);
            receiver.setSoTimeout(2000);
            receiver.receive(packet);

            assertEquals(1, packet.getLength());
            assertEquals('X', packet.getData()[packet.getOffset()]);
        }
    }

    @Test
    public void testFlushWithEmptyBufferDoesNotSend() throws Exception {
        SocketPair pair = createSocketPair();
        try (DatagramSocket receiver = pair.receiver;
             SyslogOutputStream out = pair.syslogOut) {

            // No write performed
            out.flush();

            // Set a short timeout and ensure no packet arrives
            receiver.setSoTimeout(500);
            byte[] buf = new byte[64];
            DatagramPacket packet = new DatagramPacket(buf, buf.length);
            try {
                receiver.receive(packet);
                fail("No packet should have been received when flushing an empty buffer");
            } catch (SocketTimeoutException expected) {
                // Expected path – nothing was sent.
            }
        }
    }

    @Test
    public void testBufferResetAfterFlush() throws Exception {
        SocketPair pair = createSocketPair();
        try (DatagramSocket receiver = pair.receiver;
             SyslogOutputStream out = pair.syslogOut) {

            out.write("first".getBytes("UTF-8"));
            out.flush();

            // receive first packet
            byte[] buf = new byte[256];
            DatagramPacket packet = new DatagramPacket(buf, buf.length);
            receiver.setSoTimeout(2000);
            receiver.receive(packet);
            String first = new String(packet.getData(), packet.getOffset(), packet.getLength(), "UTF-8");
            assertEquals("first", first);

            // Write a second, different message
            out.write("second".getBytes("UTF-8"));
            out.flush();

            // receive second packet
            packet = new DatagramPacket(buf, buf.length);
            receiver.receive(packet);
            String second = new String(packet.getData(), packet.getOffset(), packet.getLength(), "UTF-8");
            assertEquals("second", second);
        }
    }

    @Test
    public void testLargeMessageTriggersNewBuffer() throws Exception {
        SocketPair pair = createSocketPair();
        try (DatagramSocket receiver = pair.receiver;
             SyslogOutputStream out = pair.syslogOut) {

            // Build a payload larger than MAX_LEN (1024)
            byte[] large = new byte[1500];
            for (int i = 0; i < large.length; i++) {
                large[i] = (byte) ('A' + (i % 26));
            }
            out.write(large);
            out.flush();

            // Receive the large packet
            byte[] buf = new byte[2000];
            DatagramPacket packet = new DatagramPacket(buf, buf.length);
            receiver.setSoTimeout(2000);
            receiver.receive(packet);
            assertEquals(1500, packet.getLength());

            // Now send a small message and ensure it does NOT contain residual data
            out.write("tiny".getBytes("UTF-8"));
            out.flush();

            packet = new DatagramPacket(buf, buf.length);
            receiver.receive(packet);
            String tiny = new String(packet.getData(), packet.getOffset(), packet.getLength(), "UTF-8");
            assertEquals("tiny", tiny);
        }
    }

    @Test
    public void testGetPortReturnsConfiguredPort() throws Exception {
        DatagramSocket dummyReceiver = new DatagramSocket(0, InetAddress.getByName("127.0.0.1"));
        int usedPort = dummyReceiver.getLocalPort();
        dummyReceiver.close();

        SyslogOutputStream out = new SyslogOutputStream("127.0.0.1", usedPort);
        try {
            assertEquals("getPort() must return the constructor supplied port", usedPort, out.getPort());
        } finally {
            out.close();
        }
    }

    @Test
    public void testGetSendBufferSizeIsPositive() throws Exception {
        SocketPair pair = createSocketPair();
        try (SyslogOutputStream out = pair.syslogOut) {
            int size = out.getSendBufferSize();
            assertThat("Send buffer size should be a positive integer", size, greaterThan(0));
        }
    }

    @Test(expected = NullPointerException.class)
    public void testCloseNullifiesSocketAndAddress() throws Exception {
        SocketPair pair = createSocketPair();
        SyslogOutputStream out = pair.syslogOut;
        out.close();

        // After close, a flush should attempt to create a DatagramPacket with a null address
        // and therefore throw NullPointerException.
        out.flush();
    }
}
