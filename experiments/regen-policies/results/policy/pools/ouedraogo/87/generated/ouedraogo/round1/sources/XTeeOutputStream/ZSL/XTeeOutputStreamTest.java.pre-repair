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
     * Helper method that creates an XTeeOutputStream whose target PrintStream
     * writes into a dedicated ByteArrayOutputStream. This allows us to inspect
     * both the internal {@code TeeOutputStream.baos} and the external target
     * stream.
     */
    private XTeeOutputStream createStream(ByteArrayOutputStream targetCapture) {
        PrintStream targetPS = new PrintStream(targetCapture, true);
        return new XTeeOutputStream(targetPS);
    }

    @Test
    public void testWriteSingleByteUpdatesBothBuffers() throws IOException {
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        XTeeOutputStream xtee = createStream(targetCapture);

        // write a single ASCII character 'A' (0x41)
        xtee.write('A');

        // Verify internal ByteArrayOutputStream (baos) contains the byte
        assertEquals(1, xtee.baos.size());
        assertEquals('A', xtee.baos.toByteArray()[0]);

        // Verify the external target PrintStream also received the byte
        byte[] targetBytes = targetCapture.toByteArray();
        assertEquals(1, targetBytes.length);
        assertEquals('A', targetBytes[0]);

        // toString should reflect the written data
        assertEquals("A", xtee.toString());
    }

    @Test
    public void testWriteMultipleBytesUsingByteArray() throws IOException {
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        XTeeOutputStream xtee = createStream(targetCapture);

        byte[] data = "Hello, XTee!".getBytes("UTF-8");
        xtee.write(data); // OutputStream's default implementation writes each byte

        // Verify internal buffer
        assertArrayEquals(data, xtee.baos.toByteArray());

        // Verify external target stream
        assertArrayEquals(data, targetCapture.toByteArray());

        // Verify toString and toByteArray convenience methods
        assertEquals("Hello, XTee!", xtee.toString());
        assertArrayEquals(data, xtee.toByteArray());
    }

    @Test
    public void testCloseSetsClosedFlagAndFlushesTarget() throws IOException {
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        XTeeOutputStream xtee = createStream(targetCapture);

        assertFalse("Initially not closed", xtee.isClosed());

        // Write some data before closing
        xtee.write("pre-close".getBytes("UTF-8"));

        // Close the stream
        xtee.close();

        // After close, the flag must be true
        assertTrue("Closed flag must be true after close()", xtee.isClosed());

        // The internal buffer must still contain the data written before close
        assertEquals("pre-close", xtee.toString());

        // The external target must also have received the data
        assertEquals("pre-close", targetCapture.toString("UTF-8"));
    }

    @Test
    public void testWriteAfterCloseThrowsIOException() throws IOException {
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        XTeeOutputStream xtee = createStream(targetCapture);

        xtee.close();

        // According to OutputStream contract, writing after close should throw IOException.
        // TeeOutputStream follows the same contract, so we assert that behavior.
        try {
            xtee.write('X');
            fail("Expected IOException when writing after close");
        } catch (IOException e) {
            // Expected path
            assertThat(e.getMessage(), anyOf(
                    containsString("closed"),
                    containsString("stream closed"),
                    containsString("closed stream")
            ));
        }
    }

    @Test
    public void testToStringReflectsCurrentContentAfterMultipleWrites() throws IOException {
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        XTeeOutputStream xtee = createStream(targetCapture);

        xtee.write("First".getBytes("UTF-8"));
        assertEquals("First", xtee.toString());

        xtee.write(' ');
        xtee.write("Second".getBytes("UTF-8"));
        assertEquals("First Second", xtee.toString());

        // Ensure internal and external buffers stay in sync
        assertEquals("First Second", new String(xtee.baos.toByteArray(), "UTF-8"));
        assertEquals("First Second", targetCapture.toString("UTF-8"));
    }
}
