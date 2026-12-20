package ch.qos.logback.core.net;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.IOException;
import java.net.*;

public class SyslogOutputStreamTest {

    private static final int TEST_TIMEOUT_MS = 2000;
    private DatagramSocket receiverSocket;
    private int receiverPort;

    @Before
    public void setUp() throws SocketException {
        // bind to an available port (port 0) and remember the assigned port
        receiverSocket = new DatagramSocket(0);
        receiverSocket.setSoTimeout(TEST_TIMEOUT_MS);
        receiverPort = receiverSocket.getLocalPort();
    }

    @After
    public void tearDown() {
        if (receiverSocket != null && !receiverSocket.isClosed()) {
            receiverSocket.close();
        }
    }

    /**
     * Public methods of SyslogOutputStream
     * -------------------------------------------------
     * SyslogOutputStream(String syslogHost, int port) throws UnknownHostException, SocketException
     * void write(byte[] byteArray, int offset, int len) throws IOException
     * void flush() throws IOException
     * void close()
     * int getPort()
     * void write(int b) throws IOException
     * int getSendBufferSize() throws SocketException
     */

    // -----------------------------------------------------------------
    // Basic functionality tests
    // -----------------------------------------------------------------

    @Test
    public void testConstructorValidHost() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream("localhost", receiverPort);
        assertEquals(receiverPort, sos.getPort());
        sos.close();
    }

    @Test(expected = UnknownHostException.class)
    public void testConstructorInvalidHost() throws Exception {
        new SyslogOutputStream("nonexistent.invalid.host", receiverPort);
    }

    @Test
    public void testWriteByteArrayAndFlushSendsPacket() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream("localhost", receiverPort);
        byte[] data = "Test message".getBytes("UTF-8");
        sos.write(data, 0, data.length);
        sos.flush();

        DatagramPacket packet = new DatagramPacket(new byte[1024], 1024);
        receiverSocket.receive(packet);
        String received = new String(packet.getData(), packet.getOffset(), packet.getLength(), "UTF-8");
        assertEquals("Test message", received);
        sos.close();
    }

    @Test
    public void testWriteIntAndFlush() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream("localhost", receiverPort);
        sos.write('A'); // 65
        sos.flush();

        DatagramPacket packet = new DatagramPacket(new byte[10], 10);
        receiverSocket.receive(packet);
        assertEquals(1, packet.getLength());
        assertEquals('A', packet.getData()[packet.getOffset()]);
        sos.close();
    }

    @Test
    public void testFlushEmptyDoesNotSend() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream("localhost", receiverPort);
        // No write before flush
        sos.flush();

        // Expect a timeout because no packet should be sent
        DatagramPacket packet = new DatagramPacket(new byte[10], 10);
        try {
            receiverSocket.receive(packet);
            fail("Expected SocketTimeoutException because no packet should have been sent");
        } catch (SocketTimeoutException expected) {
            // success
        }
        sos.close();
    }

    @Test
    public void testLargeMessageResetsBuffer() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream("localhost", receiverPort);
        // Write more than MAX_LEN (1024) bytes
        byte[] large = new byte[2000];
        for (int i = 0; i < large.length; i++) {
            large[i] = (byte) (i % 256);
        }
        sos.write(large, 0, large.length);
        sos.flush();

        // Receive the large packet
        DatagramPacket first = new DatagramPacket(new byte[2100], 2100);
        receiverSocket.receive(first);
        assertEquals(2000, first.getLength());

        // Now write a small message and flush again
        byte[] small = "small".getBytes("UTF-8");
        sos.write(small, 0, small.length);
        sos.flush();

        DatagramPacket second = new DatagramPacket(new byte[100], 100);
        receiverSocket.receive(second);
        String receivedSmall = new String(second.getData(), second.getOffset(), second.getLength(), "UTF-8");
        assertEquals("small", receivedSmall);
        sos.close();
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteArrayInvalidParameters() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream("localhost", receiverPort);
        byte[] data = "abc".getBytes("UTF-8");
        // offset beyond array length should trigger IndexOutOfBoundsException from ByteArrayOutputStream
        sos.write(data, 5, 1);
        sos.close();
    }

    @Test
    public void testGetSendBufferSize() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream("localhost", receiverPort);
        int size = sos.getSendBufferSize();
        assertThat(size, greaterThan(0));
        sos.close();
    }

    // -----------------------------------------------------------------
    // Edge / exception handling tests
    // -----------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testCloseThenFlushThrowsNPE() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream("localhost", receiverPort);
        sos.close();
        // After close, address is null; flush will try to create a DatagramPacket with a null address
        sos.flush();
    }

    @Test
    public void testCloseDoesNotAffectPort() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream("localhost", receiverPort);
        int portBefore = sos.getPort();
        sos.close();
        // port is final, should stay the same
        assertEquals(portBefore, sos.getPort());
    }
}
