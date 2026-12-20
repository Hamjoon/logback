package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.Charset;

public class TeeOutputStreamTest {

    /**
     * Verify that writing a single byte is reflected in both the internal
     * ByteArrayOutputStream and the supplied PrintStream.
     */
    @Test
    public void testWriteSingleByteWithTarget() throws IOException {
        ByteArrayOutputStream backing = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(backing, true);
        TeeOutputStream tos = new TeeOutputStream(ps);

        tos.write('A'); // ASCII 65

        // internal buffer
        assertEquals("A", tos.toString());
        assertArrayEquals(new byte[] { 'A' }, tos.toByteArray());

        // target PrintStream received the same byte
        assertEquals("A", backing.toString());
    }

    /**
     * Verify that writing a byte when the target PrintStream is {@code null}
     * does not throw and only updates the internal buffer.
     */
    @Test
    public void testWriteSingleByteWithoutTarget() throws IOException {
        TeeOutputStream tos = new TeeOutputStream(null);
        tos.write('Z');

        assertEquals("Z", tos.toString());
        assertArrayEquals(new byte[] { 'Z' }, tos.toByteArray());
        // no target, nothing else to verify
    }

    /**
     * Write a sequence of bytes (including non‑ASCII values) and ensure that
     * both the internal buffer and the target stream contain exactly the same
     * data.
     */
    @Test
    public void testWriteMultipleBytes() throws IOException {
        ByteArrayOutputStream backing = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(backing, true);
        TeeOutputStream tos = new TeeOutputStream(ps);

        byte[] data = new byte[] { 0, 1, 2, 127, (byte) 128, (byte) 255 };
        for (byte b : data) {
            tos.write(b);
        }

        assertArrayEquals(data, tos.toByteArray());
        assertArrayEquals(data, backing.toByteArray());

        // toString should decode using the platform default charset
        String expectedString = new String(data, Charset.defaultCharset());
        assertEquals(expectedString, tos.toString());
    }

    /**
     * The {@code write(int)} contract specifies that only the low eight bits are
     * written. Verify that values outside the 0‑255 range are truncated correctly.
     */
    @Test
    public void testWriteIntTruncation() throws IOException {
        ByteArrayOutputStream backing = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(backing, true);
        TeeOutputStream tos = new TeeOutputStream(ps);

        // 0x1234 -> low 8 bits = 0x34
        tos.write(0x1234);
        // -1 -> low 8 bits = 0xFF
        tos.write(-1);

        byte[] expected = new byte[] { 0x34, (byte) 0xFF };
        assertArrayEquals(expected, tos.toByteArray());
        assertArrayEquals(expected, backing.toByteArray());
    }

    /**
     * Ensure that the byte array returned by {@code toByteArray()} is a defensive
     * copy. Modifying the returned array must not affect subsequent calls.
     */
    @Test
    public void testToByteArrayDefensiveCopy() throws IOException {
        TeeOutputStream tos = new TeeOutputStream(null);
        tos.write('a');
        tos.write('b');

        byte[] firstCopy = tos.toByteArray();
        // mutate the copy
        firstCopy[0] = 'z';

        // internal state must remain unchanged
        assertArrayEquals(new byte[] { 'a', 'b' }, tos.toByteArray());

        // subsequent toString must reflect the original data
        assertEquals("ab", tos.toString());
    }

    /**
     * Verify that {@code toString()} reflects the current state of the internal
     * buffer after each write operation.
     */
    @Test
    public void testToStringIncremental() throws IOException {
        TeeOutputStream tos = new TeeOutputStream(null);
        assertEquals("", tos.toString());

        tos.write('x');
        assertEquals("x", tos.toString());

        tos.write('y');
        assertEquals("xy", tos.toString());

        tos.write('z');
        assertEquals("xyz", tos.toString());
    }

    /**
     * Test that the class behaves correctly when the underlying PrintStream
     * throws an {@link IOException}. The exception should propagate from the
     * {@code write} method.
     */
    @Test
    public void testWritePropagatesIOExceptionFromTarget() {
        // Create a PrintStream that throws IOException on write
        PrintStream failingPS = new PrintStream(new ByteArrayOutputStream()) {
            @Override
            public void write(int b) {
                throw new RuntimeException(new IOException("forced"));
            }
        };

        TeeOutputStream tos = new TeeOutputStream(failingPS);

        try {
            tos.write('c');
            fail("Expected RuntimeException wrapping IOException");
        } catch (RuntimeException e) {
            assertThat(e.getCause(), instanceOf(IOException.class));
            assertEquals("forced", e.getCause().getMessage());
        }

        // internal buffer still contains the byte because it is written before the target
        assertEquals("c", tos.toString());
    }
}
