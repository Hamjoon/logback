package ch.qos.logback.core.testUtil;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class XTeeOutputStreamTest {

    /**
     * Helper method to create an XTeeOutputStream that writes to an in‑memory
     * PrintStream backed by a ByteArrayOutputStream.
     */
    private XTeeOutputStream createStream(ByteArrayOutputStream capture) {
        PrintStream ps = new PrintStream(capture, true);
        return new XTeeOutputStream(ps);
    }

    // -------------------------------------------------------------------------
    //  Public methods of XTeeOutputStream (extracted)
    // -------------------------------------------------------------------------
    // 1. XTeeOutputStream(PrintStream targetPS)
    // 2. void close() throws IOException
    // 3. boolean isClosed()
    // -------------------------------------------------------------------------

    @Test
    public void constructor_shouldCreateInstance_andNotBeClosed() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        XTeeOutputStream xtee = new XTeeOutputStream(new PrintStream(baos));
        assertNotNull("Instance should be created", xtee);
        assertFalse("New stream must not be closed", xtee.isClosed());
    }

    @Test(expected = NullPointerException.class)
    public void constructor_nullPrintStream_shouldThrowNPE() {
        new XTeeOutputStream(null);
    }

    @Test
    public void isClosed_beforeClose_returnsFalse() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        XTeeOutputStream xtee = new XTeeOutputStream(new PrintStream(baos));
        assertFalse(xtee.isClosed());
    }

    @Test
    public void close_setsClosedFlag_andCanBeCalledMultipleTimes() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        XTeeOutputStream xtee = new XTeeOutputStream(new PrintStream(baos));

        // first close
        xtee.close();
        assertTrue("After first close the flag must be true", xtee.isClosed());

        // second close – should be idempotent and not throw
        xtee.close();
        assertTrue("Flag must stay true after second close", xtee.isClosed());
    }

    @Test
    public void write_thenToString_andToByteArray_reflectWrittenData() throws IOException {
        ByteArrayOutputStream capture = new ByteArrayOutputStream();
        XTeeOutputStream xtee = createStream(capture);

        String testData = "Hello XTee!";
        byte[] bytes = testData.getBytes("UTF-8");

        // write each byte using the inherited write(int) method
        for (byte b : bytes) {
            xtee.write(b);
        }

        // verify the internal ByteArrayOutputStream (exposed via inheritance)
        assertArrayEquals("Byte array should match written data",
                bytes, xtee.toByteArray());

        assertEquals("toString() should return the written string",
                testData, xtee.toString());

        // also verify that the wrapped PrintStream received the same bytes
        assertArrayEquals("Underlying PrintStream should receive identical data",
                bytes, capture.toByteArray());
    }

    @Test(expected = IOException.class)
    public void write_afterClose_shouldThrowIOException() throws IOException {
        ByteArrayOutputStream capture = new ByteArrayOutputStream();
        XTeeOutputStream xtee = createStream(capture);
        xtee.close();
        // According to OutputStream contract, writing after close may throw IOException.
        // TeeOutputStream delegates to its internal ByteArrayOutputStream, which throws
        // IOException when closed. We assert that behaviour here.
        xtee.write('a');
    }

    @Test
    public void close_withoutWriting_shouldNotThrow_andIsClosedTrue() throws IOException {
        ByteArrayOutputStream capture = new ByteArrayOutputStream();
        XTeeOutputStream xtee = createStream(capture);
        // No write operations performed
        xtee.close();
        assertTrue("Stream must be marked closed even if no data written", xtee.isClosed());
        // toByteArray should be empty
        assertThat("Byte array should be empty", xtee.toByteArray(), is(emptyArray()));
    }
}
