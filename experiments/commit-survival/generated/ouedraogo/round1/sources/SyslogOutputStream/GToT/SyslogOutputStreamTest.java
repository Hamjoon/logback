package ch.qos.logback.core.net;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import java.io.IOException;
import java.net.*;
import static org.junit.Assert.*;

public class SyslogOutputStreamTest {

    private static final String LOCALHOST = "127.0.0.1";
    private DatagramSocket receiverSocket;
    private int receiverPort;

    @Before
    public void setUp() throws SocketException {
        // bind to an arbitrary free UDP port
        receiverSocket = new DatagramSocket(0);
        receiverSocket.setSoTimeout(2000); // 2 seconds timeout for receive()
        receiverPort = receiverSocket.getLocalPort();
    }

    @After
    public void tearDown() {
        if (receiverSocket != null && !receiverSocket.isClosed()) {
            receiverSocket.close();
        }
    }

    /** Helper to receive a UDP packet and return its payload as a String. */
    private String receivePacket() throws IOException {
        byte[] buf = new byte[2048];
        DatagramPacket packet = new DatagramPacket(buf, buf.length);
        receiverSocket.receive(packet);
        return new String(packet.getData(), packet.getOffset(), packet.getLength(), "UTF-8");
    }

    @Test
    public void testWriteIntAndFlush() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);
        String message = "Hello";
        for (byte b : message.getBytes("UTF-8")) {
            sos.write(b);
        }
        sos.flush();

        String received = receivePacket();
        assertEquals(message, received);
    }

    @Test
    public void testWriteByteArrayWithOffsetAndLen() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);
        byte[] data = "ABCDEFGHIJ".getBytes("UTF-8"); // 10 bytes
        // write "CDE" (offset 2, len 3)
        sos.write(data, 2, 3);
        sos.flush();

        String received = receivePacket();
        assertEquals("CDE", received);
    }

    @Test
    public void testFlushEmptyDoesNotSend() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);
        // No write before flush
        sos.flush();

        // Expect timeout because no packet should be sent
        try {
            receivePacket();
            fail("Expected a timeout because no packet should have been sent.");
        } catch (SocketTimeoutException expected) {
            // success
        }
    }

    @Test
    public void testBaosResetAfterFlush() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);
        sos.write("first".getBytes("UTF-8"));
        sos.flush();

        // first packet received
        assertEquals("first", receivePacket());

        // write second message after reset
        sos.write("second".getBytes("UTF-8"));
        sos.flush();

        // second packet should contain only "second"
        assertEquals("second", receivePacket());
    }

    @Test
    public void testBaosReinitializedWhenExceedingMaxLen() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);
        // Write more than MAX_LEN (1024) bytes
        byte[] large = new byte[1050];
        for (int i = 0; i < large.length; i++) {
            large[i] = (byte) ('A' + (i % 26));
        }
        sos.write(large, 0, large.length);
        sos.flush();

        // Receive the large packet
        String receivedLarge = receivePacket();
        assertEquals(1050, receivedLarge.length());

        // Now write a small message; because the internal buffer was re‑created,
        // only the new message should be sent.
        sos.write("tiny".getBytes("UTF-8"));
        sos.flush();

        String receivedTiny = receivePacket();
        assertEquals("tiny", receivedTiny);
    }

    @Test
    public void testGetPort() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);
        assertEquals(receiverPort, sos.getPort());
    }

    @Test
    public void testGetSendBufferSize() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);
        int size = sos.getSendBufferSize();
        assertTrue("Send buffer size should be positive", size > 0);
    }

    @Test(expected = UnknownHostException.class)
    public void testConstructorInvalidHost() throws Exception {
        new SyslogOutputStream("non.existent.host.invalid", receiverPort);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteByteArrayInvalidParameters() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);
        byte[] data = "abc".getBytes("UTF-8");
        // offset + len exceeds array length
        sos.write(data, 2, 5);
    }

    @Test(expected = NullPointerException.class)
    public void testFlushAfterCloseThrowsNPE() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);
        sos.close();
        // address is null, packet construction should throw NPE
        sos.flush();
    }

    @Test
    public void testCloseClearsResources() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);
        sos.close();
        // After close, internal fields are null; calling write should still work because it uses baos,
        // but flush must not attempt to send (address null). Verify that no packet is sent.
        sos.write("data".getBytes("UTF-8"));
        sos.flush(); // should not throw, but also not send
        try {
            receivePacket();
            fail("No packet should be received after close.");
        } catch (SocketTimeoutException expected) {
            // success – nothing was sent
        }
    }
}
