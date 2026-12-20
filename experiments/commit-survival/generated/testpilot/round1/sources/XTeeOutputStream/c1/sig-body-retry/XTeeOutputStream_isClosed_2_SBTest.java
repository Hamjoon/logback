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
public class XTeeOutputStream_isClosed_2_SBTest {

    @Test
    public void testIsClosed() throws IOException {
        // Prepare two dummy output streams for the tee.
        ByteArrayOutputStream out1 = new ByteArrayOutputStream();
        ByteArrayOutputStream out2 = new ByteArrayOutputStream();

        // Wrap them in PrintStreams because XTeeOutputStream expects PrintStream arguments.
        PrintStream ps1 = new PrintStream(out1);
        PrintStream ps2 = new PrintStream(out2);

        // Create the XTeeOutputStream that writes to both.
        XTeeOutputStream tee = new XTeeOutputStream(ps1, ps2);

        // Initially the stream must not be reported as closed.
        assertFalse("Stream should be open before close()", tee.isClosed());

        // Close the stream – this should set the internal flag.
        tee.close();

        // After closing, isClosed() must return true.
        assertTrue("Stream should be reported as closed after close()", tee.isClosed());

        // Closing again must not change the result (idempotent).
        tee.close();
        assertTrue("Stream should remain closed after a second close()", tee.isClosed());

        // Verify that data written before close is present in both underlying streams.
        String expected = "test";

        // Fresh underlying streams for a clean write.
        ByteArrayOutputStream out1Fresh = new ByteArrayOutputStream();
        ByteArrayOutputStream out2Fresh = new ByteArrayOutputStream();
        PrintStream ps1Fresh = new PrintStream(out1Fresh);
        PrintStream ps2Fresh = new PrintStream(out2Fresh);

        // Recreate the tee with the fresh PrintStreams.
        tee = new XTeeOutputStream(ps1Fresh, ps2Fresh);
        tee.write(expected.getBytes());
        tee.close();

        assertEquals("Data should be written to the first underlying stream", expected, out1Fresh.toString());
        assertEquals("Data should be written to the second underlying stream", expected, out2Fresh.toString());
    }
}
