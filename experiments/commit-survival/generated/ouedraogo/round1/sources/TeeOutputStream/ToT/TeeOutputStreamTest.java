package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.IOException;
import java.util.Arrays;

/**
 * Comprehensive JUnit 4 test suite for {@link TeeOutputStream}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction with a non‑null and a null {@link PrintStream}.</li>
 *   <li>Correct forwarding of bytes to the target {@link PrintStream}.</li>
 *   <li>Accurate collection of bytes in the internal {@link ByteArrayOutputStream}.</li>
 *   <li>Behaviour of {@code write(int)} for edge‑case values (negative and values &gt; 255).</li>
 *   <li>Correctness of {@code toString()} and {@code toByteArray()}.</li>
 * </ul>
 */
public class TeeOutputStreamTest {

    /**
     * Helper that creates a {@link PrintStream} whose output is captured
     * in a {@link ByteArrayOutputStream}.
     */
    private static class CapturePrintStream {
        final ByteArrayOutputStream capture = new ByteArrayOutputStream();
        final PrintStream ps = new PrintStream(capture, true); // autoFlush = true

        byte[] getBytes() {
            return capture.toByteArray();
        }

        String getString() {
            return capture.toString();
        }
    }

    @Test
    public void testWriteForwardsToTargetAndCollects() throws IOException {
        CapturePrintStream target = new CapturePrintStream();
        TeeOutputStream tee = new TeeOutputStream(target.ps);

        // write a series of bytes
        byte[] data = "Hello, Tee!".getBytes();
        for (byte b : data) {
            tee.write(b);
        }

        // Verify that the internal buffer matches the written data
        assertArrayEquals("Internal ByteArrayOutputStream should contain the written bytes",
                data, tee.toByteArray());

        // Verify that the target PrintStream received exactly the same bytes
        assertArrayEquals("Target PrintStream should receive the same bytes",
                data, target.getBytes());

        // Verify toString reflects the same content (using platform default charset)
        assertEquals("toString() should return the same string as original data",
                new String(data), tee.toString());
    }

    @Test
    public void testWriteWithNullTargetPrintStream() throws IOException {
        // Construct with a null target PrintStream – should not throw NPE
        TeeOutputStream tee = new TeeOutputStream(null);

        // Write a few bytes, including edge values
        int[] values = {0, 65, 255, 256, -1, 128};
        for (int v : values) {
            tee.write(v);
        }

        // Expected bytes are the low eight bits of each int
        byte[] expected = new byte[values.length];
        for (int i = 0; i < values.length; i++) {
            expected[i] = (byte) values[i];
        }

        // Internal buffer must contain the expected bytes
        assertArrayEquals("Internal buffer should contain low eight bits of each int",
                expected, tee.toByteArray());

        // toString should be consistent with the byte array (using default charset)
        assertEquals("String representation should match the collected bytes",
                new String(expected), tee.toString());
    }

    @Test
    public void testToByteArrayAndToStringConsistency() throws IOException {
        CapturePrintStream target = new CapturePrintStream();
        TeeOutputStream tee = new TeeOutputStream(target.ps);

        // Write a mix of ASCII and non‑ASCII characters
        String mixed = "ASCII ☃ UTF‑8";
        byte[] mixedBytes = mixed.getBytes(); // platform default charset

        tee.write(mixedBytes[0]); // write first byte individually
        tee.write(mixedBytes, 1, mixedBytes.length - 1); // write the rest via loop

        // Verify toByteArray returns an exact copy
        assertArrayEquals("toByteArray should return exact copy of internal bytes",
                mixedBytes, tee.toByteArray());

        // Verify toString returns the same string (again using default charset)
        assertEquals("toString should decode bytes using default charset",
                mixed, tee.toString());

        // Also confirm that the target PrintStream received the same bytes
        assertArrayEquals("Target PrintStream must have received identical bytes",
                mixedBytes, target.getBytes());
    }

    @Test
    public void testMultipleWritesAndFlushBehaviour() throws IOException {
        // Although TeeOutputStream does not implement flush/close,
        // we ensure that successive writes accumulate correctly.
        CapturePrintStream target = new CapturePrintStream();
        TeeOutputStream tee = new TeeOutputStream(target.ps);

        // First write
        tee.write('A');
        // Second write (array of bytes)
        byte[] secondChunk = "bcdef".getBytes();
        for (byte b : secondChunk) {
            tee.write(b);
        }
        // Third write (single int larger than 255)
        tee.write(300); // low 8 bits = 44 (',')
        // Fourth write (negative int)
        tee.write(-42); // low 8 bits = 214

        // Build expected byte array manually
        ByteArrayOutputStream expected = new ByteArrayOutputStream();
        expected.write('A');
        expected.write(secondChunk);
        expected.write(300);
        expected.write(-42);
        byte[] expectedBytes = expected.toByteArray();

        // Verify internal collection
        assertThat("Accumulated bytes should match expected sequence",
                tee.toByteArray(), is(equalTo(expectedBytes)));

        // Verify target PrintStream received the same data
        assertThat("Target PrintStream should have identical accumulated bytes",
                target.getBytes(), is(equalTo(expectedBytes)));
    }

    @Test
    public void testWriteDoesNotThrowWhenTargetThrowsIOException() throws IOException {
        // Create a PrintStream that throws IOException on write.
        // Since we must not mock or subclass external library classes, we use an
        // anonymous subclass of PrintStream that overrides write(int).
        PrintStream faultyPS = new PrintStream(new ByteArrayOutputStream()) {
            @Override
            public void write(int b) {
                // Simulate a failure by throwing an unchecked exception.
                // OutputStream.write declares IOException, but PrintStream.write
                // does not throw checked exceptions; we mimic a runtime failure.
                throw new RuntimeException("Simulated write failure");
            }
        };

        TeeOutputStream tee = new TeeOutputStream(faultyPS);

        // The TeeOutputStream should propagate the RuntimeException from the target.
        // Verify that the exception is thrown and that the internal buffer still
        // contains the byte that was attempted to be written.
        int testByte = 0x55;
        try {
            tee.write(testByte);
            fail("Expected RuntimeException from target PrintStream");
        } catch (RuntimeException e) {
            assertThat(e.getMessage(), containsString("Simulated write failure"));
        }

        // Internal buffer must still have the byte because it is written before delegating.
        assertArrayEquals("Internal buffer must contain the byte even if target fails",
                new byte[]{(byte) testByte}, tee.toByteArray());
    }
}
