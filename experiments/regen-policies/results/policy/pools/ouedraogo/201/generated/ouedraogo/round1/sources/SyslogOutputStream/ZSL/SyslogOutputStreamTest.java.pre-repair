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
        // bind to any free port
        receiverSocket = new DatagramSocket(0);
        receiverPort = receiverSocket.getLocalPort();
        // small timeout so tests finish quickly
        try {
            receiverSocket.setSoTimeout(2000);
        } catch (SocketException e) {
            // ignore – timeout is optional for these tests
        }
    }

    @After
    public void tearDown() {
        if (receiverSocket != null && !receiverSocket.isClosed()) {
            receiverSocket.close();
        }
    }

    /**
     * Helper that receives a single UDP packet and returns its payload as a String.
     */
    private String receivePacket() throws IOException {
        byte[] buf = new byte[2048];
        DatagramPacket pkt = new DatagramPacket(buf, buf.length);
        receiverSocket.receive(pkt);
        return new String(pkt.getData(), pkt.getOffset(), pkt.getLength(), "UTF-8");
    }

    @Test
    public void testWriteIntAndWriteByteArrayFlushSendsPacket() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);

        // write a single byte via write(int)
        sos.write('X');

        // write a byte array via write(byte[], offset, len)
        byte[] more = "YZ".getBytes("UTF-8");
        sos.write(more, 0, more.length);

        // flush – this should send a packet containing "XYZ"
        sos.flush();

        String received = receivePacket();
        assertEquals("XYZ", received);
    }

    @Test
    public void testFlushWhenBufferEmptyDoesNotSendPacket() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);
        // No write performed
        sos.flush();

        // try to receive – should timeout and throw SocketTimeoutException
        try {
            receivePacket();
            fail("Expected a timeout because no packet should have been sent");
        } catch (SocketTimeoutException expected) {
            // expected outcome
        }
    }

    @Test
    public void testBufferResetWhenExceedingMaxLen() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);

        // Write more than MAX_LEN (1024) bytes
        int oversized = 1050;
        byte[] big = new byte[oversized];
        for (int i = 0; i < oversized; i++) {
            big[i] = 'A';
        }
        sos.write(big, 0, big.length);
        sos.flush();

        // First packet should contain exactly the 1050 'A's
        String first = receivePacket();
        assertEquals(oversized, first.length());
        assertTrue(first.chars().allMatch(ch -> ch == 'A'));

        // Now write a small payload and flush again.
        sos.write('B');
        sos.flush();

        // Second packet must contain ONLY "B"
        String second = receivePacket();
        assertEquals("B", second);
    }

    @Test
    public void testGetPortReturnsConstructorPort() throws Exception {
        int customPort = 5140; // typical syslog port + offset
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, customPort);
        assertEquals(customPort, sos.getPort());
    }

    @Test
    public void testGetSendBufferSizeReturnsPositiveValue() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);
        int size = sos.getSendBufferSize();
        assertTrue("Send buffer size should be positive", size > 0);
    }

    @Test
    public void testCloseNullifiesInternalResources() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);
        // Write something before close to ensure internal state is non‑null
        sos.write('C');
        sos.close();

        // After close, calling flush should result in a NullPointerException because
        // the address field is cleared (used when constructing DatagramPacket)
        try {
            sos.flush();
            fail("Expected NullPointerException after close()");
        } catch (NullPointerException expected) {
            // expected – address was set to null in close()
        }
    }
}
