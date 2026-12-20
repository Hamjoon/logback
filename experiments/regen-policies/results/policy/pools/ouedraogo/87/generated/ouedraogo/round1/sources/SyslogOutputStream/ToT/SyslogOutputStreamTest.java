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

    /** A socket that will receive the UDP packets sent by SyslogOutputStream. */
    private DatagramSocket receiver;

    /** The SyslogOutputStream under test, pointing to the receiver socket. */
    private SyslogOutputStream syslogOut;

    /** Port on which the receiver socket is bound. */
    private int receiverPort;

    @Before
    public void setUp() throws Exception {
        // Bind a DatagramSocket to an arbitrary free port on localhost.
        receiver = new DatagramSocket(0, InetAddress.getByName(LOCALHOST));
        receiverPort = receiver.getLocalPort();
        // Ensure the receiver does not block forever.
        receiver.setSoTimeout(2000);

        // Create the SyslogOutputStream that will send to the receiver.
        syslogOut = new SyslogOutputStream(LOCALHOST, receiverPort);
    }

    @After
    public void tearDown() throws Exception {
        if (receiver != null && !receiver.isClosed()) {
            receiver.close();
        }
        if (syslogOut != null) {
            syslogOut.close();
        }
    }

    /**
     * Verify that writing a byte array and flushing results in a UDP packet
     * containing exactly the written bytes.
     */
    @Test
    public void testWriteByteArrayAndFlushSendsPacket() throws IOException {
        byte[] data = "Hello Syslog!".getBytes("UTF-8");
        syslogOut.write(data, 0, data.length);
        syslogOut.flush();

        DatagramPacket packet = new DatagramPacket(new byte[2048], 2048);
        receiver.receive(packet); // blocks until packet arrives or timeout

        assertEquals(data.length, packet.getLength());
        assertArrayEquals(data, 0, data.length,
                packet.getData(), 0, packet.getLength());
        assertEquals(InetAddress.getByName(LOCALHOST), packet.getAddress());
        assertEquals(receiverPort, packet.getPort());
    }

    /**
     * Verify that flushing an empty buffer does not send any packet.
     */
    @Test
    public void testFlushEmptyDoesNotSend() throws IOException {
        // No write performed, just flush.
        syslogOut.flush();

        DatagramPacket packet = new DatagramPacket(new byte[1024], 1024);
        try {
            receiver.receive(packet);
            fail("Expected a timeout because no packet should have been sent");
        } catch (SocketTimeoutException expected) {
            // success – no packet arrived.
        }
    }

    /**
     * Verify that after a normal flush (buffer size <= MAX_LEN) the internal buffer
     * is reset so that subsequent writes start from an empty state.
     */
    @Test
    public void testBufferResetBelowMaxLen() throws IOException {
        // Write a small payload, flush it.
        syslogOut.write("first".getBytes("UTF-8"));
        syslogOut.flush();

        // Receive first packet.
        DatagramPacket first = new DatagramPacket(new byte[1024], 1024);
        receiver.receive(first);
        assertEquals(5, first.getLength());

        // Write a second, distinct payload.
        syslogOut.write("second".getBytes("UTF-8"));
        syslogOut.flush();

        // Receive second packet and ensure it contains only the second payload.
        DatagramPacket second = new DatagramPacket(new byte[1024], 1024);
        receiver.receive(second);
        assertEquals(6, second.getLength());
        assertArrayEquals("second".getBytes("UTF-8"), 0, 6,
                second.getData(), 0, second.getLength());
    }

    /**
     * Verify that when the buffer exceeds MAX_LEN (1024) the stream discards the old
     * buffer and starts a fresh one, i.e., subsequent writes after a flush contain
     * only the new data.
     */
    @Test
    public void testBufferResetAboveMaxLen() throws IOException {
        // Build a payload larger than MAX_LEN (1025 bytes).
        byte[] largePayload = new byte[1025];
        for (int i = 0; i < largePayload.length; i++) {
            largePayload[i] = (byte) 'A';
        }
        syslogOut.write(largePayload);
        syslogOut.flush();

        // Receive the large packet.
        DatagramPacket largePacket = new DatagramPacket(new byte[2048], 2048);
        receiver.receive(largePacket);
        assertEquals(1025, largePacket.getLength());

        // Write a tiny payload after the large one.
        syslogOut.write((byte) 'Z');
        syslogOut.flush();

        // Receive the tiny packet; it must contain only the single 'Z'.
        DatagramPacket tinyPacket = new DatagramPacket(new byte[1024], 1024);
        receiver.receive(tinyPacket);
        assertEquals(1, tinyPacket.getLength());
        assertEquals('Z', tinyPacket.getData()[0]);
    }

    /**
     * Verify that {@code getPort()} returns the port supplied to the constructor.
     */
    @Test
    public void testGetPort() {
        assertEquals(receiverPort, syslogOut.getPort());
    }

    /**
     * Verify that {@code getSendBufferSize()} returns a positive integer
     * (the underlying DatagramSocket's send buffer size).
     */
    @Test
    public void testGetSendBufferSize() throws SocketException {
        int size = syslogOut.getSendBufferSize();
        assertTrue("Send buffer size should be positive", size > 0);
    }

    /**
     * Verify that calling {@code close()} nullifies the internal address and socket
     * references. Uses reflection because the fields are private.
     */
    @Test
    public void testCloseNullifiesFields() throws Exception {
        syslogOut.close();

        Field addressField = SyslogOutputStream.class.getDeclaredField("address");
        addressField.setAccessible(true);
        Object addressValue = addressField.get(syslogOut);
        assertNull("address field should be null after close()", addressValue);

        Field dsField = SyslogOutputStream.class.getDeclaredField("ds");
        dsField.setAccessible(true);
        Object dsValue = dsField.get(syslogOut);
        assertNull("ds field should be null after close()", dsValue);
    }

    /**
     * Helper that mirrors {@link java.util.Arrays#equals(byte[], byte[])} but
     * works on sub‑ranges to avoid importing the whole class.
     */
    private static void assertArrayEquals(byte[] expected, int expPos, int expLen,
                                          byte[] actual, int actPos, int actLen) {
        assertEquals("Length mismatch", expLen, actLen);
        for (int i = 0; i < expLen; i++) {
            assertEquals("Byte mismatch at index " + i,
                    expected[expPos + i], actual[actPos + i]);
        }
    }
}
