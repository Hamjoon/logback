package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TeeOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.IOException;

public class TeeOutputStreamTest {

    /**
     * Verify that a single byte written to the TeeOutputStream is recorded
     * in the internal ByteArrayOutputStream, returned correctly by toString()
     * and toByteArray(), and also forwarded to the target PrintStream.
     */
    @Test
    public void testWriteSingleByteWithTarget() throws IOException {
        // Arrange: target PrintStream backed by its own ByteArrayOutputStream
        ByteArrayOutputStream targetBaos = new ByteArrayOutputStream();
        PrintStream targetPS = new PrintStream(targetBaos, true);
        TeeOutputStream tee = new TeeOutputStream(targetPS);

        // Act: write the ASCII character 'A' (0x41)
        tee.write('A');

        // Assert internal buffer
        assertEquals("A", tee.toString());
        assertArrayEquals(new byte[] { 'A' }, tee.toByteArray());

        // Assert that the target PrintStream received the same byte
        assertArrayEquals(new byte[] { 'A' }, targetBaos.toByteArray());
    }

    /**
     * Verify that multiple bytes (including boundary values) are correctly
     * collected and forwarded.
     */
    @Test
    public void testWriteMultipleBytesWithTarget() throws IOException {
        ByteArrayOutputStream targetBaos = new ByteArrayOutputStream();
        PrintStream targetPS = new PrintStream(targetBaos, true);
        TeeOutputStream tee = new TeeOutputStream(targetPS);

        // Write a sequence of bytes: 0, 1, 127, -1 (0xFF)
        int[] bytes = {0, 1, 127, 255}; // 255 will be truncated to 0xFF
        for (int b : bytes) {
            tee.write(b);
        }

        // Expected byte array (low 8 bits of each int)
        byte[] expected = new byte[] {0, 1, 127, (byte)0xFF};

        // Verify internal collection
        assertArrayEquals(expected, tee.toByteArray());
        // toString uses platform default charset; for these bytes it will be a 4‑character string.
        // Build the expected string using the same charset.
        String expectedString = new String(expected);
        assertEquals(expectedString, tee.toString());

        // Verify that the target PrintStream received the same bytes
        assertArrayEquals(expected, targetBaos.toByteArray());
    }

    /**
     * When the target PrintStream is null, TeeOutputStream should still
     * collect data without throwing NullPointerException.
     */
    @Test
    public void testWriteWithNullTarget() throws IOException {
        TeeOutputStream tee = new TeeOutputStream(null);

        // Write several bytes
        tee.write('x');
        tee.write('y');
        tee.write('z');

        // Verify internal state
        assertEquals("xyz", tee.toString());
        assertArrayEquals(new byte[] { 'x', 'y', 'z' }, tee.toByteArray());
        // No exception means the null target handling is correct
    }

    /**
     * Verify that the public ByteArrayOutputStream field reflects the same
     * content as the convenience methods.
     */
    @Test
    public void testDirectBaosAccess() throws IOException {
        ByteArrayOutputStream targetBaos = new ByteArrayOutputStream();
        PrintStream targetPS = new PrintStream(targetBaos, true);
        TeeOutputStream tee = new TeeOutputStream(targetPS);

        // Write data
        tee.write('J');
        tee.write('U');
        tee.write('N');
        tee.write('I');
        tee.write('T');

        // The public field should contain the same bytes
        assertSame(tee.baos, tee.baos); // sanity check that the field is accessible
        assertArrayEquals(tee.toByteArray(), tee.baos.toByteArray());
        assertEquals(tee.toString(), tee.baos.toString());
    }

    /**
     * Edge case: writing the byte value 0 should be recorded correctly.
     */
    @Test
    public void testWriteZeroByte() throws IOException {
        ByteArrayOutputStream targetBaos = new ByteArrayOutputStream();
        PrintStream targetPS = new PrintStream(targetBaos, true);
        TeeOutputStream tee = new TeeOutputStream(targetPS);

        tee.write(0);

        assertArrayEquals(new byte[] { 0 }, tee.toByteArray());
        assertArrayEquals(new byte[] { 0 }, targetBaos.toByteArray());
    }
}
