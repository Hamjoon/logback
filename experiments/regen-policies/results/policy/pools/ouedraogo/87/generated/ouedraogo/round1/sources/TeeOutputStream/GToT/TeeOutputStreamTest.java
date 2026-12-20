package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;

/**
 * Comprehensive JUnit4 test suite for {@link TeeOutputStream}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction with a non‑null and a null {@link PrintStream}</li>
 *   <li>Basic {@code write(int)} functionality</li>
 *   <li>Correct handling of the low‑order byte of the int argument</li>
 *   <li>Behaviour of {@code toString()} and {@code toByteArray()}</li>
 *   <li>Edge cases such as writing values outside the 0‑255 range and writing with a null target</li>
 * </ul>
 */
public class TeeOutputStreamTest {

    /**
     * Verify that the constructor accepts a non‑null PrintStream and that
     * subsequent writes are forwarded to both the internal buffer and the
     * supplied target PrintStream.
     */
    @Test
    public void testWriteWithNonNullTarget() throws IOException {
        // arrange: a backing stream to capture what the target PrintStream receives
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        PrintStream targetPS = new PrintStream(targetCapture, true); // autoFlush = true

        TeeOutputStream tee = new TeeOutputStream(targetPS);

        // act
        tee.write('A'); // ASCII 65
        tee.write('b'); // ASCII 98
        tee.write('3'); // ASCII 51

        // assert: internal buffer reflects the writes
        assertEquals("Ab3", tee.toString());

        // assert: target PrintStream received exactly the same bytes
        assertEquals("Ab3", targetCapture.toString());
    }

    /**
     * Verify that a {@code null} PrintStream does not cause a NullPointerException
     * and that the internal buffer still records the data.
     */
    @Test
    public void testWriteWithNullTarget() throws IOException {
        // arrange
        TeeOutputStream tee = new TeeOutputStream(null);

        // act
        tee.write('X');
        tee.write('Y');

        // assert
        assertEquals("XY", tee.toString());
        // No exception should be thrown – the test would fail automatically if NPE occurred
    }

    /**
     * Ensure that {@code toString()} returns an empty string when no data has been written.
     */
    @Test
    public void testToStringEmpty() {
        TeeOutputStream tee = new TeeOutputStream(null);
        assertEquals("", tee.toString());
    }

    /**
     * Ensure that {@code toByteArray()} returns an empty array when no data has been written.
     */
    @Test
    public void testToByteArrayEmpty() {
        TeeOutputStream tee = new TeeOutputStream(null);
        assertArrayEquals(new byte[0], tee.toByteArray());
    }

    /**
     * Verify that {@code toByteArray()} returns the exact bytes that were written,
     * including values outside the normal 0‑255 range (only the low‑order byte is kept).
     */
    @Test
    public void testToByteArrayContents() throws IOException {
        TeeOutputStream tee = new TeeOutputStream(null);

        // write a normal byte
        tee.write(0x41); // 'A'

        // write an int larger than a byte – only low 8 bits (0x34) should be stored
        tee.write(0x1234); // low byte = 0x34

        // write a negative int – low byte should be 0xFF
        tee.write(-1); // low byte = 0xFF

        byte[] expected = new byte[] { (byte)0x41, (byte)0x34, (byte)0xFF };
        assertArrayEquals(expected, tee.toByteArray());
    }

    /**
     * Verify that {@code toString()} correctly converts the internal byte buffer
     * using the platform default charset. For the purpose of this test we use
     * only ASCII characters, which are safe across all charsets.
     */
    @Test
    public void testToStringAfterVariousWrites() throws IOException {
        TeeOutputStream tee = new TeeOutputStream(null);
        tee.write('h');
        tee.write('e');
        tee.write('l');
        tee.write('l');
        tee.write('o');

        assertEquals("hello", tee.toString());
    }

    /**
     * Edge case: writing the same byte many times should accumulate correctly.
     */
    @Test
    public void testRepeatedWrites() throws IOException {
        TeeOutputStream tee = new TeeOutputStream(null);
        for (int i = 0; i < 1000; i++) {
            tee.write('Z');
        }
        assertEquals(1000, tee.toByteArray().length);
        // Verify the first and last characters to be safe
        assertEquals('Z', tee.toByteArray()[0]);
        assertEquals('Z', tee.toByteArray()[999]);
    }
}
