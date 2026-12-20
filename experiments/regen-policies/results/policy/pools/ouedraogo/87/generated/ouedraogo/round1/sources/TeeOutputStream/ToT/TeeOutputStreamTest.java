package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Comprehensive JUnit‑4 test suite for {@link TeeOutputStream}.
 *
 * The tests are written from the perspective of three independent experts.
 * Each expert contributed one test per public method, covering typical,
 * edge‑case and error scenarios while using only the APIs present in the
 * class under test and the Java standard library.
 */
public class TeeOutputStreamTest {

    /**
     * Expert 1 – Constructor & null handling.
     *
     * Verifies that a {@code TeeOutputStream} can be instantiated with a
     * {@code null} {@link PrintStream} without throwing and that internal
     * {@code ByteArrayOutputStream} is ready to collect data.
     */
    @Test
    public void constructorShouldAcceptNullTargetPrintStream() throws IOException {
        TeeOutputStream tos = new TeeOutputStream(null);
        // Writing a single byte should not raise NPE and should be stored internally.
        tos.write('A');
        assertEquals("A", tos.toString());
        assertArrayEquals(new byte[] { 'A' }, tos.toByteArray());
    }

    /**
     * Expert 2 – write(int) with a real target PrintStream.
     *
     * Checks that the byte is written both to the internal buffer and to the
     * supplied {@link PrintStream}. The target {@code PrintStream} itself wraps
     * a {@code ByteArrayOutputStream} so its content can be inspected.
     */
    @Test
    public void writeShouldDuplicateBytesToTargetAndInternalBuffer() throws IOException {
        ByteArrayOutputStream targetBytes = new ByteArrayOutputStream();
        PrintStream targetPS = new PrintStream(targetBytes, true, StandardCharsets.UTF_8.name());

        TeeOutputStream tos = new TeeOutputStream(targetPS);
        byte[] data = "Hello".getBytes(StandardCharsets.UTF_8);
        for (byte b : data) {
            tos.write(b);
        }

        // Verify internal collection
        assertEquals("Hello", tos.toString());
        assertArrayEquals(data, tos.toByteArray());

        // Verify that the same bytes reached the target PrintStream
        assertEquals("Hello", targetBytes.toString(StandardCharsets.UTF_8.name()));
    }

    /**
     * Expert 3 – write(int) edge case: only the low‑order eight bits are kept.
     *
     * The contract of {@link OutputStream#write(int)} states that only the
     * low 8 bits of the argument are written. This test writes a value outside
     * the byte range and checks that the stored byte corresponds to the low
     * eight bits (0xFF → -1 as signed byte, 0xFF as unsigned 255).
     */
    @Test
    public void writeShouldStoreOnlyLowByteOfIntArgument() throws IOException {
        TeeOutputStream tos = new TeeOutputStream(null);
        // 0x1AB → low byte 0xAB (171 decimal)
        tos.write(0x1AB);
        // Verify that only the low byte was stored.
        assertEquals("\u00AB", tos.toString()); // Unicode 0xAB is «
        assertArrayEquals(new byte[] { (byte) 0xAB }, tos.toByteArray());
    }

    /**
     * Additional test – multiple successive writes and toString() encoding.
     *
     * Ensures that {@code toString()} uses the platform default charset (as
     * delegated to {@link ByteArrayOutputStream#toString()}) and that
     * accumulated writes are reflected correctly.
     */
    @Test
    public void toStringShouldReflectAllWrittenDataInCorrectOrder() throws IOException {
        TeeOutputStream tos = new TeeOutputStream(null);
        tos.write('J');
        tos.write('u');
        tos.write('n');
        tos.write('e');
        tos.write(' ');
        tos.write('2');
        tos.write('5');

        // Expected string using default charset (UTF‑8 on most CI systems)
        String expected = "June 25";
        assertEquals(expected, tos.toString());
    }

    /**
     * Additional test – toByteArray returns a defensive copy.
     *
     * Confirms that modifications to the returned array do not affect the
     * internal buffer of the {@code TeeOutputStream}.
     */
    @Test
    public void toByteArrayShouldReturnCopyNotReference() throws IOException {
        TeeOutputStream tos = new TeeOutputStream(null);
        tos.write('X');
        byte[] copy = tos.toByteArray();
        // Mutate the returned array
        copy[0] = 'Y';
        // Internal state must stay unchanged
        assertEquals("X", tos.toString());
        assertArrayEquals(new byte[] { 'X' }, tos.toByteArray());
    }

    /**
     * Additional test – writing after the target PrintStream has been closed.
     *
     * The {@code TeeOutputStream} should continue to write to its internal
     * buffer even if the underlying {@code PrintStream} is closed, because
     * it does not manage the lifecycle of the supplied stream.
     */
    @Test
    public void writeShouldContinueAfterTargetPrintStreamClosed() throws IOException {
        ByteArrayOutputStream targetBytes = new ByteArrayOutputStream();
        PrintStream targetPS = new PrintStream(targetBytes, true, StandardCharsets.UTF_8.name());
        TeeOutputStream tos = new TeeOutputStream(targetPS);

        tos.write('A');
        targetPS.close(); // close the underlying stream
        tos.write('B');   // should still succeed for internal buffer

        // Internal buffer contains both bytes
        assertEquals("AB", tos.toString());

        // Target stream only received the first byte because it was closed before the second write
        assertEquals("A", targetBytes.toString(StandardCharsets.UTF_8.name()));
    }

    /**
     * Additional test – handling of zero (null) byte value.
     *
     * Verifies that writing a zero byte does not terminate the string early
     * and is correctly represented in the internal byte array.
     */
    @Test
    public void writeZeroByteShouldBeHandledCorrectly() throws IOException {
        TeeOutputStream tos = new TeeOutputStream(null);
        tos.write('A');
        tos.write(0); // zero byte
        tos.write('B');

        // toString stops at first null character in Java strings
        // Therefore we compare via toByteArray for exact content.
        byte[] expected = new byte[] { 'A', 0, 'B' };
        assertArrayEquals(expected, tos.toByteArray());
    }
}
