package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.XTeeOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;

/**
 * Tests for {@link XTeeOutputStream#isClosed()}.
 */
public class XTeeOutputStream_isClosed_2_STest {

    @Test
    public void testIsClosed() throws IOException {
        // Arrange: two independent byte array streams to tee into
        ByteArrayOutputStream out1 = new ByteArrayOutputStream();
        ByteArrayOutputStream out2 = new ByteArrayOutputStream();

        // Wrap the ByteArrayOutputStreams in PrintStreams because XTeeOutputStream expects PrintStream arguments
        PrintStream ps1 = new PrintStream(out1);
        PrintStream ps2 = new PrintStream(out2);

        // Create the XTeeOutputStream that writes to both
        XTeeOutputStream tee = new XTeeOutputStream(ps1, ps2);

        // Act & Assert: initially the stream must not be reported as closed
        assertFalse("Stream should be open immediately after construction", tee.isClosed());

        // Write some data to ensure the stream works before closing
        tee.write("test".getBytes());
        tee.flush();

        // Verify that data reached both underlying streams
        assertArrayEquals("test".getBytes(), out1.toByteArray());
        assertArrayEquals("test".getBytes(), out2.toByteArray());

        // Close the tee stream
        tee.close();

        // After closing, isClosed() must return true
        assertTrue("Stream should report closed after close()", tee.isClosed());

        // Subsequent calls to isClosed() must remain true
        assertTrue("Subsequent isClosed() calls must stay true", tee.isClosed());
    }
}
