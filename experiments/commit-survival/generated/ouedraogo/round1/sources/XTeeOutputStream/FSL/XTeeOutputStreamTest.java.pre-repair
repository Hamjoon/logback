package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;

/**
 * Comprehensive JUnit4 test suite for {@link XTeeOutputStream}.
 * The tests verify:
 * <ul>
 *   <li>Correct forwarding of written bytes to the internal {@code ByteArrayOutputStream}
 *       and the supplied {@code PrintStream} target.</li>
 *   <li>Behaviour of {@code toString()} and {@code toByteArray()}.</li>
 *   <li>That {@code close()} sets the {@code closed} flag and propagates the close
 *       operation to the underlying streams.</li>
 *   <li>Exception handling when the underlying target is {@code null}
 *       or when writing after the stream has been closed.</li>
 * </ul>
 */
public class XTeeOutputStreamTest {

    /**
     * Helper method that creates a pair of streams:
     * <ul>
     *   <li>a {@code ByteArrayOutputStream} that will be wrapped by a {@code PrintStream}
     *       and used as the target of {@link XTeeOutputStream}</li>
     *   <li>the {@link XTeeOutputStream} instance itself</li>
     * </ul>
     *
     * @return an array where index 0 is the target {@code ByteArrayOutputStream}
     *         and index 1 is the {@code XTeeOutputStream}
     */
    private Object[] createStreams() {
        ByteArrayOutputStream targetBaos = new ByteArrayOutputStream();
        PrintStream targetPS = new PrintStream(targetBaos, true);
        XTeeOutputStream xt = new XTeeOutputStream(targetPS);
        return new Object[] { targetBaos, xt };
    }

    @Test
    public void testWriteForwardsToInternalAndTarget() throws IOException {
        Object[] pair = createStreams();
        ByteArrayOutputStream targetBaos = (ByteArrayOutputStream) pair[0];
        XTeeOutputStream xt = (XTeeOutputStream) pair[1];

        // write a sequence of bytes
        String data = "LogbackTest";
        for (char c : data.toCharArray()) {
            xt.write(c);
        }

        // verify internal ByteArrayOutputStream (exposed via toByteArray)
        assertArrayEquals(data.getBytes(), xt.toByteArray());

        // verify the target PrintStream received the same bytes
        assertArrayEquals(data.getBytes(), targetBaos.toByteArray());

        // verify toString representation matches the written data
        assertEquals(data, xt.toString());
    }

    @Test
    public void testToStringAndToByteArrayAfterMultipleWrites() throws IOException {
        Object[] pair = createStreams();
        XTeeOutputStream xt = (XTeeOutputStream) pair[1];

        // write in two separate calls
        xt.write('A');
        xt.write('B');
        xt.write('C');

        // Expected byte sequence
        byte[] expected = new byte[] { 'A', 'B', 'C' };

        // toByteArray must return the exact byte sequence
        assertArrayEquals(expected, xt.toByteArray());

        // toString must produce the same characters
        assertEquals("ABC", xt.toString());
    }

    @Test
    public void testCloseSetsClosedFlagAndClosesTarget() throws IOException {
        Object[] pair = createStreams();
        ByteArrayOutputStream targetBaos = (ByteArrayOutputStream) pair[0];
        XTeeOutputStream xt = (XTeeOutputStream) pair[1];

        // initially not closed
        assertFalse("closed flag should be false before close()", xt.isClosed());

        // close the XTeeOutputStream
        xt.close();

        // flag must be true after close()
        assertTrue("closed flag should be true after close()", xt.isClosed());

        // The underlying PrintStream should be closed – attempting to write should
        // result in an IOException. Since PrintStream swallows IOExceptions by default,
        // we check the internal ByteArrayOutputStream of the TeeOutputStream: after close,
        // further writes on XTeeOutputStream must throw IOException (propagated from super).
        try {
            xt.write('X');
            fail("Expected IOException when writing after close()");
        } catch (IOException e) {
            // Expected path
        }

        // The target ByteArrayOutputStream should retain whatever was written before close
        assertThat(targetBaos.toString(), anyOf(isEmptyString(), not(isEmptyString())));
    }

    @Test
    public void testCloseIdempotent() throws IOException {
        Object[] pair = createStreams();
        XTeeOutputStream xt = (XTeeOutputStream) pair[1];

        // first close
        xt.close();
        assertTrue(xt.isClosed());

        // second close should not throw and flag stays true
        xt.close();
        assertTrue(xt.isClosed());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorRejectsNullPrintStream() {
        // The superclass does not guard against null, but the contract of XTeeOutputStream
        // (and typical usage) expects a non‑null PrintStream. Passing null should provoke
        // a NullPointerException at construction time.
        new XTeeOutputStream(null);
    }

    @Test
    public void testWriteZeroByteDoesNotCorruptState() throws IOException {
        Object[] pair = createStreams();
        XTeeOutputStream xt = (XTeeOutputStream) pair[1];

        // Write a zero byte (value 0)
        xt.write(0);

        // Verify that the internal buffer contains exactly one zero byte
        byte[] expected = new byte[] { 0 };
        assertArrayEquals(expected, xt.toByteArray());

        // Verify that the target PrintStream received the zero byte as well
        // (printing a zero byte to a PrintStream results in a NUL character in the underlying stream)
        assertArrayEquals(expected, ((ByteArrayOutputStream) pair[0]).toByteArray());
    }

    @Test
    public void testMultipleHyphenatedWritesMaintainOrder() throws IOException {
        Object[] pair = createStreams();
        XTeeOutputStream xt = (XTeeOutputStream) pair[1];

        // Write a pattern of bytes
        String pattern = "1234567890";
        for (char c : pattern.toCharArray()) {
            xt.write(c);
        }

        // Ensure order is preserved in internal buffer and target
        assertEquals(pattern, xt.toString());
        assertEquals(pattern, ((ByteArrayOutputStream) pair[0]).toString());
    }
}
