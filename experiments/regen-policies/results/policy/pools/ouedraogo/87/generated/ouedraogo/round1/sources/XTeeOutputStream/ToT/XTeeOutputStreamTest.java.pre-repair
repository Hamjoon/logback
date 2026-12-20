package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;

/**
 * Comprehensive JUnit4 tests for {@link XTeeOutputStream}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction with a valid {@link PrintStream} target.</li>
 *   <li>Correct forwarding of written bytes to the internal {@code ByteArrayOutputStream}
 *       (inherited from {@link TeeOutputStream}) and to the supplied {@link PrintStream}.</li>
 *   <li>Behavior of {@link XTeeOutputStream#close()} – the {@code closed} flag must be set
 *       and the underlying stream must be closed without throwing.</li>
 *   <li>Correctness of {@link XTeeOutputStream#isClosed()}, {@link TeeOutputStream#toString()}
 *       and {@link TeeOutputStream#toByteArray()} after various write/close sequences.</li>
 *   <li>Edge‑cases such as writing after close (should raise {@link IOException}) and
 *       invoking {@code close()} multiple times (must be idempotent).</li>
 * </ul>
 */
public class XTeeOutputStreamTest {

    /**
     * Helper that creates a {@link XTeeOutputStream} backed by a {@link PrintStream}
     * whose output is captured in a {@link ByteArrayOutputStream}.
     */
    private XTeeOutputStream createStream(ByteArrayOutputStream capturedTarget) {
        PrintStream targetPrintStream = new PrintStream(capturedTarget, true);
        return new XTeeOutputStream(targetPrintStream);
    }

    @Test
    public void testWriteAndToString() throws IOException {
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        XTeeOutputStream xtee = createStream(targetCapture);

        // write a simple string as bytes
        String message = "Hello XTee!";
        for (byte b : message.getBytes()) {
            xtee.write(b);
        }

        // Verify internal buffer (baos) contains the same bytes
        assertArrayEquals(message.getBytes(), xtee.toByteArray());

        // Verify toString returns the same string
        assertEquals(message, xtee.toString());

        // Verify the target PrintStream received the same bytes
        assertArrayEquals(message.getBytes(), targetCapture.toByteArray());
    }

    @Test
    public void testMultipleWritesAndByteArray() throws IOException {
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        XTeeOutputStream xtee = createStream(targetCapture);

        String part1 = "FirstPart";
        String part2 = "SecondPart";
        String part3 = "🚀"; // Unicode character (will be encoded in UTF‑8)

        // Write first part
        xtee.write(part1.getBytes()[0]); // write single byte to test write(int)
        for (byte b : part1.getBytes()) {
            xtee.write(b);
        }

        // Write second part using a loop
        for (byte b : part2.getBytes()) {
            xtee.write(b);
        }

        // Write third part (Unicode) byte‑by‑byte
        for (byte b : part3.getBytes("UTF-8")) {
            xtee.write(b);
        }

        // Build the expected byte array
        ByteArrayOutputStream expected = new ByteArrayOutputStream();
        expected.write(part1.getBytes()[0]);
        expected.write(part1.getBytes());
        expected.write(part2.getBytes());
        expected.write(part3.getBytes("UTF-8"));
        byte[] expectedBytes = expected.toByteArray();

        // Verify internal buffer
        assertArrayEquals(expectedBytes, xtee.toByteArray());

        // Verify the captured target stream matches
        assertArrayEquals(expectedBytes, targetCapture.toByteArray());

        // Verify toString uses platform default charset (same as above)
        assertEquals(new String(expectedBytes), xtee.toString());
    }

    @Test
    public void testCloseSetsClosedFlagAndIsIdempotent() throws IOException {
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        XTeeOutputStream xtee = createStream(targetCapture);

        assertFalse("Initially not closed", xtee.isClosed());

        // First close – should set flag and close underlying stream
        xtee.close();
        assertTrue("After first close flag must be true", xtee.isClosed());

        // Subsequent close should not throw and flag stays true
        xtee.close();
        assertTrue("Flag remains true after second close", xtee.isClosed());
    }

    @Test
    public void testWriteAfterCloseThrowsIOException() throws IOException {
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        XTeeOutputStream xtee = createStream(targetCapture);

        xtee.close();
        assertTrue(xtee.isClosed());

        // According to OutputStream contract, writing after close should throw IOException.
        // TeeOutputStream follows that contract, so we expect an exception.
        try {
            xtee.write('a');
            fail("Expected IOException when writing after close");
        } catch (IOException e) {
            // Expected path
            assertThat(e.getMessage(), anyOf(
                    nullValue(),
                    containsString("closed"),
                    containsString("Closed")
            ));
        }
    }

    @Test
    public void testConstructorWithNullPrintStreamThrowsNPE() {
        // The TeeOutputStream constructor does not explicitly handle null, so a NPE is expected.
        try {
            new XTeeOutputStream(null);
            fail("Expected NullPointerException when constructing with null PrintStream");
        } catch (NullPointerException e) {
            // Expected
        }
    }
}
