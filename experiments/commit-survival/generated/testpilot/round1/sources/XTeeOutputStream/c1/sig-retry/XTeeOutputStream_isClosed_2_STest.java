package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.XTeeOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;

public class XTeeOutputStream_isClosed_2_STest {

    @Test
    public void testIsClosed() throws IOException {
        // Arrange: two underlying streams wrapped in PrintStreams (as required by XTeeOutputStream)
        ByteArrayOutputStream out1 = new ByteArrayOutputStream();
        ByteArrayOutputStream out2 = new ByteArrayOutputStream();
        PrintStream ps1 = new PrintStream(out1);
        PrintStream ps2 = new PrintStream(out2);

        // Act: create the XTeeOutputStream
        XTeeOutputStream tee = new XTeeOutputStream(ps1, ps2);

        // Assert: initially not closed
        assertFalse("XTeeOutputStream should not be closed immediately after construction", tee.isClosed());

        // Act: close the stream
        tee.close();

        // Assert: now it reports as closed
        assertTrue("XTeeOutputStream should report closed after close() is called", tee.isClosed());

        // Act & Assert: calling close again does not change the state (still closed, no exception)
        tee.close();
        assertTrue("XTeeOutputStream should remain closed after a second close()", tee.isClosed());
    }
}
