package ch.qos.logback.core.net;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.*;
import java.util.Arrays;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SyslogOutputStream}.
 *
 * <p>All tests use real {@link DatagramSocket} instances – no mocking frameworks are employed,
 * respecting the restriction to use only the APIs visible in the source file.</p>
 *
 * <p>The suite covers:</p>
 * <ul>
 *   <li>normal write/flush behaviour (packet is sent and content is preserved)</li>
 *   <li>flush on an empty buffer (no packet should be sent)</li>
 *   <li>buffer reset vs. recreation depending on its size (MAX_LEN = 1024)</li>
 *   <li>port accessor</li>
 *   <li>send‑buffer‑size accessor</li>
 *   <li>resource cleanup via {@code close()}</li>
 * </ul>
 */
public class SyslogOutputStreamTest {

    private static final String LOCALHOST = "127.0.0.1";

    /** A socket that will receive the UDP packets sent by {@link SyslogOutputStream}. */
    private DatagramSocket receiver;

    /** The port on which {@code receiver} is bound – used to construct the SyslogOutputStream. */
    private int receiverPort;

    /** Helper that creates a fresh receiver socket bound to an OS‑chosen free port. */
    @Before
    public void setUpReceiver() throws SocketException {
        // Bind to port 0 → OS picks a free port.
        receiver = new DatagramSocket(0, InetAddress.getByName(LOCALHOST));
        receiverPort = receiver.getLocalPort();
        // Reduce test flakiness – set a short timeout for receive().
        receiver.setSoTimeout(2000);
    }

    /** Close the receiver after each test. */
    @After
    public void tearDownReceiver() {
        if (receiver != null && !receiver.isClosed()) {
            receiver.close();
        }
    }

    /**
     * Helper that reads a single UDP packet from {@link #receiver}.
     *
     * @return the payload bytes of the received packet.
     */
    private byte[] receivePacket() throws IOException {
        byte[] buf = new byte[2048];
        DatagramPacket packet = new DatagramPacket(buf, buf.length);
        receiver.receive(packet);
        return Arrays.copyOf(packet.getData(), packet.getLength());
    }

    /** -----------------------------------------------------------------------
     *  1. Normal write/flush – a packet is sent and its payload matches what was written.
     * ----------------------------------------------------------------------- */
    @Test
    public void testWriteAndFlushSendsPacket() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);

        String message = "Hello Syslog!";
        sos.write(message.getBytes("UTF-8"));
        sos.flush();

        byte[] received = receivePacket();
        assertArrayEquals(message.getBytes("UTF-8"), received);
    }

    /** -----------------------------------------------------------------------
     *  2. Flush when nothing has been written – no packet should be emitted.
     * ----------------------------------------------------------------------- */
    @Test
    public void testFlushWhenBufferEmptyDoesNotSend() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);
        // No write()
        sos.flush();

        // Expect a timeout because no packet arrives.
        try {
            receivePacket();
            fail("Expected SocketTimeoutException because no packet should have been sent.");
        } catch (SocketTimeoutException expected) {
            // success
        }
    }

    /** -----------------------------------------------------------------------
     *  3. Buffer reset after flush when size <= MAX_LEN.
     *     The second packet must contain only the second write.
     * ----------------------------------------------------------------------- */
    @Test
    public void testBufferResetBelowMaxLen() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);

        String first = "first";
        String second = "second";

        // first write + flush
        sos.write(first.getBytes("UTF-8"));
        sos.flush();
        assertArrayEquals(first.getBytes("UTF-8"), receivePacket());

        // second write + flush – buffer must have been reset, not appended.
        sos.write(second.getBytes("UTF-8"));
        sos.flush();
        assertArrayEquals(second.getBytes("UTF-8"), receivePacket());
    }

    /** -----------------------------------------------------------------------
     *  4. Buffer recreation when size exceeds MAX_LEN (1024).
     *     After sending a huge payload, a small subsequent payload must not be concatenated.
     * ----------------------------------------------------------------------- */
    @Test
    public void testBufferRecreationWhenAboveMaxLen() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);

        // 2000 bytes > MAX_LEN
        byte[] bigPayload = new byte[2000];
        Arrays.fill(bigPayload, (byte) 'A');
        sos.write(bigPayload);
        sos.flush();
        assertArrayEquals(bigPayload, receivePacket());

        // Small payload after the large one
        byte[] smallPayload = "tiny".getBytes("UTF-8");
        sos.write(smallPayload);
        sos.flush();
        assertArrayEquals(smallPayload, receivePacket());
    }

    /** -----------------------------------------------------------------------
     *  5. getPort() returns the port supplied at construction.
     * ----------------------------------------------------------------------- */
    @Test
    public void testGetPort() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);
        assertEquals(receiverPort, sos.getPort());
    }

    /** -----------------------------------------------------------------------
     *  6. getSendBufferSize() returns a positive integer (implementation dependent).
     * ----------------------------------------------------------------------- */
    @Test
    public void testGetSendBufferSize() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);
        int size = sos.getSendBufferSize();
        assertTrue("Send buffer size should be > 0", size > 0);
    }

    /** -----------------------------------------------------------------------
     *  7. close() nullifies internal fields; subsequent flush should throw NPE.
     * ----------------------------------------------------------------------- */
    @Test
    public void testCloseClearsResources() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);
        sos.close();

        // Verify that private fields are null via reflection.
        Field addressField = SyslogOutputStream.class.getDeclaredField("address");
        addressField.setAccessible(true);
        Field dsField = SyslogOutputStream.class.getDeclaredField("ds");
        dsField.setAccessible(true);

        assertNull("address should be null after close()", addressField.get(sos));
        assertNull("ds should be null after close()", dsField.get(sos));

        // Calling flush now must result in a NullPointerException because ds == null.
        try {
            sos.flush();
            fail("Expected NullPointerException after close()");
        } catch (NullPointerException expected) {
            // success
        }
    }

    /** -----------------------------------------------------------------------
     *  8. write(int) delegates to the internal ByteArrayOutputStream.
     * ----------------------------------------------------------------------- */
    @Test
    public void testWriteIntDelegatesToBuffer() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);
        // Write three bytes individually.
        sos.write('a');
        sos.write('b');
        sos.write('c');
        sos.flush();

        byte[] received = receivePacket();
        assertArrayEquals(new byte[]{'a', 'b', 'c'}, received);
    }
}
