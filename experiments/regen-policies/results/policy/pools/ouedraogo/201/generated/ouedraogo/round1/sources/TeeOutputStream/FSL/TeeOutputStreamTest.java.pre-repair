package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;

/**
 * Comprehensive JUnit4 tests for {@link TeeOutputStream}.
 *
 * The tests cover:
 * <ul>
 *   <li>Writing single bytes and verifying that both the internal {@code ByteArrayOutputStream}
 *       and the target {@code PrintStream} receive the same data.</li>
 *   <li>Behaviour when the target {@code PrintStream} is {@code null} (no NPE, data still collected).</li>
 *   <li>Correct conversion to {@code String} and {@code byte[]}.</li>
 *   <li>Edge‑case handling of byte values outside the 0‑255 range (only the low eight bits are used).</li>
 *   <li>Multiple sequential writes and the idempotence of {@code toString()} / {@code toByteArray()}.</li>
 * </ul>
 */
public class TeeOutputStreamTest {

    /**
     * Helper that creates a {@code TeeOutputStream} backed by a {@code PrintStream}
     * which writes into the supplied {@code ByteArrayOutputStream}.
     */
    private TeeOutputStream createWithTarget(ByteArrayOutputStream targetCapture) {
        PrintStream ps = new PrintStream(targetCapture, true); // autoFlush true for immediate writes
        return new TeeOutputStream(ps);
    }

    @Test
    public void writeSingleByteBothTargetsReceiveIt() throws IOException {
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        TeeOutputStream tee = createWithTarget(targetCapture);

        tee.write('A'); // ASCII 65

        // Verify internal buffer
        assertEquals("A", tee.toString());
        assertArrayEquals(new byte[] { 'A' }, tee.toByteArray());

        // Verify that the target PrintStream received the same byte
        assertEquals("A", targetCapture.toString());
    }

    @Test
    public void writeMultipleBytesSequentially() throws IOException {
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        TeeOutputStream tee = createWithTarget(targetCapture);

        String data = "Hello, TeeOutputStream!";
        for (char c : data.toCharArray()) {
            tee.write(c);
        }

        // Both internal and external representations must match the original string
        assertEquals(data, tee.toString());
        assertArrayEquals(data.getBytes(), tee.toByteArray());
        assertEquals(data, targetCapture.toString());
    }

    @Test
    public void writeByteValuesOutsideUnsignedRange() throws IOException {
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        TeeOutputStream tee = createWithTarget(targetCapture);

        // Write an int that is larger than a byte; only low 8 bits should be kept
        tee.write(0x1FF); // 511 -> low 8 bits = 0xFF = -1 (255 unsigned)
        tee.write(-5);    // low 8 bits = 0xFB = 251 unsigned

        byte[] expected = new byte[] { (byte) 0xFF, (byte) 0xFB };
        assertArrayEquals(expected, tee.toByteArray());
        assertArrayEquals(expected, targetCapture.toByteArray());

        // The string representation uses the platform default charset; for standard ASCII
        // the bytes above correspond to characters with code points 255 and 251.
        // We assert that the round‑trip via toString() yields the same bytes.
        assertArrayEquals(expected, tee.toString().getBytes());
    }

    @Test
    public void toStringAndToByteArrayAreConsistentAfterMultipleCalls() throws IOException {
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        TeeOutputStream tee = createWithTarget(targetCapture);

        String payload = "repeatable";
        for (int i = 0; i < 3; i++) {
            for (char c : payload.toCharArray()) {
                tee.write(c);
            }
        }

        String expectedString = payload.repeat(3);
        byte[] expectedBytes = expectedString.getBytes();

        // First call
        assertEquals(expectedString, tee.toString());
        assertArrayEquals(expectedBytes, tee.toByteArray());

        // Second call – should return the same data without alteration
        assertEquals(expectedString, tee.toString());
        assertArrayEquals(expectedBytes, tee.toByteArray());
    }

    @Test
    public void nullTargetPrintStreamDoesNotThrowAndStillCollectsData() throws IOException {
        TeeOutputStream tee = new TeeOutputStream(null);

        String data = "noTarget";
        for (char c : data.toCharArray()) {
            tee.write(c);
        }

        // No exception should have been thrown; internal buffer must contain the data
        assertEquals(data, tee.toString());
        assertArrayEquals(data.getBytes(), tee.toByteArray());
    }

    @Test
    public void writingAfterClosingTargetPrintStreamDoesNotAffectTee() throws IOException {
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(targetCapture);
        TeeOutputStream tee = new TeeOutputStream(ps);

        // Write initial data
        tee.write('X');
        ps.close(); // close the underlying PrintStream

        // Subsequent writes should still be captured internally without throwing
        tee.write('Y');

        // Internal buffer should contain both bytes
        assertEquals("XY", tee.toString());
        assertArrayEquals(new byte[] { 'X', 'Y' }, tee.toByteArray());

        // The target PrintStream was closed after the first write, so it only has the first byte
        assertEquals("X", targetCapture.toString());
    }

    @Test
    public void writeZeroByteAndVerifyOutput() throws IOException {
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        TeeOutputStream tee = createWithTarget(targetCapture);

        tee.write(0); // write a NUL byte

        // toString() will treat NUL as a character; we verify via byte array
        byte[] expected = new byte[] { 0 };
        assertArrayEquals(expected, tee.toByteArray());
        assertArrayEquals(expected, targetCapture.toByteArray());
    }

    @Test
    public void largeDataWriteDoesNotOverflowInternalBuffer() throws IOException {
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        TeeOutputStream tee = createWithTarget(targetCapture);

        // Write 10,000 'a' characters
        int count = 10_000;
        for (int i = 0; i < count; i++) {
            tee.write('a');
        }

        String expectedString = "a".repeat(count);
        assertEquals(expectedString, tee.toString());
        assertEquals(count, tee.toByteArray().length);
        assertEquals(count, targetCapture.size());
    }

    @Test
    public void toStringUsesPlatformDefaultCharsetConsistently() throws IOException {
        // The test simply ensures that toString() and toByteArray() are coherent.
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        TeeOutputStream tee = createWithTarget(targetCapture);

        String mixed = "áßçø"; // characters beyond basic ASCII
        for (char c : mixed.toCharArray()) {
            tee.write(c);
        }

        // Convert the internal byte array back to a string using the platform charset
        String reconstructed = new String(tee.toByteArray());
        assertEquals(mixed, reconstructed);
        assertEquals(mixed, tee.toString());
    }
}
