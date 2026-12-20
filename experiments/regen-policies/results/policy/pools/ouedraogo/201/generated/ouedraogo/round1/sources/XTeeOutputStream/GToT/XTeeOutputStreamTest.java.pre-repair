package ch.qos.logback.core.testUtil;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class XTeeOutputStreamTest {

    /** Helper that creates a PrintStream backed by a ByteArrayOutputStream */
    private static class PrintStreamHolder {
        final ByteArrayOutputStream baos = new ByteArrayOutputStream();
        final PrintStream ps = new PrintStream(baos, true); // autoFlush
    }

    /* -------------------------------------------------------
     *  1. Constructor tests
     * -----------------------------------------------------*/

    @Test
    public void constructorCreatesWorkingStream() throws IOException {
        PrintStreamHolder holder = new PrintStreamHolder();
        XTeeOutputStream xtee = new XTeeOutputStream(holder.ps);

        // basic write – should appear in both the internal baos and the target PS
        xtee.write('A');               // ASCII 65
        xtee.flush();                  // ensure data is pushed to the target PrintStream

        // verify internal buffer
        assertEquals("A", xtee.toString());
        assertArrayEquals(new byte[]{'A'}, xtee.toByteArray());

        // verify target PrintStream received the same data
        assertEquals("A", holder.baos.toString("UTF-8"));
    }

    @Test(expected = NullPointerException.class)
    public void constructorRejectsNullPrintStream() {
        // The superclass TeeOutputStream will dereference the PrintStream,
        // leading to a NPE. We assert that the exception propagates.
        new XTeeOutputStream(null);
    }

    /* -------------------------------------------------------
     *  2. isClosed() tests
     * -----------------------------------------------------*/

    @Test
    public void isClosedReflectsCurrentState() throws IOException {
        PrintStreamHolder holder = new PrintStreamHolder();
        XTeeOutputStream xtee = new XTeeOutputStream(holder.ps);

        assertFalse("Initially the stream must not be closed", xtee.isClosed());

        xtee.close();
        assertTrue("After close() the stream must report closed", xtee.isClosed());
    }

    /* -------------------------------------------------------
     *  3. close() tests – normal and edge cases
     * -----------------------------------------------------*/

    @Test
    public void closeSetsFlagAndClosesUnderlyingStream() throws IOException {
        PrintStreamHolder holder = new PrintStreamHolder();
        XTeeOutputStream xtee = new XTeeOutputStream(holder.ps);

        xtee.write('x');
        xtee.close();

        assertTrue(xtee.isClosed());

        // After close, the target PrintStream should also be closed – writing to it
        // throws an IOException. Since PrintStream swallows IOException, we check
        // the XTeeOutputStream itself.
        try {
            xtee.write('y');
            fail("Expected IOException when writing after close()");
        } catch (IOException expected) {
            // expected path
        }
    }

    @Test
    public void closeCanBeCalledMultipleTimesWithoutException() throws IOException {
        PrintStreamHolder holder = new PrintStreamHolder();
        XTeeOutputStream xtee = new XTeeOutputStream(holder.ps);

        xtee.close();   // first close
        assertTrue(xtee.isClosed());

        // second close – should be a no‑op and must not throw
        xtee.close();
        assertTrue(xtee.isClosed());
    }

    /* -------------------------------------------------------
     *  4. Write edge cases
     * -----------------------------------------------------*/

    @Test
    public void writeZeroByteIsHandledCorrectly() throws IOException {
        PrintStreamHolder holder = new PrintStreamHolder();
        XTeeOutputStream xtee = new XTeeOutputStream(holder.ps);

        xtee.write(0); // null byte
        xtee.flush();

        assertArrayEquals(new byte[]{0}, xtee.toByteArray());
        assertArrayEquals(new byte[]{0}, holder.baos.toByteArray());
    }

    @Test
    public void writeLargeByteArrayIsFullyCaptured() throws IOException {
        PrintStreamHolder holder = new PrintStreamHolder();
        XTeeOutputStream xtee = new XTeeOutputStream(holder.ps);

        byte[] data = new byte[1024];
        for (int i = 0; i < data.length; i++) {
            data[i] = (byte) (i % 256);
        }

        // write each byte individually (the API only provides write(int))
        for (byte b : data) {
            xtee.write(b & 0xFF);
        }
        xtee.flush();

        assertArrayEquals(data, xtee.toByteArray());
        assertArrayEquals(data, holder.baos.toByteArray());
    }

    /* -------------------------------------------------------
     *  5. toString() sanity check
     * -----------------------------------------------------*/

    @Test
    public void toStringReturnsUtf8DecodedContent() throws IOException {
        PrintStreamHolder holder = new PrintStreamHolder();
        XTeeOutputStream xtee = new XTeeOutputStream(holder.ps);

        String payload = "Hello 世界"; // contains a non‑ASCII character
        byte[] bytes = payload.getBytes("UTF-8");
        for (byte b : bytes) {
            xtee.write(b & 0xFF);
        }
        xtee.flush();

        assertEquals(payload, xtee.toString());
        assertEquals(payload, holder.baos.toString("UTF-8"));
    }
}
