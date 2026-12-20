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
    private static final int TEST_PORT = 5514; // non‑privileged port for tests
    private DatagramSocket receiver;
    private SyslogOutputStream syslogOut;

    @Before
    public void setUp() throws Exception {
        // Bind a receiver socket *before* creating the SyslogOutputStream so that
        // the OS allows us to receive the packets we send.
        receiver = new DatagramSocket(TEST_PORT, InetAddress.getByName(LOCALHOST));
        // Use a short timeout to keep tests fast.
        receiver.setSoTimeout(2000);
        syslogOut = new SyslogOutputStream(LOCALHOST, TEST_PORT);
    }

    @After
    public void tearDown() {
        if (receiver != null && !receiver.isClosed()) {
            receiver.close();
        }
        if (syslogOut != null) {
            syslogOut.close();
        }
    }

    /**
     * Helper that receives a single UDP packet from the receiver socket.
     * Returns the raw payload bytes.
     */
    private byte[] receivePacket() throws IOException {
        byte[] buf = new byte[2048];
        DatagramPacket packet = new DatagramPacket(buf, buf.length);
        receiver.receive(packet);
        byte[] data = new byte[packet.getLength()];
        System.arraycopy(packet.getData(), packet.getOffset(), data, 0, packet.getLength());
        return data;
    }

    @Test
    public void testConstructorAndGetPort() throws Exception {
        assertEquals(TEST_PORT, syslogOut.getPort());
    }

    @Test
    public void testWriteIntAndFlushSendsCorrectData() throws Exception {
        String message = "single-byte-test";
        for (byte b : message.getBytes()) {
            syslogOut.write(b);
        }
        syslogOut.flush();

        byte[] received = receivePacket();
        assertArrayEquals(message.getBytes(), received);
    }

    @Test
    public void testWriteByteArrayWithOffsetAndLen() throws Exception {
        byte[] source = "abcdefghij".getBytes(); // 10 bytes
        // write "cde" (offset 2, len 3)
        syslogOut.write(source, 2, 3);
        syslogOut.flush();

        byte[] received = receivePacket();
        assertArrayEquals("cde".getBytes(), received);
    }

    @Test
    public void testFlushResetsBufferWhenBelowMaxLen() throws Exception {
        String first = "first";
        String second = "second";

        syslogOut.write(first.getBytes());
        syslogOut.flush();

        // receive first packet
        assertArrayEquals(first.getBytes(), receivePacket());

        // now write second message without re‑creating the stream
        syslogOut.write(second.getBytes());
        syslogOut.flush();

        // receive second packet – should contain ONLY "second"
        assertArrayEquals(second.getBytes(), receivePacket());
    }

    @Test
    public void testFlushResetsBufferWhenAboveMaxLen() throws Exception {
        // Build a payload larger than MAX_LEN (1024)
        byte[] large = new byte[SyslogOutputStream.MAX_LEN + 100];
        for (int i = 0; i < large.length; i++) {
            large[i] = (byte) ('A' + (i % 26));
        }

        syslogOut.write(large);
        syslogOut.flush();

        // Verify the large payload was sent correctly
        assertArrayEquals(large, receivePacket());

        // After a large write the internal ByteArrayOutputStream should have been
        // replaced (size == 0). Write a small payload and ensure it is the only thing sent.
        String tiny = "tiny";
        syslogOut.write(tiny.getBytes());
        syslogOut.flush();

        assertArrayEquals(tiny.getBytes(), receivePacket());
    }

    @Test
    public void testFlushDoesNothingWhenBufferIsEmpty() throws Exception {
        // No writes performed – just flush
        syslogOut.flush();

        // Expect no packet; the receive call should timeout.
        try {
            receivePacket();
            fail("Expected a timeout because no packet should have been sent.");
        } catch (SocketTimeoutException expected) {
            // success
        }
    }

    @Test
    public void testWriteByteArrayInvalidParameters() {
        byte[] data = new byte[10];
        try {
            syslogOut.write(data, -1, 5);
            fail("Expected IndexOutOfBoundsException for negative offset");
        } catch (IndexOutOfBoundsException | IOException e) {
            // Expected
        }

        try {
            syslogOut.write(data, 0, 20);
            fail("Expected IndexOutOfBoundsException for length beyond array");
        } catch (IndexOutOfBoundsException | IOException e) {
            // Expected
        }
    }

    @Test
    public void testCloseClearsInternalState() throws Exception {
        syslogOut.close();

        // Use reflection to verify private fields are null
        Field addressField = SyslogOutputStream.class.getDeclaredField("address");
        addressField.setAccessible(true);
        Field dsField = SyslogOutputStream.class.getDeclaredField("ds");
        dsField.setAccessible(true);

        assertNull(addressField.get(syslogOut));
        assertNull(dsField.get(syslogOut));
    }

    @Test
    public void testGetSendBufferSizeReturnsPositiveValue() throws Exception {
        int size = syslogOut.getSendBufferSize();
        assertTrue("Send buffer size should be positive", size > 0);
    }

    @Test
    public void testWriteByteArrayExactBufferBoundary() throws Exception {
        // Write exactly MAX_LEN bytes, then flush, then write a small payload.
        byte[] exact = new byte[SyslogOutputStream.MAX_LEN];
        for (int i = 0; i < exact.length; i++) {
            exact[i] = (byte) i;
        }

        syslogOut.write(exact);
        syslogOut.flush();

        assertArrayEquals(exact, receivePacket());

        // The buffer should have been reset (not discarded) because size == MAX_LEN
        String after = "after";
        syslogOut.write(after.getBytes());
        syslogOut.flush();

        assertArrayEquals(after.getBytes(), receivePacket());
    }
}
