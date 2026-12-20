package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;

public class XTeeOutputStreamTest {

    /**
     * Verify that data written to XTeeOutputStream is duplicated:
     *   • the internal {@link TeeOutputStream#baos} receives the bytes
     *   • the supplied target {@link PrintStream} receives the same bytes
     */
    @Test
    public void testWriteDuplicatesData() throws IOException {
        // Capture what the target PrintStream receives
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        PrintStream targetPS = new PrintStream(targetCapture, true); // autoFlush = true

        XTeeOutputStream xtee = new XTeeOutputStream(targetPS);

        String payload = "hello world";
        byte[] bytes = payload.getBytes("UTF-8");

        // write each byte individually using the write(int) API
        for (byte b : bytes) {
            xtee.write(b);
        }

        // Flush to make sure data reaches the target PrintStream
        xtee.flush();

        // Verify internal buffer content
        assertArrayEquals("Internal ByteArrayOutputStream should contain the payload",
                bytes, xtee.toByteArray());

        // Verify target PrintStream content
        assertArrayEquals("Target PrintStream should contain the same payload",
                bytes, targetCapture.toByteArray());

        // The toString() method of TeeOutputStream delegates to its internal buffer
        assertEquals("toString() should return the string representation of internal data",
                payload, xtee.toString());
    }

    /**
     * The {@code close()} method must set the {@code closed} flag and then delegate
     * to {@link TeeOutputStream#close()}.  After closing, {@link #isClosed()} must
     * return {@code true}.
     */
    @Test
    public void testCloseSetsClosedFlag() throws IOException {
        ByteArrayOutputStream dummyCapture = new ByteArrayOutputStream();
        XTeeOutputStream xtee = new XTeeOutputStream(new PrintStream(dummyCapture));

        assertFalse("Initially the stream must not be reported as closed", xtee.isClosed());

        xtee.close();

        assertTrue("After close() the stream must be reported as closed", xtee.isClosed());
    }

    /**
     * Closing a stream more than once must not change the {@code closed} flag
     * and must not throw an exception.
     */
    @Test
    public void testCloseIsIdempotent() throws IOException {
        ByteArrayOutputStream dummyCapture = new ByteArrayOutputStream();
        XTeeOutputStream xtee = new XTeeOutputStream(new PrintStream(dummyCapture));

        xtee.close();          // first close
        assertTrue(xtee.isClosed());

        // second close – should be a no‑op and certainly must not throw
        xtee.close();
        assertTrue("Closed flag should stay true after a second close()", xtee.isClosed());
    }

    /**
     * Verify that writing after the stream has been closed results in an {@link IOException}.
     * The contract of {@link java.io.OutputStream#write(int)} permits an IOException after
     * the stream is closed; the concrete implementation in {@link TeeOutputStream}
     * follows this contract.
     */
    @Test(expected = IOException.class)
    public void testWriteAfterCloseThrowsIOException() throws IOException {
        ByteArrayOutputStream dummyCapture = new ByteArrayOutputStream();
        XTeeOutputStream xtee = new XTeeOutputStream(new PrintStream(dummyCapture));

        xtee.close();

        // Any attempt to write after close must fail
        xtee.write('a');
    }

    /**
     * Passing a {@code null} {@link PrintStream} to the constructor should result
     * in a {@link NullPointerException}.  This guards against accidental misuse.
     */
    @Test(expected = NullPointerException.class)
    public void testConstructorRejectsNullPrintStream() {
        new XTeeOutputStream(null);
    }
}
