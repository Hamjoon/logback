package ch.qos.logback.core.net;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.*;

import static org.junit.Assert.*;

public class SyslogOutputStreamTest {

    private static final String LOCALHOST = "127.0.0.1";

    private DatagramSocket receiverSocket;
    private int testPort;

    @Before
    public void setUp() throws Exception {
        receiverSocket = new DatagramSocket(0, InetAddress.getByName(LOCALHOST));
        testPort = receiverSocket.getLocalPort();
        // small timeout so that tests that expect no packet finish quickly
        receiverSocket.setSoTimeout(200);
    }

    @After
    public void tearDown() {
        if (receiverSocket != null && !receiverSocket.isClosed()) {
            receiverSocket.close();
        }
    }

    /**
     * Helper that receives a single UDP packet from the receiver socket.
     * Returns the payload as a byte array, or null if a timeout occurs.
     */
    private byte[] receivePacket() {
        try {
            byte[] buf = new byte[2048];
            DatagramPacket packet = new DatagramPacket(buf, buf.length);
            receiverSocket.receive(packet);
            byte[] data = new byte[packet.getLength()];
            System.arraycopy(packet.getData(), packet.getOffset(), data, 0, packet.getLength());
            return data;
        } catch (SocketTimeoutException e) {
            return null;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testWriteIntAndFlushSendsExactBytes() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, testPort);
        String message = "Hello Syslog";
        for (byte b : message.getBytes("UTF-8")) {
            sos.write(b);
        }
        sos.flush();

        byte[] received = receivePacket();
        assertNotNull("Expected a packet to be received", received);
        assertEquals(message, new String(received, "UTF-8"));
    }

    @Test
    public void testWriteByteArrayWithOffsetAndLength() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, testPort);
        byte[] data = "ABCDEFGHIJ".getBytes("UTF-8"); // 10 bytes
        // write bytes 2..6 ("CDEFG")
        sos.write(data, 2, 5);
        sos.flush();

        byte[] received = receivePacket();
        assertNotNull("Expected a packet", received);
        assertEquals("CDEFG", new String(received, "UTF-8"));
    }

    @Test
    public void testFlushWithEmptyBufferDoesNotSend() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, testPort);
        // No write before flush
        sos.flush();

        byte[] received = receivePacket();
        assertNull("No packet should be received when flushing an empty buffer", received);
    }

    @Test
    public void testBufferResetAfterFlushWhenSizeBelowMaxLen() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, testPort);
        sos.write("first".getBytes("UTF-8"));
        sos.flush();

        byte[] first = receivePacket();
        assertNotNull(first);
        assertEquals("first", new String(first, "UTF-8"));

        // After a normal flush, the internal buffer should be reset (not discarded)
        sos.write("second".getBytes("UTF-8"));
        sos.flush();

        byte[] second = receivePacket();
        assertNotNull(second);
        assertEquals("second", new String(second, "UTF-8"));
    }

    @Test
    public void testBufferDiscardWhenExceedingMaxLen() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, testPort);

        // Write more than MAX_LEN (1024) bytes
        byte[] large = new byte[1500];
        for (int i = 0; i < large.length; i++) {
            large[i] = 'x';
        }
        sos.write(large);
        sos.flush();

        byte[] firstPacket = receivePacket();
        assertNotNull(firstPacket);
        assertEquals(1500, firstPacket.length);

        // Use reflection to capture the internal ByteArrayOutputStream instance after the large flush
        Field baosField = SyslogOutputStream.class.getDeclaredField("baos");
        baosField.setAccessible(true);
        Object baosAfterLargeFlush = baosField.get(sos);

        // Write a small message after the large one
        sos.write("tiny".getBytes("UTF-8"));
        sos.flush();

        byte[] secondPacket = receivePacket();
        assertNotNull(secondPacket);
        assertEquals("tiny", new String(secondPacket, "UTF-8"));

        // Verify that the internal baos instance after the large flush is NOT the same as the one after the small flush
        Object baosAfterSmallFlush = baosField.get(sos);
        assertNotSame("ByteArrayOutputStream should have been discarded and recreated after exceeding MAX_LEN",
                baosAfterLargeFlush, baosAfterSmallFlush);
    }

    @Test
    public void testGetPortReturnsConfiguredPort() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, testPort);
        assertEquals(testPort, sos.getPort());
    }

    @Test
    public void testGetSendBufferSizeReturnsPositiveValue() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, testPort);
        int size = sos.getSendBufferSize();
        assertTrue("Send buffer size should be positive", size > 0);
    }

    @Test
    public void testCloseNullifiesInternalFields() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, testPort);
        sos.close();

        // Use reflection to verify that private fields are set to null
        Field addressField = SyslogOutputStream.class.getDeclaredField("address");
        Field dsField = SyslogOutputStream.class.getDeclaredField("ds");
        addressField.setAccessible(true);
        dsField.setAccessible(true);

        assertNull("address field should be null after close()", addressField.get(sos));
        assertNull("ds field should be null after close()", dsField.get(sos));
    }
}
