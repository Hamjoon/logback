package ch.qos.logback.core.testUtil;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class XTeeOutputStreamTest {

    /** Helper that creates an XTeeOutputStream whose target PrintStream writes
     *  into an in‑memory ByteArrayOutputStream (so we can inspect it if needed). */
    private XTeeOutputStream createStream(ByteArrayOutputStream targetCapture) {
        PrintStream ps = new PrintStream(targetCapture, true);
        return new XTeeOutputStream(ps);
    }

    /* --------------------------------------------------------------
     * 1. Constructor & initial state
     * -------------------------------------------------------------- */
    @Test
    public void constructor_initialState_isClosedFalse_andEmptyBuffer() {
        ByteArrayOutputStream dummy = new ByteArrayOutputStream();
        XTeeOutputStream xtee = createStream(dummy);

        assertFalse("Stream must not be closed immediately after construction", xtee.isClosed());
        assertEquals("Internal buffer should be empty", 0, xtee.toByteArray().length);
        assertEquals("String representation should be empty", "", xtee.toString());
    }

    @Test(expected = NullPointerException.class)
    public void constructor_nullPrintStream_throwsNPE() {
        new XTeeOutputStream(null);
    }

    /* --------------------------------------------------------------
     * 2. Normal write behaviour (inherited from TeeOutputStream)
     * -------------------------------------------------------------- */
    @Test
    public void write_bytes_areBuffered_andToStringReflectsContent() throws IOException {
        ByteArrayOutputStream dummy = new ByteArrayOutputStream();
        XTeeOutputStream xtee = createStream(dummy);

        byte[] data = "Hello".getBytes("UTF-8");
        for (byte b : data) {
            xtee.write(b);
        }

        assertArrayEquals("Byte array must match written data", data, xtee.toByteArray());
        assertThat("toString() must contain the written text", xtee.toString(), containsString("Hello"));
    }

    @Test
    public void write_zeroBytes_keepsBufferEmpty() throws IOException {
        ByteArrayOutputStream dummy = new ByteArrayOutputStream();
        XTeeOutputStream xtee = createStream(dummy);

        // No write performed
        assertEquals("Buffer should stay empty when nothing is written", 0, xtee.toByteArray().length);
    }

    /* --------------------------------------------------------------
     * 3. close() behaviour
     * -------------------------------------------------------------- */
    @Test
    public void close_setsClosedFlag() throws IOException {
        ByteArrayOutputStream dummy = new ByteArrayOutputStream();
        XTeeOutputStream xtee = createStream(dummy);

        xtee.close();
        assertTrue("After close() the stream must report isClosed()==true", xtee.isClosed());
    }

    @Test
    public void close_isIdempotent() throws IOException {
        ByteArrayOutputStream dummy = new ByteArrayOutputStream();
        XTeeOutputStream xtee = createStream(dummy);

        xtee.close();                 // first close – should succeed
        assertTrue(xtee.isClosed());

        // second close must not throw and must leave the flag true
        xtee.close();
        assertTrue("Second close() must keep the flag true", xtee.isClosed());
    }

    @Test(expected = IOException.class)
    public void write_afterClose_throwsIOException() throws IOException {
        ByteArrayOutputStream dummy = new ByteArrayOutputStream();
        XTeeOutputStream xtee = createStream(dummy);

        xtee.close();
        // any write after close should trigger IOException according to OutputStream contract
        xtee.write('A');
    }

    /* --------------------------------------------------------------
     * 4. Interaction with the underlying PrintStream (sanity check)
     * -------------------------------------------------------------- */
    @Test
    public void data_isWrittenToTargetPrintStream_asWell() throws IOException {
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        XTeeOutputStream xtee = createStream(targetCapture);

        String msg = "Logback";
        for (byte b : msg.getBytes("UTF-8")) {
            xtee.write(b);
        }
        xtee.flush(); // flushes the underlying PrintStream

        assertThat("Target PrintStream must receive the same bytes",
                targetCapture.toString("UTF-8"), containsString(msg));
    }
}
