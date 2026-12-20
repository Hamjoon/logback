package ch.qos.logback.core.net;

import org.junit.Test;
import org.junit.After;
import org.junit.Before;

import java.io.IOException;
import java.net.*;

import static org.junit.Assert.*;

public class SyslogOutputStreamTest {

    private static final String LOCALHOST = "127.0.0.1";
    private DatagramSocket receiver;
    private int receiverPort;

    /** Helper: open a UDP socket on a free port that will be used as the syslog server. */
    @Before
    public void setUpReceiver() throws SocketException {
        receiver = new DatagramSocket(0);               // 0 → let OS pick a free port
        receiverPort = receiver.getLocalPort();
        receiver.setSoTimeout(2000);                    // 2 s timeout for receive()
    }

    @After
    public void tearDownReceiver() {
        if (receiver != null && !receiver.isClosed()) {
            receiver.close();
        }
    }

    /** --------------------------------------------------------------------
     *  1️⃣ Constructor – normal case
     * -------------------------------------------------------------------- */
    @Test
    public void constructorCreatesInstance() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);
        assertEquals(receiverPort, sos.getPort());
        sos.close();
    }

    /** --------------------------------------------------------------------
     *  2️⃣ Constructor – unknown host
     * -------------------------------------------------------------------- */
    @Test(expected = UnknownHostException.class)
    public void constructorThrowsOnUnknownHost() throws Exception {
        new SyslogOutputStream("non‑existent‑host‑xyz", receiverPort);
    }

    /** --------------------------------------------------------------------
     *  3️⃣ write(byte[],int,int) + flush – normal transmission
     * -------------------------------------------------------------------- */
    @Test
    public void writeByteArrayAndFlushSendsPacket() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);
        byte[] payload = "Hello‑Syslog".getBytes("UTF‑8");
        sos.write(payload, 0, payload.length);
        sos.flush();

        // receive on the other side
        byte[] buf = new byte[2048];
        DatagramPacket pkt = new DatagramPacket(buf, buf.length);
        receiver.receive(pkt);
        byte[] received = new byte[pkt.getLength()];
        System.arraycopy(pkt.getData(), pkt.getOffset(), received, 0, pkt.getLength());

        assertArrayEquals(payload, received);
        sos.close();
    }

    /** --------------------------------------------------------------------
     *  4️⃣ write(int) + flush – sending single‑byte writes
     * -------------------------------------------------------------------- */
    @Test
    public void writeIntAndFlush() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);
        String message = "ABC";
        for (char c : message.toCharArray()) {
            sos.write((int) c);
        }
        sos.flush();

        byte[] buf = new byte[2048];
        DatagramPacket pkt = new DatagramPacket(buf, buf.length);
        receiver.receive(pkt);
        String received = new String(pkt.getData(), pkt.getOffset(), pkt.getLength(), "UTF‑8");
        assertEquals(message, received);
        sos.close();
    }

    /** --------------------------------------------------------------------
     *  5️⃣ flush() on an empty buffer – no packet must be emitted
     * -------------------------------------------------------------------- */
    @Test
    public void flushEmptyBufferDoesNotSend() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);
        sos.flush();                     // nothing written before
        // try to receive – we expect a timeout
        byte[] buf = new byte[256];
        DatagramPacket pkt = new DatagramPacket(buf, buf.length);
        try {
            receiver.receive(pkt);
            fail("No packet should have been sent when flushing an empty buffer.");
        } catch (SocketTimeoutException expected) {
            // success – timeout means nothing was sent
        }
        sos.close();
    }

    /** --------------------------------------------------------------------
     *  6️⃣ Buffer overflow handling (MAX_LEN = 1024)
     * -------------------------------------------------------------------- */
    @Test
    public void bufferOverflowCreatesNewByteArrayOutputStream() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);

        // 1st write: exceed MAX_LEN
        byte[] huge = new byte[SyslogOutputStream.MAX_LEN + 100];
        for (int i = 0; i < huge.length; i++) huge[i] = (byte) i;
        sos.write(huge, 0, huge.length);
        sos.flush();                     // first packet (large)

        // receive first packet
        byte[] buf1 = new byte[2048];
        DatagramPacket pkt1 = new DatagramPacket(buf1, buf1.length);
        receiver.receive(pkt1);
        assertEquals(huge.length, pkt1.getLength());

        // 2nd write: small message after overflow
        byte[] small = "tiny".getBytes("UTF‑8");
        sos.write(small, 0, small.length);
        sos.flush();                     // second packet (only "tiny")

        byte[] buf2 = new byte[2048];
        DatagramPacket pkt2 = new DatagramPacket(buf2, buf2.length);
        receiver.receive(pkt2);
        byte[] received2 = new byte[pkt2.getLength()];
        System.arraycopy(pkt2.getData(), pkt2.getOffset(), received2, 0, pkt2.getLength());
        assertArrayEquals(small, received2);

        sos.close();
    }

    /** --------------------------------------------------------------------
     *  7️⃣ getSendBufferSize() – must return a positive integer
     * -------------------------------------------------------------------- */
    @Test
    public void getSendBufferSizeReturnsPositive() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);
        int size = sos.getSendBufferSize();
        assertTrue("Send buffer size should be > 0", size > 0);
        sos.close();
    }

    /** --------------------------------------------------------------------
     *  8️⃣ close() – after close flush must NOT attempt to send
     * -------------------------------------------------------------------- */
    @Test
    public void closePreventsFurtherSending() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);
        sos.write("before".getBytes("UTF‑8"));
        sos.flush();                     // first packet arrives
        receiver.receive(new DatagramPacket(new byte[256], 256)); // consume it

        sos.close();                     // nullify internal socket
        sos.write("after".getBytes("UTF‑8"));
        sos.flush();                     // should be a no‑op

        // Expect timeout because no packet should be sent after close()
        byte[] buf = new byte[256];
        DatagramPacket pkt = new DatagramPacket(buf, buf.length);
        try {
            receiver.receive(pkt);
            fail("No packet should be sent after the stream has been closed.");
        } catch (SocketTimeoutException expected) {
            // OK
        }
    }

    /** --------------------------------------------------------------------
     *  9️⃣ write(byte[],…) with null array – NPE
     * -------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void writeNullArrayThrowsNPE() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);
        sos.write(null, 0, 1);
    }

    /** --------------------------------------------------------------------
     *  1️⃣0️⃣ write(byte[],…) with illegal offset/length – IndexOutOfBoundsException
     * -------------------------------------------------------------------- */
    @Test(expected = IndexOutOfBoundsException.class)
    public void writeWithBadOffsetThrows() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);
        byte[] data = new byte[10];
        sos.write(data, -1, 5);          // negative offset
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void writeWithBadLengthThrows() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);
        byte[] data = new byte[10];
        sos.write(data, 0, 20);          // length exceeds array size
    }
}
