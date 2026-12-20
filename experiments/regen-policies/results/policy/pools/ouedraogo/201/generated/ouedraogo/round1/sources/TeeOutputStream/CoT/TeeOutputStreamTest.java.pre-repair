package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;

/**
 * Unit tests for {@link TeeOutputStream}.
 */
public class TeeOutputStreamTest {

    /**
     * List of public methods (including constructor) in TeeOutputStream:
     * <ul>
     *   <li>public TeeOutputStream(PrintStream targetPS)</li>
     *   <li>public void write(int b) throws IOException</li>
     *   <li>public String toString()</li>
     *   <li>public byte[] toByteArray()</li>
     * </ul>
     */

    /**
     * Basic test: write a single byte and verify that both the internal
     * ByteArrayOutputStream and the supplied PrintStream receive the same data.
     */
    @Test
    public void testWriteSingleByte() throws IOException {
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        PrintStream targetPS = new PrintStream(targetCapture, true);
        TeeOutputStream tos = new TeeOutputStream(targetPS);

        tos.write('A'); // ASCII 65

        // Verify internal buffer
        assertEquals("A", tos.toString());
        assertArrayEquals(new byte[]{'A'}, tos.toByteArray());

        // Verify target PrintStream received the same byte
        assertEquals("A", targetCapture.toString());
    }

    /**
     * Basic test: write multiple bytes and verify the concatenated result.
     */
    @Test
    public void testWriteMultipleBytes() throws IOException {
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        PrintStream targetPS = new PrintStream(targetCapture, true);
        TeeOutputStream tos = new TeeOutputStream(targetPS);

        String message = "Hello, TeeOutputStream!";
        for (char c : message.toCharArray()) {
            tos.write(c);
        }

        // Verify internal buffer as String
        assertEquals(message, tos.toString());

        // Verify internal buffer as byte array
        assertArrayEquals(message.getBytes(), tos.toByteArray());

        // Verify target PrintStream received identical data
        assertEquals(message, targetCapture.toString());
    }

    /**
     * Edge case: construct TeeOutputStream with a null PrintStream.
     * The internal buffer must still collect data and no NullPointerException
     * should be thrown when writing.
     */
    @Test
    public void testWriteWithNullTarget() throws IOException {
        TeeOutputStream tos = new TeeOutputStream(null);

        tos.write('X');
        tos.write('Y');
        tos.write('Z');

        assertEquals("XYZ", tos.toString());
        assertArrayEquals(new byte[]{'X', 'Y', 'Z'}, tos.toByteArray());
        // No target to verify – just ensure no exception was thrown.
    }

    /**
     * Edge case: verify that only the low‑order 8 bits of the int argument are
     * written, as specified by OutputStream.write(int).
     */
    @Test
    public void testWriteOnlyLowOrderByte() throws IOException {
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        PrintStream targetPS = new PrintStream(targetCapture, true);
        TeeOutputStream tos = new TeeOutputStream(targetPS);

        // 0xABCD -> low order byte is 0xCD (decimal 205)
        tos.write(0xABCD);
        // -1 -> low order byte is 0xFF (decimal 255)
        tos.write(-1);

        byte[] expected = new byte[] {(byte) 0xCD, (byte) 0xFF};
        assertArrayEquals(expected, tos.toByteArray());
        assertArrayEquals(expected, targetCapture.toByteArray());
    }

    /**
     * Edge case: writing after calling close() on the TeeOutputStream.
     * The default OutputStream.close() does nothing, so writing should still work.
     */
    @Test
    public void testWriteAfterClose() throws IOException {
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        PrintStream targetPS = new PrintStream(targetCapture, true);
        TeeOutputStream tos = new TeeOutputStream(targetPS);

        tos.write('1');
        tos.close(); // default implementation does nothing
        tos.write('2');

        assertEquals("12", tos.toString());
        assertEquals("12", targetCapture.toString());
    }

    /**
     * Verify that toByteArray returns a copy of the internal buffer,
     * not a reference that can be mutated to affect the TeeOutputStream state.
     */
    @Test
    public void testToByteArrayIsDefensiveCopy() throws IOException {
        TeeOutputStream tos = new TeeOutputStream(null);
        tos.write('a');
        tos.write('b');

        byte[] copy = tos.toByteArray();
        // Mutate the returned array
        copy[0] = 'z';

        // The internal state should remain unchanged
        assertEquals("ab", tos.toString());
        assertEquals('a', tos.toByteArray()[0]);
    }

    /**
     * Verify that toString uses the platform default charset, matching the
     * behavior of ByteArrayOutputStream.toString().
     */
    @Test
    public void testToStringMatchesByteArrayOutputStream() throws IOException {
        TeeOutputStream tos = new TeeOutputStream(null);
        tos.write('J');
        tos.write('u');
        tos.write('n');
        tos.write('i');
        tos.write('t');

        // Directly use ByteArrayOutputStream for comparison
        ByteArrayOutputStream reference = new ByteArrayOutputStream();
        reference.write(new byte[]{'J','u','n','i','t'});
        assertEquals(reference.toString(), tos.toString());
    }
}
