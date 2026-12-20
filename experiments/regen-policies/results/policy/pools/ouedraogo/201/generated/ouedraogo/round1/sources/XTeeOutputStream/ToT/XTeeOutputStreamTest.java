package ch.qos.logback.core.testUtil;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class XTeeOutputStreamTest {

    private ByteArrayOutputStream targetBaos;
    private PrintStream targetPrintStream;
    private XTeeOutputStream xtee;

    @Before
    public void setUp() {
        targetBaos = new ByteArrayOutputStream();
        targetPrintStream = new PrintStream(targetBaos);
        xtee = new XTeeOutputStream(targetPrintStream);
    }

    /**
     * Verify that the constructor correctly forwards the supplied PrintStream
     * to the superclass and that the internal state is initialised.
     */
    @Test
    public void constructor_initialState() {
        assertFalse("Closed flag must be false after construction", xtee.isClosed());
        // No data should be present in either buffer immediately after construction
        assertThat(xtee.toByteArray(), is(emptyArray()));
        assertThat(targetBaos.toByteArray(), is(emptyArray()));
    }

    /**
     * Write a single byte and verify that it appears in both the internal
     * ByteArrayOutputStream (exposed via toByteArray / toString) and in the
     * target PrintStream.
     */
    @Test
    public void write_singleByte_propagatesToBothBuffers() throws IOException {
        xtee.write('A'); // ASCII 65

        // Internal buffer
        assertArrayEquals(new byte[] { 'A' }, xtee.toByteArray());
        assertEquals("A", xtee.toString());

        // Target PrintStream buffer
        assertArrayEquals(new byte[] { 'A' }, targetBaos.toByteArray());
    }

    /**
     * Write a sequence of bytes using multiple write calls and verify that the
     * concatenated result is correct in both buffers.
     */
    @Test
    public void write_multipleBytes_accumulatesCorrectly() throws IOException {
        byte[] first = "Hello".getBytes("UTF-8");
        byte[] second = ", World!".getBytes("UTF-8");

        for (byte b : first) {
            xtee.write(b);
        }
        for (byte b : second) {
            xtee.write(b);
        }

        byte[] expected = "Hello, World!".getBytes("UTF-8");
        assertArrayEquals(expected, xtee.toByteArray());
        assertEquals("Hello, World!", xtee.toString());
        assertArrayEquals(expected, targetBaos.toByteArray());
    }

    /**
     * Ensure that calling close() sets the closed flag and that subsequent
     * writes throw an IOException (the behaviour of TeeOutputStream after close
     * is to delegate to the underlying PrintStream, which throws IOException
     * when closed).
     */
    @Test
    public void close_setsFlagAndPreventsFurtherWrites() throws IOException {
        assertFalse(xtee.isClosed());

        xtee.close();

        assertTrue("Closed flag must be true after close()", xtee.isClosed());

        // After close, writing should result in an IOException.
        // This is the contract of OutputStream.close() – further writes are illegal.
        try {
            xtee.write('X');
            fail("Expected IOException after closing the stream");
        } catch (IOException e) {
            // expected
        }
    }

    /**
     * Verify that data written before close is still present after close().
     */
    @Test
    public void close_preservesPreviouslyWrittenData() throws IOException {
        xtee.write('B');
        xtee.write('C');

        xtee.close();

        assertArrayEquals(new byte[] { 'B', 'C' }, xtee.toByteArray());
        assertEquals("BC", xtee.toString());
        assertArrayEquals(new byte[] { 'B', 'C' }, targetBaos.toByteArray());
    }

    /**
     * Edge case: writing the zero byte (value 0) should be handled like any other byte.
     */
    @Test
    public void write_zeroByte_isRecorded() throws IOException {
        xtee.write(0);

        assertArrayEquals(new byte[] { 0 }, xtee.toByteArray());
        assertEquals("\u0000", xtee.toString()); // String contains the null character
        assertArrayEquals(new byte[] { 0 }, targetBaos.toByteArray());
    }
}
