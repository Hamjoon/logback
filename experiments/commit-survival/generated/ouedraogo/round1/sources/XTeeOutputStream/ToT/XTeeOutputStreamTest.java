package ch.qos.logback.core.testUtil;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class XTeeOutputStreamTest {

    /**
     * Helper creates a TeeOutputStream that writes to an in‑memory PrintStream.
     */
    private XTeeOutputStream createStream(ByteArrayOutputStream targetCapture) {
        PrintStream targetPS = new PrintStream(targetCapture, true);
        return new XTeeOutputStream(targetPS);
    }

    @Test
    public void testConstructorInitialState() {
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        XTeeOutputStream xtos = createStream(targetCapture);

        // the internal ByteArrayOutputStream should be non‑null and empty
        assertNotNull("baos should be instantiated", xtos.baos);
        assertEquals("baos should be empty initially", 0, xtos.baos.size());

        // closed flag must be false before any operation
        assertFalse("closed flag must be false after construction", xtos.isClosed());
    }

    @Test
    public void testWriteWritesToBothTargetAndBaos() throws IOException {
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        XTeeOutputStream xtos = createStream(targetCapture);

        byte[] data = "Hello XTee".getBytes("UTF-8");
        for (byte b : data) {
            xtos.write(b);
        }

        // Verify data was captured in the internal baos
        assertArrayEquals("baos must contain the written bytes", data, xtos.baos.toByteArray());

        // Verify the same data was written to the target PrintStream
        assertArrayEquals("target PrintStream must contain the same bytes", data, targetCapture.toByteArray());
    }

    @Test
    public void testToStringReflectsWrittenData() throws IOException {
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        XTeeOutputStream xtos = createStream(targetCapture);

        String message = "String representation test";
        xtos.write(message.getBytes("UTF-8"));

        // toString() should delegate to the internal ByteArrayOutputStream's toString()
        assertEquals("toString() must match the written string", message, xtos.toString());
    }

    @Test
    public void testToByteArrayMatchesWrittenData() throws IOException {
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        XTeeOutputStream xtos = createStream(targetCapture);

        byte[] payload = {0, 1, 2, 3, 4, 5};
        xtos.write(payload);

        assertArrayEquals("toByteArray() must return the exact bytes written", payload, xtos.toByteArray());
    }

    @Test
    public void testCloseSetsClosedFlagAndPreventsFurtherWrites() throws IOException {
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        XTeeOutputStream xtos = createStream(targetCapture);

        // write something before closing
        xtos.write('A');

        // close the stream
        xtos.close();

        // closed flag must be true
        assertTrue("closed flag must be true after close()", xtos.isClosed());

        // further writes should throw IOException (as per OutputStream contract after close)
        try {
            xtos.write('B');
            fail("Expected IOException when writing after close");
        } catch (IOException e) {
            // expected
            assertThat(e.getMessage(), anyOf(nullValue(), notNullValue()));
        }
    }

    @Test
    public void testIsClosedInitiallyFalse() {
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        XTeeOutputStream xtos = createStream(targetCapture);
        assertFalse("isClosed() should be false before any close()", xtos.isClosed());
    }
}
