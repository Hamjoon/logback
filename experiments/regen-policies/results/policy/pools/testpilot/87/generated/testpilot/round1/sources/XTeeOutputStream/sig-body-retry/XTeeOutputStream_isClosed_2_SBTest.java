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
        // Arrange: two underlying output streams wrapped in PrintStreams
        ByteArrayOutputStream out1 = new ByteArrayOutputStream();
        ByteArrayOutputStream out2 = new ByteArrayOutputStream();

        PrintStream ps1 = new PrintStream(out1, true);
        PrintStream ps2 = new PrintStream(out2, true);

        // Act: create the XTeeOutputStream and verify initial state
        XTeeOutputStream xtee = new XTeeOutputStream(ps1, ps2);
        assertFalse("Stream should be open immediately after construction", xtee.isClosed());

        // Act: close the XTeeOutputStream
        xtee.close();

        // Assert: isClosed() must now report true
        assertTrue("Stream should report closed after close() is called", xtee.isClosed());
    }
}
