package ch.qos.logback.core.testUtil;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.testUtil.TeeOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.util.Arrays;

/**
 * JUnit 4 test suite for {@link TeeOutputStream}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods (constructor, {@code write(int)}, {@code toString()}, {@code toByteArray()}).</li>
 *   <li>Normal usage with a non‑null {@link PrintStream}.</li>
 *   <li>Behaviour when the target {@link PrintStream} is {@code null}.</li>
 *   <li>Edge cases such as writing values outside the 0‑255 range, large data volumes, and verifying that the internal buffer grows correctly.</li>
 * </ul>
 */
public class TeeOutputStreamTest {

    /**
     * Helper that creates a {@link PrintStream} backed by a {@link ByteArrayOutputStream}
     * so that we can inspect what the TeeOutputStream wrote to the target.
     */
    private static PrintStream createCapturePrintStream(ByteArrayOutputStream capture) {
        // Auto‑flush is not required for the tests; we just need a PrintStream that forwards bytes.
        return new PrintStream(capture, true);
    }

    /**
     * Test that a single byte written to TeeOutputStream is forwarded to the
     * target PrintStream and stored in the internal buffer.
     */
    @Test
    public void testWriteSingleByte_NonNullTarget() throws IOException {
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        PrintStream targetPS = createCapturePrintStream(targetCapture);
        TeeOutputStream tee = new TeeOutputStream(targetPS);

        int testByte = 0x41; // ASCII 'A'
        tee.write(testByte);

        // Verify that the target PrintStream received the same byte.
        assertArrayEquals(new byte[] { (byte) testByte }, targetCapture.toByteArray());

        // Verify that the internal buffer also contains the byte.
        assertEquals("A", tee.toString());
        assertArrayEquals(new byte[] { (byte) testByte }, tee.toByteArray());
    }

    /**
     * Test writing several bytes (including zero and max 0xFF) to a non‑null target.
     */
    @Test
    public void testWriteMultipleBytes_NonNullTarget() throws IOException {
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        PrintStream targetPS = createCapturePrintStream(targetCapture);
        TeeOutputStream tee = new TeeOutputStream(targetPS);

        int[] bytes = {0, 1, 127, 128, 255};
        for (int b : bytes) {
            tee.write(b);
        }

        byte[] expected = new byte[bytes.length];
        for (int i = 0; i < bytes.length; i++) {
            expected[i] = (byte) bytes[i];
        }

        // Target PrintStream should have received the same sequence.
        assertArrayEquals(expected, targetCapture.toByteArray());

        // Internal buffer checks.
        assertArrayEquals(expected, tee.toByteArray());
        assertEquals(new String(expected), tee.toString());
    }

    /**
     * Verify that TeeOutputStream works when the target PrintStream is {@code null}.
     * It should still collect data internally without throwing NullPointerException.
     */
    @Test
    public void testWriteWithNullTarget() throws IOException {
        TeeOutputStream tee = new TeeOutputStream(null);

        // Write a few bytes.
        tee.write('x');
        tee.write('y');
        tee.write('z');

        // No exception should be thrown and internal buffer should contain the data.
        assertEquals("xyz", tee.toString());
        assertArrayEquals(new byte[] {'x', 'y', 'z'}, tee.toByteArray());
    }

    /**
     * Test that {@code toString()} returns the string representation of the bytes
     * written so far, using the platform default charset (which is sufficient for
     * ASCII data used in the test).
     */
    @Test
    public void testToStringAfterWrites() throws IOException {
        TeeOutputStream tee = new TeeOutputStream(null);
        String data = "Hello, Tee!";
        for (char c : data.toCharArray()) {
            tee.write(c);
        }
        assertEquals(data, tee.toString());
    }

    /**
     * Test that {@code toByteArray()} returns a copy of the internal byte array.
     * Mutating the returned array must not affect subsequent calls.
     */
    @Test
    public void testToByteArrayImmutability() throws IOException {
        TeeOutputStream tee = new TeeOutputStream(null);
        tee.write('a');
        tee.write('b');
        byte[] firstCopy = tee.toByteArray();

        // Modify the returned array.
        firstCopy[0] = 'z';

        // The internal state must remain unchanged.
        assertArrayEquals(new byte[] {'a', 'b'}, tee.toByteArray());
    }

    /**
     * Edge case: writing an integer value outside the 0‑255 range.
     * Only the low‑order eight bits should be stored and forwarded.
     */
    @Test
    public void testWriteValueBeyondByteRange() throws IOException {
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        PrintStream targetPS = createCapturePrintStream(targetCapture);
        TeeOutputStream tee = new TeeOutputStream(targetPS);

        int outOfRange = 0x1AB; // 427 decimal -> low 8 bits = 0xAB (171)
        tee.write(outOfRange);

        byte expected = (byte) (outOfRange & 0xFF);
        assertArrayEquals(new byte[] { expected }, targetCapture.toByteArray());
        assertArrayEquals(new byte[] { expected }, tee.toByteArray());
        assertEquals(new String(new byte[] { expected }), tee.toString());
    }

    /**
     * Stress test: write a large number of bytes to ensure the internal
     * {@link ByteArrayOutputStream} grows correctly and that the target
     * receives the complete data.
     */
    @Test
    public void testLargeDataWrite() throws IOException {
        final int size = 10_000;
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        PrintStream targetPS = createCapturePrintStream(targetCapture);
        TeeOutputStream tee = new TeeOutputStream(targetPS);

        // Write a repeating pattern.
        for (int i = 0; i < size; i++) {
            tee.write(i % 256);
        }

        // Verify lengths.
        assertEquals(size, tee.toByteArray().length);
        assertEquals(size, targetCapture.size());

        // Verify a few random positions.
        byte[] internal = tee.toByteArray();
        byte[] external = targetCapture.toByteArray();
        assertEquals(internal[0], external[0]);
        assertEquals(internal[1234], external[1234]);
        assertEquals(internal[size - 1], external[size - 1]);
    }

    /**
     * Verify that the constructor correctly stores the supplied PrintStream,
     * even when it is {@code null}. This test accesses the package‑private field
     * via reflection to ensure the object state matches expectations.
     */
    @Test
    public void testConstructorStoresTargetPrintStream() throws Exception {
        PrintStream ps = new PrintStream(new ByteArrayOutputStream());
        TeeOutputStream teeNonNull = new TeeOutputStream(ps);
        TeeOutputStream teeNull = new TeeOutputStream(null);

        java.lang.reflect.Field field = TeeOutputStream.class.getDeclaredField("targetPS");
        field.setAccessible(true);
        assertSame(ps, field.get(teeNonNull));
        assertNull(field.get(teeNull));
    }
}
