package ch.qos.logback.core.net;

// ------------------------------------------------------------
// Imports
// ------------------------------------------------------------
import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.util.Arrays;

/**
 * JUnit‑4 test suite for {@link SyslogOutputStream}.
 *
 * The tests use a real {@link DatagramSocket} bound to the loop‑back
 * interface (127.0.0.1) in order to avoid any mocking of the networking
 * classes – this follows the requirement to construct real objects
 * through the constructors shown in the source.
 *
 * The suite covers:
 *   • all public methods,
 *   • normal usage,
 *   • edge cases (empty buffer, buffer overflow,
 *     calling {@code flush()} after {@code close()}, etc.),
 *   • exception handling (invalid host name).
 */
public class SyslogOutputStreamTest {

    /** Receiver socket used in most tests – bound to a free port on localhost. */
    private DatagramSocket receiver;
    /** Port on which the receiver socket is listening. */
    private int receiverPort;
    /** Loop‑back address – used as the syslog host for the SUT. */
    private InetAddress loopback;

    /** Helper: allocate a receiver socket on an OS‑chosen free port. */
    @Before
    public void setUp() throws Exception {
        // bind to port 0 → OS picks a free port
        receiver = new DatagramSocket(0, InetAddress.getByName("127.0.0.1"));
        receiverPort = receiver.getLocalPort();
        loopback = InetAddress.getByName("127.0.0.1");
        // a short timeout makes the “no‑packet” assertions deterministic
        receiver.setSoTimeout(500);
    }

    @After
    public void tearDown() {
        if (receiver != null && !receiver.isClosed()) {
            receiver.close();
        }
    }

    // -----------------------------------------------------------------
    // 1. Constructor – normal case
    // -----------------------------------------------------------------
    @Test
    public void constructorCreatesInstance() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream("127.0.0.1", receiverPort);
        assertNotNull(sos);
        assertEquals(receiverPort, sos.getPort());
    }

    // -----------------------------------------------------------------
    // 2. Constructor – unknown host should throw UnknownHostException
    // -----------------------------------------------------------------
    @Test(expected = UnknownHostException.class)
    public void constructorWithInvalidHostThrows() throws Exception {
        new SyslogOutputStream("nonexistent.invalid.host", 1234);
    }

    // -----------------------------------------------------------------
    // 3. write(int) – single‑byte write
    // -----------------------------------------------------------------
    @Test
    public void writeIntWritesSingleByte() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream("127.0.0.1", receiverPort);
        sos.write('A');               // ASCII 65
        sos.flush();

        byte[] buf = new byte[10];
        DatagramPacket packet = new DatagramPacket(buf, buf.length);
        receiver.receive(packet);     // should receive exactly one byte

        assertEquals(1, packet.getLength());
        assertEquals('A', packet.getData()[0]);
    }

    // -----------------------------------------------------------------
    // 4. write(byte[], int, int) – normal usage
    // -----------------------------------------------------------------
    @Test
    public void writeByteArrayWritesCorrectSlice() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream("127.0.0.1", receiverPort);
        byte[] data = "HelloWorld".getBytes("UTF-8");
        // write only "World"
        sos.write(data, 5, 5);
        sos.flush();

        byte[] buf = new byte[20];
        DatagramPacket packet = new DatagramPacket(buf, buf.length);
        receiver.receive(packet);

        assertEquals(5, packet.getLength());
        assertArrayEquals("World".getBytes("UTF-8"),
                Arrays.copyOf(packet.getData(), packet.getLength()));
    }

    // -----------------------------------------------------------------
    // 5. flush() when no data has been written – should send nothing
    // -----------------------------------------------------------------
    @Test
    public void flushWithEmptyBufferSendsNothing() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream("127.0.0.1", receiverPort);
        // no write()
        sos.flush();

        // Expect timeout → no packet received
        byte[] buf = new byte[10];
        DatagramPacket pkt = new DatagramPacket(buf, buf.length);
        try {
            receiver.receive(pkt);
            fail("Expected a timeout because no packet should have been sent");
        } catch (java.net.SocketTimeoutException e) {
            // success – nothing was sent
        }
    }

    // -----------------------------------------------------------------
    // 6. getPort() – returns the port supplied to the constructor
    // -----------------------------------------------------------------
    @Test
    public void getPortReturnsConfiguredPort() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream("127.0.0.1", receiverPort);
        assertEquals(receiverPort, sos.getPort());
    }

    // -----------------------------------------------------------------
    // 7. getSendBufferSize() – returns a positive integer
    // -----------------------------------------------------------------
    @Test
    public void getSendBufferSizeReturnsPositiveValue() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream("127.0.0.1", receiverPort);
        int size = sos.getSendBufferSize(); // package‑private, but test resides in same package
        assertTrue("Send buffer size should be > 0", size > 0);
    }

    // -----------------------------------------------------------------
    // 8. Buffer overflow handling (MAX_LEN = 1024)
    //    Write > MAX_LEN bytes, flush, then write a small payload and flush again.
    //    Verify that the second packet contains only the new payload.
    // -----------------------------------------------------------------
    @Test
    public void bufferResetsWhenExceedingMaxLen() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream("127.0.0.1", receiverPort);

        // 1st write: 2000 bytes (exceeds MAX_LEN = 1024)
        byte[] large = new byte[2000];
        Arrays.fill(large, (byte) 'X');
        sos.write(large, 0, large.length);
        sos.flush();

        // Receive the first (large) packet
        byte[] buf1 = new byte[2100];
        DatagramPacket pkt1 = new DatagramPacket(buf1, buf1.length);
        receiver.receive(pkt1);
        assertEquals(2000, pkt1.getLength());

        // 2nd write: a tiny message
        String tiny = "tiny";
        sos.write(tiny.getBytes("UTF-8"));
        sos.flush();

        // Receive the second packet – must be exactly "tiny"
        byte[] buf2 = new byte[20];
        DatagramPacket pkt2 = new DatagramPacket(buf2, buf2.length);
        receiver.receive(pkt2);
        assertEquals(tiny.length(), pkt2.getLength());
        assertArrayEquals(tiny.getBytes("UTF-8"),
                Arrays.copyOf(pkt2.getData(), pkt2.getLength()));
    }

    // -----------------------------------------------------------------
    // 9. close() – after close, flush must not send anything
    // -----------------------------------------------------------------
    @Test
    public void flushAfterCloseDoesNotSend() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream("127.0.0.1", receiverPort);
        sos.write("BeforeClose".getBytes("UTF-8"));
        sos.close();                 // ds set to null inside the SUT
        // Even though we called close, we still invoke flush()
        sos.flush();

        // Expect no packet because ds is null
        byte[] buf = new byte[50];
        DatagramPacket pkt = new DatagramPacket(buf, buf.length);
        try {
            receiver.receive(pkt);
            fail("No packet should be sent after close()");
        } catch (java.net.SocketTimeoutException e) {
            // success
        }

        // Additionally, verify via reflection that the private fields are null
        Field addressField = SyslogOutputStream.class.getDeclaredField("address");
        addressField.setAccessible(true);
        Field dsField = SyslogOutputStream.class.getDeclaredField("ds");
        dsField.setAccessible(true);
        assertNull("address should be null after close()", addressField.get(sos));
        assertNull("DatagramSocket (ds) should be null after close()", dsField.get(sos));
    }

    // -----------------------------------------------------------------
    // 10. Multiple writes before a single flush – data must be concatenated
    // -----------------------------------------------------------------
    @Test
    public void multipleWritesAreConcatenatedUntilFlush() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream("127.0.0.1", receiverPort);
        sos.write("Part1-".getBytes("UTF-8"));
        sos.write("Part2".getBytes("UTF-8"));
        sos.write('-');
        sos.flush();

        byte[] buf = new byte[50];
        DatagramPacket packet = new DatagramPacket(buf, buf.length);
        receiver.receive(packet);

        String expected = "Part1-Part2-";
        assertEquals(expected.length(), packet.getLength());
        assertEquals(expected,
                new String(packet.getData(), 0, packet.getLength(), "UTF-8"));
    }
}
