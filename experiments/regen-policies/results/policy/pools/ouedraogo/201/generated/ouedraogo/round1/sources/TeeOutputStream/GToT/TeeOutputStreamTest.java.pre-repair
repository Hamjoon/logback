package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;

/**
 * Comprehensive JUnit‑4 test suite for {@link TeeOutputStream}.
 *
 * The suite covers:
 *   • basic functionality of each public method,
 *   • edge‑cases such as a null target PrintStream,
 *   • truncation of values > 255,
 *   • defensive copying of the byte array,
 *   • accumulation of data over multiple writes.
 */
public class TeeOutputStreamTest {

    /** Helper that creates a TeeOutputStream whose target is a ByteArrayOutputStream
     *  wrapped in a PrintStream. */
    private static class Target {
        final ByteArrayOutputStream baos = new ByteArrayOutputStream();
        final PrintStream ps = new PrintStream(baos, true);
    }

    /* ------------------------------------------------------------- */
    /* 1. Constructor & write(int) – normal (non‑null) target case   */
    /* ------------------------------------------------------------- */
    @Test
    public void testWriteWritesToBothStreams() throws IOException {
        Target target = new Target();
        TeeOutputStream tee = new TeeOutputStream(target.ps);

        tee.write('A');               // 0x41
        tee.write('b');               // 0x62

        // Verify internal collection
        assertEquals("Ab", tee.toString());

        // Verify that the target PrintStream received the same bytes
        assertEquals("Ab", target.baos.toString());
    }

    /* ------------------------------------------------------------- */
    /* 2. Constructor – null target; write must still succeed        */
    /* ------------------------------------------------------------- */
    @Test
    public void testWriteWithNullTarget() throws IOException {
        TeeOutputStream tee = new TeeOutputStream(null);

        tee.write('X');
        tee.write('Y');

        // Only the internal buffer should contain the data
        assertEquals("XY", tee.toString());
        // No exception must have been thrown
    }

    /* ------------------------------------------------------------- */
    /* 3. write(int) truncates values > 255 (only low‑order byte)    */
    /* ------------------------------------------------------------- */
    @Test
    public void testWriteTruncatesHigherBits() throws IOException {
        Target target = new Target();
        TeeOutputStream tee = new TeeOutputStream(target.ps);

        tee.write(0x1FF);   // 511 decimal -> low byte = 0xFF
        tee.write(0x100);   // 256 decimal -> low byte = 0x00
        tee.write(0x1234);   // low byte = 0x34

        byte[] expected = new byte[] { (byte)0xFF, (byte)0x00, (byte)0x34 };
        assertArrayEquals(expected, tee.toByteArray());
        assertArrayEquals(expected, target.baos.toByteArray());
    }

    /* ------------------------------------------------------------- */
    /* 4. toString() on an empty stream returns empty string          */
    /* ------------------------------------------------------------- */
    @Test
    public void testEmptyStreamToString() {
        TeeOutputStream tee = new TeeOutputStream(null);
        assertEquals("", tee.toString());
    }

    /* ------------------------------------------------------------- */
    /* 5. toByteArray returns a defensive copy                         */
    /* ------------------------------------------------------------- */
    @Test
    public void testToByteArrayReturnsCopy() throws IOException {
        TeeOutputStream tee = new TeeOutputStream(null);
        tee.write('a');
        tee.write('b');

        byte[] firstCopy = tee.toByteArray();
        assertArrayEquals(new byte[] { 'a', 'b' }, firstCopy);

        // Mutate the returned array
        firstCopy[0] = 'z';

        // The internal state must stay unchanged
        assertArrayEquals(new byte[] { 'a', 'b' }, tee.toByteArray());
    }

    /* ------------------------------------------------------------- */
    /* 6. Multiple writes accumulate correctly                       */
    /* ------------------------------------------------------------- */
    @Test
    public void testMultipleWritesAccumulate() throws IOException {
        Target target = new Target();
        TeeOutputStream tee = new TeeOutputStream(target.ps);

        // First batch
        tee.write('1');
        tee.write('2');

        // Second batch
        tee.write('3');
        tee.write('4');

        assertEquals("1234", tee.toString());
        assertEquals("1234", target.baos.toString());
    }

    /* ------------------------------------------------------------- */
    /* 7. Writing the byte value 0 is correctly recorded            */
    /* ------------------------------------------------------------- */
    @Test
    public void testWriteZeroByte() throws IOException {
        Target target = new Target();
        TeeOutputStream tee = new TeeOutputStream(target.ps);

        tee.write(0);   // write a single zero byte
        tee.write('A'); // then a normal ASCII character

        byte[] expected = new byte[] { 0, (byte) 'A' };
        assertArrayEquals(expected, tee.toByteArray());

        // toString() should ignore the NUL when converting using the platform charset,
        // but the underlying bytes must still be present.
        assertEquals("\u0000A", tee.toString());
        assertArrayEquals(expected, target.baos.toByteArray());
    }

    /* ------------------------------------------------------------- */
    /* 8. Verify that the public field `baos` reflects the same data */
    /* ------------------------------------------------------------- */
    @Test
    public void testPublicBaosFieldMatchesToStringAndToByteArray() throws IOException {
        TeeOutputStream tee = new TeeOutputStream(null);
        tee.write('X');
        tee.write('Y');
        tee.write('Z');

        assertEquals(tee.baos.toString(), tee.toString());
        assertArrayEquals(tee.baos.toByteArray(), tee.toByteArray());
    }
}
