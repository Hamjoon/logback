package ch.qos.logback.core.net;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.*;

import static org.junit.Assert.*;

public class SyslogOutputStreamTest {

    // -----------------------------------------------------------------------
    // 1. List of public methods (including inherited ones) with signatures
    // -----------------------------------------------------------------------
    // public SyslogOutputStream(String syslogHost, int port) throws UnknownHostException, SocketException
    // public void write(byte[] byteArray, int offset, int len) throws IOException
    // public void write(int b) throws IOException
    // public void flush() throws IOException
    // public void close()
    // public int getPort()
    // -----------------------------------------------------------------------

    private DatagramSocket receiverSocket;
    private int testPort;
    private static final String LOCALHOST = "127.0.0.1";

    @Before
    public void setUp() throws IOException {
        // bind a datagram socket to a free port that will act as the syslog server
        receiverSocket = new DatagramSocket(0);
        testPort = receiverSocket.getLocalPort();
        // use a short timeout so tests do not block forever
        receiverSocket.setSoTimeout(2000);
    }

    @After
    public void tearDown() {
        if (receiverSocket != null && !receiverSocket.isClosed()) {
            receiverSocket.close();
        }
    }

    // -----------------------------------------------------------------------
    // 2. Basic functionality tests
    // -----------------------------------------------------------------------

    @Test
    public void testConstructorValidHostAndPort() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, testPort);
        assertNotNull(sos);
        assertEquals(testPort, sos.getPort());
        sos.close();
    }

    @Test(expected = UnknownHostException.class)
    public void testConstructorInvalidHost() throws Exception {
        new SyslogOutputStream("non.existing.host.example", testPort);
    }

    @Test
    public void testWriteIntAndFlushSendsPacket() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, testPort);
        String message = "Hello Syslog";
        for (char c : message.toCharArray()) {
            sos.write((int) c);
        }
        sos.flush();

        // receive the packet
        byte[] buf = new byte[2048];
        DatagramPacket packet = new DatagramPacket(buf, buf.length);
        receiverSocket.receive(packet);
        String received = new String(packet.getData(), packet.getOffset(), packet.getLength(), "UTF-8");
        assertEquals(message, received);

        sos.close();
    }

    @Test
    public void testWriteByteArrayAndFlushSendsExactSlice() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, testPort);
        byte[] data = "ABCDEFGHIJ".getBytes("UTF-8");
        // write only "CDE"
        sos.write(data, 2, 3);
        sos.flush();

        byte[] buf = new byte[2048];
        DatagramPacket packet = new DatagramPacket(buf, buf.length);
        receiverSocket.receive(packet);
        String received = new String(packet.getData(), packet.getOffset(), packet.getLength(), "UTF-8");
        assertEquals("CDE", received);

        sos.close();
    }

    @Test
    public void testFlushWhenBufferIsEmptyDoesNotSend() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, testPort);
        // nothing written
        sos.flush();

        // try to receive – should timeout
        byte[] buf = new byte[1024];
        DatagramPacket packet = new DatagramPacket(buf, buf.length);
        try {
            receiverSocket.receive(packet);
            fail("Expected timeout because no packet should have been sent");
        } catch (SocketTimeoutException expected) {
            // success
        }

        sos.close();
    }

    @Test
    public void testGetSendBufferSize() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, testPort);
        int size = sos.getSendBufferSize();
        // typical default size is >= 8192, we only assert it's positive
        assertTrue(size > 0);
        sos.close();
    }

    // -----------------------------------------------------------------------
    // 3. Edge‑case and exception handling tests
    // -----------------------------------------------------------------------

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteByteArrayWithInvalidOffset() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, testPort);
        byte[] data = "123".getBytes("UTF-8");
        // offset beyond array length
        sos.write(data, 5, 1);
        sos.close();
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteByteArrayWithInvalidLength() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, testPort);
        byte[] data = "123".getBytes("UTF-8");
        // length extends beyond array
        sos.write(data, 1, 5);
        sos.close();
    }

    @Test
    public void testFlushWithOversizedBufferResetsInternalBuffer() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, testPort);
        // write more than MAX_LEN (1024) bytes
        byte[] large = new byte[1100];
        for (int i = 0; i < large.length; i++) {
            large[i] = (byte) ('A' + (i % 26));
        }
        sos.write(large, 0, large.length);
        sos.flush(); // this will send the packet and then replace the internal baos

        // receive the first (big) packet
        byte[] buf = new byte[2000];
        DatagramPacket packet = new DatagramPacket(buf, buf.length);
        receiverSocket.receive(packet);
        assertEquals(1100, packet.getLength());

        // after flush, the internal baos should have been replaced (size == 0)
        // we use reflection to verify that a new ByteArrayOutputStream instance was created
        Field baosField = SyslogOutputStream.class.getDeclaredField("baos");
        baosField.setAccessible(true);
        ByteArrayOutputStream baosInstance = (ByteArrayOutputStream) baosField.get(sos);
        assertEquals(0, baosInstance.size());

        // write a new small message to ensure stream still works
        String second = "second";
        sos.write(second.getBytes("UTF-8"));
        sos.flush();

        // receive second packet
        packet = new DatagramPacket(buf, buf.length);
        receiverSocket.receive(packet);
        String receivedSecond = new String(packet.getData(), packet.getOffset(), packet.getLength(), "UTF-8");
        assertEquals(second, receivedSecond);

        sos.close();
    }

    @Test(expected = IllegalArgumentException.class)
    public void testFlushCreatesDatagramPacketWithInvalidPort() throws Exception {
        // Use a port number outside the valid range (e.g., -1)
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, -1);
        sos.write("msg".getBytes("UTF-8"));
        // The flush should attempt to create a DatagramPacket with port -1 and throw
        sos.flush();
        sos.close();
    }

    @Test
    public void testCloseNullifiesInternalFields() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, testPort);
        sos.close();

        // Using reflection to check that address and ds are null after close
        Field addressField = SyslogOutputStream.class.getDeclaredField("address");
        addressField.setAccessible(true);
        Object address = addressField.get(sos);
        assertNull(address);

        Field dsField = SyslogOutputStream.class.getDeclaredField("ds");
        dsField.setAccessible(true);
        Object ds = dsField.get(sos);
        assertNull(ds);
    }

    @Test(expected = NullPointerException.class)
    public void testWriteAfterCloseThrowsNPE() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, testPort);
        sos.close();
        // write after close – internal ByteArrayOutputStream is still present,
        // but ds is null; write itself does not use ds, so it succeeds.
        // The NPE will be triggered on flush, not on write.
        sos.write('A');
        sos.flush(); // should throw NPE because ds is null
    }
}
