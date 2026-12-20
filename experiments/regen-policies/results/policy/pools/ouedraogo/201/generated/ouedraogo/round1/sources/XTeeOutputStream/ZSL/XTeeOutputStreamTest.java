package ch.qos.logback.core.testUtil;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class XTeeOutputStreamTest {

    /**
     * Helper method to create a XTeeOutputStream that writes to an in‑memory
     * PrintStream. The PrintStream wraps a ByteArrayOutputStream so we can
     * inspect what was written to the target.
     */
    private XTeeOutputStream createStream(ByteArrayOutputStream targetCapture) {
        PrintStream targetPS = new PrintStream(targetCapture, true);
        return new XTeeOutputStream(targetPS);
    }

    @Test
    public void testWriteUpdatesBothInternalAndTarget() throws IOException {
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        XTeeOutputStream xt = createStream(targetCapture);

        // Write a sequence of bytes
        String data = "Hello, XTee!";
        for (char c : data.toCharArray()) {
            xt.write(c);
        }

        // Verify internal ByteArrayOutputStream content
        byte[] internalBytes = xt.toByteArray();
        assertArrayEquals(data.getBytes(), internalBytes);
        assertEquals(data, xt.toString());

        // Verify that the target PrintStream received the same bytes
        byte[] targetBytes = targetCapture.toByteArray();
        assertArrayEquals(data.getBytes(), targetBytes);
    }

    @Test
    public void testCloseSetsClosedFlag() throws IOException {
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        XTeeOutputStream xt = createStream(targetCapture);

        assertFalse("Stream should not be closed before close()", xt.isClosed());

        xt.close();

        assertTrue("Stream should be marked as closed after close()", xt.isClosed());
    }

    @Test
    public void testWriteAfterCloseThrowsIOException() throws IOException {
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        XTeeOutputStream xt = createStream(targetCapture);

        xt.write('A');
        xt.close();

        // According to OutputStream contract, writing after close should throw IOException.
        // TeeOutputStream follows that contract, so we expect an IOException here.
        try {
            xt.write('B');
            fail("Expected IOException when writing after close");
        } catch (IOException e) {
            // Expected path
            assertThat(e.getMessage(), anyOf(nullValue(), notNullValue()));
        }
    }

    @Test
    public void testToStringReflectsWrittenData() throws IOException {
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        XTeeOutputStream xt = createStream(targetCapture);

        String line1 = "First line\n";
        String line2 = "Second line";

        // Write using the write(int) method for each character
        for (char c : (line1 + line2).toCharArray()) {
            xt.write(c);
        }

        // toString should concatenate exactly what we wrote
        assertEquals(line1 + line2, xt.toString());
    }

    @Test
    public void testMultipleCloseCallsIdempotent() throws IOException {
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        XTeeOutputStream xt = createStream(targetCapture);

        xt.write('X');
        xt.close();

        // Second close should not change the closed flag or throw
        xt.close();

        assertTrue("Closed flag should remain true after multiple close calls", xt.isClosed());

        // Data written before close must still be present
        assertEquals("X", xt.toString());
    }

    @Test
    public void testInternalByteArrayIsIndependentFromTarget() throws IOException {
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        XTeeOutputStream xt = createStream(targetCapture);

        // Write different data to internal stream via write()
        xt.write('1');
        xt.write('2');
        xt.write('3');

        // Flush the target PrintStream manually to ensure its buffer is up‑to‑date
        xt.flush();

        // The target should have received the same bytes
        assertArrayEquals(new byte[] {'1', '2', '3'}, targetCapture.toByteArray());

        // Now modify the target's underlying buffer directly (simulating external interference)
        targetCapture.write('9');

        // The internal ByteArrayOutputStream inside XTeeOutputStream must remain unchanged
        assertArrayEquals(new byte[] {'1', '2', '3'}, xt.toByteArray());
    }
}
