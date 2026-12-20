package ch.qos.logback.core.testUtil;

// Required imports
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.IOException;

/**
 * JUnit‑4 test suite for {@link TeeOutputStream}.
 *
 * The tests cover:
 *  - normal operation with a non‑null target PrintStream
 *  - operation when the target PrintStream is {@code null}
 *  - edge cases such as writing values outside the 0‑255 range
 *  - empty‑stream behaviour
 *  - accumulation of multiple writes
 */
public class TeeOutputStreamTest {

    /**
     * Verify that a single write is duplicated to the internal buffer
     * and to the supplied PrintStream. Also checks that values larger
     * than 255 are truncated to the low‑order byte.
     */
    @Test
    public void testWriteWithNonNullTarget() throws IOException {
        ByteArrayOutputStream sink = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(sink);
        TeeOutputStream tos = new TeeOutputStream(ps);

        tos.write('A');               // 0x41
        tos.write(0x1234);            // low‑order byte 0x34

        // Verify internal buffer
        assertEquals("A\u0034", tos.toString());
        assertArrayEquals(new byte[] { 'A', 0x34 }, tos.toByteArray());

        // Verify that the target PrintStream received the same bytes
        byte[] targetBytes = sink.toByteArray();
        assertArrayEquals(new byte[] { 'A', 0x34 }, targetBytes);
    }

    /**
     * When the constructor receives {@code null} the stream must still
     * collect data internally and must not throw a NullPointerException.
     */
    @Test
    public void testWriteWithNullTarget() throws IOException {
        TeeOutputStream tos = new TeeOutputStream(null);
        tos.write('x');
        tos.write('y');

        assertEquals("xy", tos.toString());
        assertArrayEquals(new byte[] { 'x', 'y' }, tos.toByteArray());
    }

    /**
     * An empty {@code TeeOutputStream} should return an empty string and
     * an empty byte array.
     */
    @Test
    public void testToStringAndToByteArrayOnEmptyStream() {
        TeeOutputStream tos = new TeeOutputStream(null);
        assertEquals("", tos.toString());
        assertArrayEquals(new byte[0], tos.toByteArray());
    }

    /**
     * Write a sequence of bytes and verify that both the internal buffer
     * and the supplied PrintStream contain exactly the same data.
     */
    @Test
    public void testMultipleSequentialWrites() throws IOException {
        ByteArrayOutputStream sink = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(sink);
        TeeOutputStream tos = new TeeOutputStream(ps);

        byte[] data = "Hello, World!".getBytes(); // ASCII safe
        for (byte b : data) {
            tos.write(b);
        }

        assertEquals("Hello, World!", tos.toString());
        assertArrayEquals(data, tos.toByteArray());
        assertArrayEquals(data, sink.toByteArray());
    }
}
