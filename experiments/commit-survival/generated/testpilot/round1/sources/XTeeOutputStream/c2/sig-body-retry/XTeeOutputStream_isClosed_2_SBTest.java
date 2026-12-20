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
        // Arrange: two dummy output streams wrapped in PrintStreams
        ByteArrayOutputStream out1 = new ByteArrayOutputStream();
        ByteArrayOutputStream out2 = new ByteArrayOutputStream();
        PrintStream ps1 = new PrintStream(out1);
        PrintStream ps2 = new PrintStream(out2);

        // Act: create the XTeeOutputStream
        XTeeOutputStream xtee = new XTeeOutputStream(ps1, ps2);

        // Assert: initially it must report not closed
        assertFalse("XTeeOutputStream should report not closed before close()", xtee.isClosed());

        // Write some data to ensure normal operation does not affect the flag
        xtee.write('A');
        xtee.flush();
        assertFalse("XTeeOutputStream should still report not closed after write/flush", xtee.isClosed());

        // Close the stream
        xtee.close();

        // Assert: after close the flag must be true
        assertTrue("XTeeOutputStream should report closed after close()", xtee.isClosed());

        // Closing again must not change the result
        xtee.close();
        assertTrue("XTeeOutputStream should remain closed after a second close()", xtee.isClosed());
    }
}
