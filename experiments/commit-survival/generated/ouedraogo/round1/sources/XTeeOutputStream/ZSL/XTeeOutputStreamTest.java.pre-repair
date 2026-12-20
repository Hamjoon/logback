package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.XTeeOutputStream;
import ch.qos.logback.core.testUtil.TeeOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

public class XTeeOutputStreamTest {

    /**
     * Helper method that creates an XTeeOutputStream backed by a PrintStream
     * that writes into the supplied ByteArrayOutputStream.
     */
    private XTeeOutputStream createStream(ByteArrayOutputStream targetCapture) {
        PrintStream ps = new PrintStream(targetCapture, true);
        return new XTeeOutputStream(ps);
    }

    @Test
    public void testWriteSingleByteUpdatesBothBuffers() throws IOException {
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        XTeeOutputStream xtee = createStream(targetCapture);

        // write a single ASCII character 'A' (0x41)
        xtee.write('A');

        // the internal ByteArrayOutputStream (baos) must contain the byte
        assertEquals(1, xtee.baos.size());
        assertEquals('A', xtee.baos.toByteArray()[0]);

        // the target PrintStream must have received the same byte
        byte[] captured = targetCapture.toByteArray();
        assertEquals(1, captured.length);
        assertEquals('A', captured[0]);
    }

    @Test
    public void testWriteMultipleBytesAccumulatesCorrectly() throws IOException {
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        XTeeOutputStream xtee = createStream(targetCapture);

        String message = "Hello, XTee!";
        byte[] bytes = message.getBytes(StandardCharsets.UTF_8);

        // write each byte individually using write(int)
        for (byte b : bytes) {
            xtee.write(b);
        }

        // Verify internal buffer
        assertArrayEquals(bytes, xtee.baos.toByteArray());

        // Verify the PrintStream received the same data
        assertArrayEquals(bytes, targetCapture.toByteArray());

        // Verify toString reflects the written content
        assertEquals(message, xtee.toString());

        // Verify toByteArray returns the same data
        assertArrayEquals(bytes, xtee.toByteArray());
    }

    @Test
    public void testCloseSetsClosedFlagAndDelegatesClose() throws IOException {
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        XTeeOutputStream xtee = createStream(targetCapture);

        // initially not closed
        assertFalse(xtee.isClosed());

        // close the stream
        xtee.close();

        // closed flag must be true
        assertTrue(xtee.isClosed());

        // after close, further writes should throw IOException according to OutputStream contract.
        // TeeOutputStream does not override this behavior, but we can at least verify that
        // an IOException is thrown when trying to write after close.
        try {
            xtee.write('B');
            fail("Expected IOException after close");
        } catch (IOException e) {
            // expected path
        }
    }

    @Test
    public void testToStringAndToByteArrayAfterNoWrites() {
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        XTeeOutputStream xtee = createStream(targetCapture);

        // No data written yet – both representations should be empty
        assertEquals("", xtee.toString());
        assertArrayEquals(new byte[0], xtee.toByteArray());

        // The underlying PrintStream should also be empty
        assertArrayEquals(new byte[0], targetCapture.toByteArray());
    }

    @Test
    public void testWriteNegativeIntIsHandledAsByte() throws IOException {
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        XTeeOutputStream xtee = createStream(targetCapture);

        // write -1 which should be treated as 0xFF
        xtee.write(-1);

        byte expected = (byte) 0xFF;
        assertEquals(1, xtee.baos.size());
        assertEquals(expected, xtee.baos.toByteArray()[0]);

        assertEquals(1, targetCapture.size());
        assertEquals(expected, targetCapture.toByteArray()[0]);
    }

    @Test
    public void testInterleavedWritesAndClose() throws IOException {
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        XTeeOutputStream xtee = createStream(targetCapture);

        // Write first part
        xtee.write('X');
        xtee.write('Y');

        // Close the stream
        xtee.close();

        // Verify closed flag
        assertTrue(xtee.isClosed());

        // Verify data written before close is present
        byte[] expected = new byte[] { 'X', 'Y' };
        assertArrayEquals(expected, xtee.baos.toByteArray());
        assertArrayEquals(expected, targetCapture.toByteArray());

        // Ensure toString reflects the written data
        assertEquals("XY", xtee.toString());
    }

    @Test
    public void testMultipleCloseCallsAreIdempotent() throws IOException {
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        XTeeOutputStream xtee = createStream(targetCapture);

        // First close
        xtee.close();
        assertTrue(xtee.isClosed());

        // Second close should not change state or throw an exception
        xtee.close();
        assertTrue(xtee.isClosed());
    }
}
