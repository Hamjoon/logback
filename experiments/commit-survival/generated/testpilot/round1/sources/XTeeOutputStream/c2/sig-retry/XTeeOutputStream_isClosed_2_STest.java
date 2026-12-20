package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.XTeeOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;

/**
 * Test for {@link XTeeOutputStream#isClosed()}.
 */
public class XTeeOutputStream_isClosed_2_STest {

    @Test
    public void testIsClosed() throws IOException {
        // Arrange: create two underlying streams and wrap them in PrintStreams,
        // then create the XTeeOutputStream that tees to them.
        ByteArrayOutputStream out1 = new ByteArrayOutputStream();
        ByteArrayOutputStream out2 = new ByteArrayOutputStream();
        PrintStream ps1 = new PrintStream(out1);
        PrintStream ps2 = new PrintStream(out2);
        XTeeOutputStream xtee = new XTeeOutputStream(ps1, ps2);

        // Act & Assert: initially the stream must not be reported as closed
        assertFalse("Stream should be open before close()", xtee.isClosed());

        // Close the XTeeOutputStream
        xtee.close();

        // After closing, isClosed() must return true
        assertTrue("Stream should be reported as closed after close()", xtee.isClosed());
    }
}
