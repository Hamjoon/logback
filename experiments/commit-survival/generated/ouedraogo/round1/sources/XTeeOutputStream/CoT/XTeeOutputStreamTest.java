package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;

/**
 * Unit tests for {@link XTeeOutputStream}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API discovery</li>
 *   <li>Basic functional behaviour of each public method</li>
 *   <li>Edge‑case handling (null arguments, repeated close, etc.)</li>
 * </ul>
 */
public class XTeeOutputStreamTest {

    /** --------------------------------------------------------------------
     *  1.  Public methods of XTeeOutputStream (including inherited ones)
     *  --------------------------------------------------------------------
     *
     *  - {@code public XTeeOutputStream(PrintStream targetPS)}
     *  - {@code public void close() throws IOException}
     *  - {@code public boolean isClosed()}
     *
     *  Inherited from {@link TeeOutputStream}:
     *  - {@code public void write(int b) throws IOException}
     *  - {@code public String toString()}
     *  - {@code public byte[] toByteArray()}
     */

    /** --------------------------------------------------------------------
     *  2.  Basic functionality tests
     *  --------------------------------------------------------------------
     */

    @Test
    public void testConstructorCreatesInstance() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos);
        XTeeOutputStream xtee = new XTeeOutputStream(ps);
        assertNotNull("Instance should be created", xtee);
    }

    @Test
    public void testIsClosedInitiallyFalse() {
        XTeeOutputStream xtee = new XTeeOutputStream(new PrintStream(new ByteArrayOutputStream()));
        assertFalse("Stream should not be closed immediately after construction", xtee.isClosed());
    }

    @Test
    public void testCloseSetsClosedTrue() throws IOException {
        XTeeOutputStream xtee = new XTeeOutputStream(new PrintStream(new ByteArrayOutputStream()));
        assertFalse(xtee.isClosed());
        xtee.close();
        assertTrue("After close() the stream must report closed", xtee.isClosed());
    }

    @Test
    public void testWriteAndToByteArray() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        XTeeOutputStream xtee = new XTeeOutputStream(new PrintStream(baos));

        xtee.write('A'); // 65
        xtee.write('b'); // 98
        byte[] result = xtee.toByteArray();

        assertArrayEquals("Byte array should contain the written bytes", new byte[]{'A', 'b'}, result);
    }

    @Test
    public void testWriteMultipleBytesAndToString() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        XTeeOutputStream xtee = new XTeeOutputStream(new PrintStream(baos));

        String payload = "Hello, XTee!";
        for (char c : payload.toCharArray()) {
            xtee.write(c);
        }

        assertEquals("toString() should reflect written characters", payload, xtee.toString());
        assertArrayEquals("toByteArray() should match the payload bytes",
                payload.getBytes(), xtee.toByteArray());
    }

    @Test
    public void testCloseMultipleTimesIdempotent() throws IOException {
        XTeeOutputStream xtee = new XTeeOutputStream(new PrintStream(new ByteArrayOutputStream()));
        xtee.close(); // first close
        assertTrue(xtee.isClosed());

        // second close should not change the state or throw
        xtee.close();
        assertTrue("Second close() must keep the stream reported as closed", xtee.isClosed());
    }

    /** --------------------------------------------------------------------
     *  3.  Edge‑case and exception handling tests
     *  --------------------------------------------------------------------
     */

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullPrintStreamThrowsNPE() {
        // The superclass does not guard against null; a NPE is expected when
        // TeeOutputStream attempts to use the PrintStream.
        new XTeeOutputStream(null);
    }

    @Test
    public void testWriteAfterCloseThrowsIOExceptionOrNoop() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        XTeeOutputStream xtee = new XTeeOutputStream(new PrintStream(baos));

        try {
            xtee.close();
        } catch (IOException e) {
            fail("close() should not throw in this test scenario");
        }

        try {
            xtee.write('X');
            // If no exception is thrown, verify that the write had no effect.
            assertEquals("No data should be written after close", 0, xtee.toByteArray().length);
        } catch (IOException e) {
            // Acceptable – the contract of OutputStream permits IOException after close.
            assertThat(e, instanceOf(IOException.class));
        }
    }

    @Test
    public void testWriteWithBoundaryValues() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        XTeeOutputStream xtee = new XTeeOutputStream(new PrintStream(baos));

        // Write the minimum and maximum byte values (0 and 255)
        xtee.write(0);
        xtee.write(255);

        byte[] expected = new byte[]{0, (byte) 255};
        assertArrayEquals("Boundary byte values must be stored correctly", expected, xtee.toByteArray());
    }
}
