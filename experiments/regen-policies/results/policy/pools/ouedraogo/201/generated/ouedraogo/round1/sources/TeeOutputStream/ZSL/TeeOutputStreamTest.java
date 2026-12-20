package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.IOException;

/**
 * Comprehensive JUnit‑4 tests for {@link TeeOutputStream}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction with a non‑null {@link PrintStream}</li>
 *   <li>Construction with a {@code null} {@link PrintStream}</li>
 *   <li>Correct forwarding of written bytes to both the internal buffer and the target stream</li>
 *   <li>Accurate {@code toString()} and {@code toByteArray()} results for empty and populated streams</li>
 *   <li>Writing the full range of byte values (0‑255)</li>
 * </ul>
 */
public class TeeOutputStreamTest {

    /**
     * Verify that data written to the stream is stored internally
     * and also forwarded to the supplied {@link PrintStream}.
     */
    @Test
    public void testWriteWithNonNullPrintStream() throws IOException {
        // Capture what the target PrintStream receives
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        PrintStream target = new PrintStream(captured);

        TeeOutputStream tee = new TeeOutputStream(target);

        // Write a simple ASCII word
        tee.write('H');
        tee.write('e');
        tee.write('l');
        tee.write('l');
        tee.write('o');

        // Internal buffer should contain the same characters
        assertEquals("Hello", tee.toString());

        // The target PrintStream should have received exactly the same bytes
        assertEquals("Hello", captured.toString());

        // Verify the raw byte array
        byte[] expected = new byte[]{'H', 'e', 'l', 'l', 'o'};
        assertArrayEquals(expected, tee.toByteArray());
    }

    /**
     * Verify that the class behaves gracefully when the target {@link PrintStream}
     * is {@code null}. No exception should be thrown and only the internal buffer
     * should be populated.
     */
    @Test
    public void testWriteWithNullPrintStream() throws IOException {
        TeeOutputStream tee = new TeeOutputStream(null);

        tee.write('A');
        tee.write('B');
        tee.write('C');

        // Internal state must reflect the writes
        assertEquals("ABC", tee.toString());

        // No target stream – we only check the byte array
        byte[] expected = new byte[]{'A', 'B', 'C'};
        assertThat(tee.toByteArray(), equalTo(expected));
    }

    /**
     * An empty {@code TeeOutputStream} should report an empty string
     * and an empty byte array.
     */
    @Test
    public void testEmptyStream() {
        TeeOutputStream tee = new TeeOutputStream(null);

        assertEquals("", tee.toString());
        assertArrayEquals(new byte[0], tee.toByteArray());
    }

    /**
     * Write every possible byte value (0‑255) and verify that both the internal
     * buffer and the underlying {@link PrintStream} receive the exact same data.
     */
    @Test
    public void testWriteAllByteValues() throws IOException {
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        PrintStream target = new PrintStream(captured);
        TeeOutputStream tee = new TeeOutputStream(target);

        // Write each byte value once
        for (int i = 0; i < 256; i++) {
            tee.write(i);
        }

        // Verify internal buffer length and content
        byte[] internal = tee.toByteArray();
        assertEquals(256, internal.length);
        for (int i = 0; i < 256; i++) {
            assertEquals((byte) i, internal[i]);
        }

        // Verify that the target PrintStream received the identical bytes
        byte[] external = captured.toByteArray();
        assertArrayEquals(internal, external);
    }
}
