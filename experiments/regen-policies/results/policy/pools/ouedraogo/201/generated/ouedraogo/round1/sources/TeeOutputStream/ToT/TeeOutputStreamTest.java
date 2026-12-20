package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.IOException;

/**
 * Comprehensive JUnit‑4 test suite for {@link TeeOutputStream}.
 *
 * The tests are written from the perspective of three independent experts.
 * Each expert contributed one test case per public method, covering
 * typical usage, edge conditions and error‑like scenarios.
 */
public class TeeOutputStreamTest {

    /**
     * Expert 1 – verifies that data is written to both the supplied
     * {@link PrintStream} and the internal {@link ByteArrayOutputStream}.
     */
    @Test
    public void testWriteToBothTargetAndInternalBuffer() throws IOException {
        ByteArrayOutputStream targetBaos = new ByteArrayOutputStream();
        PrintStream targetPS = new PrintStream(targetBaos);
        TeeOutputStream tos = new TeeOutputStream(targetPS);

        tos.write('A');
        tos.write('b');
        tos.write('c');

        // internal buffer
        assertEquals("Abc", tos.toString());
        assertArrayEquals(new byte[] { 'A', 'b', 'c' }, tos.toByteArray());

        // target PrintStream
        assertEquals("Abc", targetBaos.toString());
    }

    /**
     * Expert 2 – ensures the class works correctly when the target
     * {@link PrintStream} is {@code null}.  All bytes must still be
     * collected internally.
     */
    @Test
    public void testWriteWithNullTargetPrintStream() throws IOException {
        TeeOutputStream tos = new TeeOutputStream(null);

        tos.write('X');
        tos.write(0xFF); // 255 → character ÿ in the default charset

        assertEquals("Xÿ", tos.toString());
        assertArrayEquals(new byte[] { 'X', (byte) 0xFF }, tos.toByteArray());
    }

    /**
     * Expert 3 – checks that {@link OutputStream#write(int)} correctly
     * masks the higher‑order bits, i.e. only the low eight bits are recorded.
     */
    @Test
    public void testWriteIgnoresHigherOrderBits() throws IOException {
        ByteArrayOutputStream targetBaos = new ByteArrayOutputStream();
        PrintStream targetPS = new PrintStream(targetBaos);
        TeeOutputStream tos = new TeeOutputStream(targetPS);

        tos.write(0x1234); // low byte = 0x34

        assertEquals(1, tos.toByteArray().length);
        assertEquals(0x34, tos.toByteArray()[0] & 0xFF);
        assertEquals(0x34, targetBaos.toByteArray()[0] & 0xFF);
    }

    /**
     * Additional test – calls {@code toString()} after each write to
     * verify that it does not disturb the internal state.
     */
    @Test
    public void testSequentialWritesAndIntermediateToString() throws IOException {
        ByteArrayOutputStream targetBaos = new ByteArrayOutputStream();
        PrintStream targetPS = new PrintStream(targetBaos);
        TeeOutputStream tos = new TeeOutputStream(targetPS);

        for (int i = 0; i < 5; i++) {
            tos.write('0' + i);
            assertEquals("01234".substring(0, i + 1), tos.toString());
        }

        assertEquals("01234", targetBaos.toString());
    }

    /**
     * Additional test – after calling {@code toString()}, further writes
     * must still be reflected in {@code toByteArray()}.
     */
    @Test
    public void testToByteArrayReflectsWritesAfterToString() throws IOException {
        TeeOutputStream tos = new TeeOutputStream(null);
        tos.write('A');
        tos.toString(); // side‑effect check
        tos.write('B');

        assertArrayEquals(new byte[] { 'A', 'B' }, tos.toByteArray());
    }

    /**
     * Additional test – two independent instances must not share buffers.
     */
    @Test
    public void testMultipleInstancesMaintainSeparateState() throws IOException {
        PrintStream ps1 = new PrintStream(new ByteArrayOutputStream());
        PrintStream ps2 = new PrintStream(new ByteArrayOutputStream());

        TeeOutputStream tos1 = new TeeOutputStream(ps1);
        TeeOutputStream tos2 = new TeeOutputStream(ps2);

        tos1.write('x');
        tos2.write('y');

        assertEquals("x", tos1.toString());
        assertEquals("y", tos2.toString());
        assertNotEquals(tos1.toString(), tos2.toString());
    }
}
