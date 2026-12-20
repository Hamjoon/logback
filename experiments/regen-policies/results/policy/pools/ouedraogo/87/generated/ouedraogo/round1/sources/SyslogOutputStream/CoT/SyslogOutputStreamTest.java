package ch.qos.logback.core.net;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.IOException;
import java.net.*;

public class SyslogOutputStreamTest {

    private DatagramSocket receiver;
    private int port;

    @Before
    public void setUp() throws Exception {
        // bind a receiver socket to a free port
        receiver = new DatagramSocket(0);
        receiver.setSoTimeout(1000);
        port = receiver.getLocalPort();
    }

    @After
    public void tearDown() throws Exception {
        if (receiver != null && !receiver.isClosed()) {
            receiver.close();
        }
    }

    /**
     * Public methods of SyslogOutputStream
     */
    // SyslogOutputStream(String syslogHost, int port) throws UnknownHostException, SocketException
    // void write(byte[] byteArray, int offset, int len) throws IOException
    // void write(int b) throws IOException
    // void flush() throws IOException
    // void close()
    // int getPort()
    // int getSendBufferSize() throws SocketException   (package‑private)

    @Test
    public void testWriteAndFlushSendsPacket() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream("127.0.0.1", port);
        String msg = "Hello Syslog";
        sos.write(msg.getBytes("UTF-8"));
        sos.flush();

        byte[] buf = new byte[1024];
        DatagramPacket packet = new DatagramPacket(buf, buf.length);
        receiver.receive(packet); // should not timeout

        String received = new String(packet.getData(), packet.getOffset(),
                packet.getLength(), "UTF-8");
        assertEquals(msg, received);
        sos.close();
    }

    @Test
    public void testFlushEmptyDoesNotSend() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream("127.0.0.1", port);
        // no write
        sos.flush();

        byte[] buf = new byte[256];
        DatagramPacket packet = new DatagramPacket(buf, buf.length);
        try {
            receiver.receive(packet);
            fail("Expected SocketTimeoutException because no packet should be sent");
        } catch (SocketTimeoutException e) {
            // expected – no packet was sent
        }
        sos.close();
    }

    @Test
    public void testWriteByteArrayWithOffsetAndLength() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream("127.0.0.1", port);
        byte[] data = "ABCDEFGHIJ".getBytes("UTF-8"); // 10 bytes
        // write only "CDE"
        sos.write(data, 2, 3);
        sos.flush();

        byte[] buf = new byte[256];
        DatagramPacket packet = new DatagramPacket(buf, buf.length);
        receiver.receive(packet);
        String received = new String(packet.getData(), packet.getOffset(),
                packet.getLength(), "UTF-8");
        assertEquals("CDE", received);
        sos.close();
    }

    @Test
    public void testWriteIntWritesSingleByte() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream("127.0.0.1", port);
        sos.write('Z'); // writes the low‑order byte of the int
        sos.flush();

        byte[] buf = new byte[10];
        DatagramPacket packet = new DatagramPacket(buf, buf.length);
        receiver.receive(packet);
        String received = new String(packet.getData(), packet.getOffset(),
                packet.getLength(), "UTF-8");
        assertEquals("Z", received);
        sos.close();
    }

    @Test
    public void testGetPort() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream("127.0.0.1", port);
        assertEquals(port, sos.getPort());
        sos.close();
    }

    @Test
    public void testGetSendBufferSize() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream("127.0.0.1", port);
        int size = sos.getSendBufferSize();
        assertTrue("Send buffer size should be positive", size > 0);
        sos.close();
    }

    @Test
    public void testCloseNullifiesFields() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream("127.0.0.1", port);
        sos.close();

        // Use reflection to verify private fields are null
        java.lang.reflect.Field addressField = SyslogOutputStream.class.getDeclaredField("address");
        addressField.setAccessible(true);
        java.lang.reflect.Field dsField = SyslogOutputStream.class.getDeclaredField("ds");
        dsField.setAccessible(true);

        assertNull(addressField.get(sos));
        assertNull(dsField.get(sos));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteByteArrayInvalidOffsetThrows() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream("127.0.0.1", port);
        byte[] data = "abc".getBytes("UTF-8");
        // offset beyond array length -> should throw
        sos.write(data, 5, 1);
    }

    @Test(expected = UnknownHostException.class)
    public void testConstructorInvalidHostThrows() throws Exception {
        new SyslogOutputStream("nonexistent.host.invalid", port);
    }

    @Test(expected = NullPointerException.class)
    public void testFlushAfterCloseThrowsNPE() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream("127.0.0.1", port);
        sos.close();
        // after close, address is null -> constructing DatagramPacket will NPE
        sos.flush();
    }

    @Test
    public void testBufferResetAfterFlush() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream("127.0.0.1", port);
        // write > MAX_LEN bytes to trigger buffer recreation after flush
        byte[] large = new byte[2000];
        java.util.Arrays.fill(large, (byte) 'A');
        sos.write(large);
        sos.flush(); // first packet with 2000 'A's

        // receive first packet
        byte[] buf1 = new byte[2100];
        DatagramPacket pkt1 = new DatagramPacket(buf1, buf1.length);
        receiver.receive(pkt1);
        assertEquals(2000, pkt1.getLength());

        // write a new small message
        String second = "B";
        sos.write(second.getBytes("UTF-8"));
        sos.flush();

        // receive second packet
        byte[] buf2 = new byte[256];
        DatagramPacket pkt2 = new DatagramPacket(buf2, buf2.length);
        receiver.receive(pkt2);
        String receivedSecond = new String(pkt2.getData(), pkt2.getOffset(),
                pkt2.getLength(), "UTF-8");
        assertEquals(second, receivedSecond);
        sos.close();
    }
}
