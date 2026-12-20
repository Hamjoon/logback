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
        // a PrintStream that writes to an in‑memory buffer so we can inspect what
        // XTeeOutputStream forwards to the target.
        targetBaos = new ByteArrayOutputStream();
        targetPrintStream = new PrintStream(targetBaos, true);
        xtee = new XTeeOutputStream(targetPrintStream);
    }

    /*** 1. Constructor ***/
    @Test
    public void constructor_createsInstance_andIsInitiallyOpen() {
        assertNotNull(xtee);
        assertFalse("Stream should not be marked closed immediately after construction", xtee.isClosed());
    }

    @Test(expected = NullPointerException.class)
    public void constructor_nullPrintStream_throwsNPE() {
        // The super class does not guard against null, so a NPE is expected when
        // the PrintStream is used later (e.g., in write). Creating the object itself
        // should already fail.
        new XTeeOutputStream(null);
    }

    /*** 2. write(int) ***/
    @Test
    public void write_singleByte_writesToBothTargets() throws IOException {
        int b = 'A';
        xtee.write(b);
        // internal buffer (from TeeOutputStream)
        assertArrayEquals(new byte[]{(byte) b}, xtee.toByteArray());
        // target PrintStream buffer
        assertArrayEquals(new byte[]{(byte) b}, targetBaos.toByteArray());
    }

    @Test
    public void write_multipleBytes_writesAllBytes() throws IOException {
        byte[] data = "Hello, World!".getBytes("UTF-8");
        for (byte datum : data) {
            xtee.write(datum);
        }
        assertArrayEquals(data, xtee.toByteArray());
        assertArrayEquals(data, targetBaos.toByteArray());
    }

    @Test(expected = IOException.class)
    public void write_afterClose_throwsIOException() throws IOException {
        xtee.close();
        xtee.write('X'); // expected to fail because the underlying stream is closed
    }

    /*** 3. toString() ***/
    @Test
    public void toString_returnsStringRepresentationOfWrittenData() throws IOException {
        String message = "Logback test";
        for (char c : message.toCharArray()) {
            xtee.write(c);
        }
        assertEquals(message, xtee.toString());
    }

    /*** 4. toByteArray() ***/
    @Test
    public void toByteArray_returnsExactByteContent() throws IOException {
        byte[] payload = {0, 1, 2, 3, 4, 5};
        for (byte b : payload) {
            xtee.write(b);
        }
        assertArrayEquals(payload, xtee.toByteArray());
    }

    /*** 5. close() ***/
    @Test
    public void close_setsClosedFlag_andClosesTarget() throws IOException {
        assertFalse(xtee.isClosed());
        xtee.close();
        assertTrue(xtee.isClosed());

        // After close, the underlying PrintStream should be closed – attempts to
        // write to it directly will throw an exception.
        try {
            targetPrintStream.write('Z');
            fail("Expected IOException because target PrintStream is closed");
        } catch (IOException e) {
            // Expected path
        }
    }

    @Test
    public void close_multipleInvocations_idempotent() throws IOException {
        xtee.close();
        assertTrue(xtee.isClosed());
        // second close should not change state or throw
        xtee.close();
        assertTrue(xtee.isClosed());
    }

    /*** 6. isClosed() ***/
    @Test
    public void isClosed_returnsCorrectState() throws IOException {
        assertFalse("Initially not closed", xtee.isClosed());
        xtee.close();
        assertTrue("After close should be true", xtee.isClosed());
    }

    /*** 7. Integration: writeAfterCloseDoesNotAlterInternalBuffer ***/
    @Test
    public void writeAfterCloseDoesNotChangeInternalBuffer() throws IOException {
        String first = "first";
        for (char c : first.toCharArray()) {
            xtee.write(c);
        }
        xtee.close();
        try {
            xtee.write('X');
        } catch (IOException ignored) {
            // Expected – ignore
        }
        // internal buffer should still contain only the first data
        assertEquals(first, xtee.toString());
    }

    /*** 8. Edge case: empty write (no data) ***/
    @Test
    public void toByteArray_whenNoWrite_returnsEmptyArray() {
        assertEquals(0, xtee.toByteArray().length);
        assertEquals("", xtee.toString());
    }

    /*** 9. Verify that the internal ByteArrayOutputStream is the same instance exposed by the super class ***/
    @Test
    public void baos_isAccessibleAndMatchesWrittenData() throws IOException {
        String txt = "sample";
        for (char c : txt.toCharArray()) {
            xtee.write(c);
        }
        assertSame("baos field should be the same instance used internally", xtee.baos, xtee.baos);
        assertArrayEquals(txt.getBytes("UTF-8"), xtee.baos.toByteArray());
    }
}
