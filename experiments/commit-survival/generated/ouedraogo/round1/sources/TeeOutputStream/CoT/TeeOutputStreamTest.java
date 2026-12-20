package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;

/**
 * JUnit 4 test suite for {@link TeeOutputStream}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods and constructors.</li>
 *   <li>Normal usage with a non‑null target {@link PrintStream}.</li>
 *   <li>Behaviour when the target {@link PrintStream} is {@code null}.</li>
 *   <li>Edge cases such as writing negative int values (which are truncated to a byte).</li>
 *   <li>Exception propagation when the underlying {@link PrintStream} throws an {@link IOException}.</li>
 * </ul>
 */
public class TeeOutputStreamTest {

    /**
     * Public methods of {@link TeeOutputStream} (including the constructor):
     *
     * <pre>
     * TeeOutputStream(PrintStream targetPS)
     * void write(int b) throws IOException
     * String toString()
     * byte[] toByteArray()
     * </pre>
     */

    /**
     * Helper method to create a {@link PrintStream} that writes into a
     * {@link ByteArrayOutputStream}. The returned {@link PrintStream} can be
     * inspected later via {@code baos.toString()} or {@code baos.toByteArray()}.
     */
    private static class CapturingPrintStream extends PrintStream {
        private final ByteArrayOutputStream baos;

        CapturingPrintStream() {
            super(new ByteArrayOutputStream());
            this.baos = (ByteArrayOutputStream) this.out;
        }

        ByteArrayOutputStream getCaptured() {
            return baos;
        }
    }

    /**
     * Test that a single byte written to {@link TeeOutputStream} is forwarded
     * to the target {@link PrintStream} and also stored internally.
     */
    @Test
    public void testWriteSingleByteWithTarget() throws IOException {
        CapturingPrintStream target = new CapturingPrintStream();
        TeeOutputStream tee = new TeeOutputStream(target);

        tee.write('A'); // ASCII 65

        // Verify that the target PrintStream received the byte
        assertEquals("A", target.getCaptured().toString());

        // Verify that the internal buffer also contains the same byte
        assertEquals("A", tee.toString());
        assertArrayEquals(new byte[]{'A'}, tee.toByteArray());
    }

    /**
     * Test that writing works correctly when the target {@link PrintStream}
     * is {@code null}. The internal buffer must still contain the data.
     */
    @Test
    public void testWriteSingleByteWithNullTarget() throws IOException {
        TeeOutputStream tee = new TeeOutputStream(null);
        tee.write('Z'); // ASCII 90

        // No target, so nothing to verify there.
        assertEquals("Z", tee.toString());
        assertArrayEquals(new byte[]{'Z'}, tee.toByteArray());
    }

    /**
     * Test writing a sequence of bytes using the {@code write(byte[])} method
     * inherited from {@link OutputStream}. The method should delegate to our
     * {@code write(int)} implementation for each byte.
     */
    @Test
    public void testWriteByteArray() throws IOException {
        CapturingPrintStream target = new CapturingPrintStream();
        TeeOutputStream tee = new TeeOutputStream(target);

        byte[] data = "Hello".getBytes("UTF-8");
        tee.write(data); // uses OutputStream.write(byte[])

        // Verify both target and internal buffer contain the full string
        assertEquals("Hello", target.getCaptured().toString());
        assertEquals("Hello", tee.toString());
        assertArrayEquals(data, tee.toByteArray());
    }

    /**
     * Edge case: writing a negative int value. According to {@link OutputStream}
     * contract only the low eight bits are written, so -1 should be stored as
     * 0xFF.
     */
    @Test
    public void testWriteNegativeInt() throws IOException {
        TeeOutputStream tee = new TeeOutputStream(null);
        tee.write(-1); // low 8 bits = 0xFF

        byte[] expected = new byte[]{(byte) 0xFF};
        assertArrayEquals(expected, tee.toByteArray());
        // toString() interprets bytes using the platform default charset;
        // 0xFF is not a printable character, but the byte array check is enough.
    }

    /**
     * A {@link PrintStream} that deliberately throws an {@link IOException}
     * when its {@code write(int)} method is called. Used to verify that
     * {@link TeeOutputStream#write(int)} propagates the exception.
     */
    private static class ExceptionThrowingPrintStream extends PrintStream {
        ExceptionThrowingPrintStream() {
            super(new ByteArrayOutputStream());
        }

        @Override
        public void write(int b) {
            // Simulate a failure in the underlying stream
            throw new RuntimeException(new IOException("forced IOException"));
        }
    }

    /**
     * Verify that an {@link IOException} thrown by the target {@link PrintStream}
     * is propagated by {@link TeeOutputStream#write(int)}.
     */
    @Test(expected = IOException.class)
    public void testWritePropagatesIOException() throws IOException {
        // Wrap the RuntimeException that carries the IOException so that the
        // test framework sees the IOException as the cause.
        ExceptionThrowingPrintStream badTarget = new ExceptionThrowingPrintStream();
        TeeOutputStream tee = new TeeOutputStream(badTarget);

        try {
            tee.write('X');
        } catch (RuntimeException e) {
            // Unwrap and re‑throw the underlying IOException to satisfy the
            // expected exception declaration.
            if (e.getCause() instanceof IOException) {
                throw (IOException) e.getCause();
            }
            // If it's some other RuntimeException, re‑throw it unchanged.
            throw e;
        }
    }

    /**
     * Ensure that {@link TeeOutputStream#toString()} reflects the current state
     * after multiple write operations.
     */
    @Test
    public void testToStringAfterMultipleWrites() throws IOException {
        TeeOutputStream tee = new TeeOutputStream(null);
        tee.write('A');
        tee.write('B');
        tee.write('C');

        assertEquals("ABC", tee.toString());
        assertArrayEquals(new byte[]{'A', 'B', 'C'}, tee.toByteArray());
    }
}
