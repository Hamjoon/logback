package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;

public class XTeeOutputStreamTest {

    /**
     * Helper creates a XTeeOutputStream that writes to an in‑memory PrintStream.
     */
    private XTeeOutputStream createStream(ByteArrayOutputStream backing) {
        PrintStream ps = new PrintStream(backing);
        return new XTeeOutputStream(ps);
    }

    /* --------------------------------------------------------------------- */
    /*  Public method list (extracted from XTeeOutputStream and its parent)   */
    /* --------------------------------------------------------------------- */
    // public XTeeOutputStream(PrintStream targetPS)
    // public void close() throws IOException
    // public boolean isClosed()
    // public void write(int b) throws IOException          // inherited from TeeOutputStream
    // public String toString()                           // inherited from TeeOutputStream
    // public byte[] toByteArray()                        // inherited from TeeOutputStream

    /* --------------------------------------------------------------------- */
    /*  Basic functionality tests                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConstructorAndInitialClosedFlag() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        XTeeOutputStream xtee = createStream(baos);
        assertNotNull("XTeeOutputStream instance should be created", xtee);
        assertFalse("Stream must not be closed immediately after construction", xtee.isClosed());
    }

    @Test
    public void testWriteSingleByte() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        XTeeOutputStream xtee = createStream(baos);

        xtee.write('A');   // write ASCII 65
        xtee.flush();

        assertEquals("Single byte written should be reflected in underlying PrintStream",
                "A", baos.toString());
        assertEquals("toString() of XTeeOutputStream should match written data",
                "A", xtee.toString());
        assertArrayEquals("toByteArray() should contain the correct byte",
                new byte[] { 'A' }, xtee.toByteArray());
    }

    @Test
    public void testWriteMultipleBytesAndToString() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        XTeeOutputStream xtee = createStream(baos);

        String message = "Hello, XTee!";
        byte[] bytes = message.getBytes("UTF-8");
        for (byte b : bytes) {
            xtee.write(b);
        }
        xtee.flush();

        assertEquals("Underlying PrintStream must contain the full message",
                message, baos.toString("UTF-8"));
        assertEquals("XTeeOutputStream.toString() must return the same message",
                message, xtee.toString());
        assertArrayEquals("XTeeOutputStream.toByteArray() must match the byte representation",
                bytes, xtee.toByteArray());
    }

    @Test
    public void testCloseSetsClosedFlag() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        XTeeOutputStream xtee = createStream(baos);

        assertFalse("Initially not closed", xtee.isClosed());
        xtee.close();
        assertTrue("After close() the closed flag must be true", xtee.isClosed());
    }

    /* --------------------------------------------------------------------- */
    /*  Edge‑case / exception handling tests                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testWriteAfterCloseThrowsIOException() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        XTeeOutputStream xtee = createStream(baos);
        xtee.close();

        try {
            xtee.write('X');
            fail("Expected IOException when writing after close()");
        } catch (IOException e) {
            // Expected path – the underlying TeeOutputStream closes its target PrintStream.
            assertThat(e.getMessage(), anyOf(nullValue(), notNullValue()));
        }
    }

    @Test
    public void testCloseIdempotent() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        XTeeOutputStream xtee = createStream(baos);
        xtee.close();
        // second close should not change state nor throw
        xtee.close();
        assertTrue("Closed flag stays true after second close()", xtee.isClosed());
    }

    @Test
    public void testWriteWithNegativeIntWritesLowByte() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        XTeeOutputStream xtee = createStream(baos);

        // -1 in int is 0xFFFFFFFF, low‑order byte is 0xFF (255)
        xtee.write(-1);
        xtee.flush();

        byte[] expected = new byte[] { (byte) 0xFF };
        assertArrayEquals("Negative int should be masked to low-order byte", expected, xtee.toByteArray());
        assertEquals("String representation of 0xFF should be a single character with code 255",
                new String(expected, "ISO-8859-1"), xtee.toString());
    }

    @Test
    public void testConstructorWithNullPrintStreamThrowsNullPointerException() {
        try {
            new XTeeOutputStream(null);
            fail("Expected NullPointerException when passing null PrintStream to constructor");
        } catch (NullPointerException e) {
            // Expected – the super class stores the targetPS and will NPE on use.
        }
    }

    @Test
    public void testToStringOnEmptyStream() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        XTeeOutputStream xtee = createStream(baos);
        assertEquals("Empty stream should return empty string", "", xtee.toString());
        assertArrayEquals("Empty stream byte array should be zero length", new byte[0], xtee.toByteArray());
    }
}
