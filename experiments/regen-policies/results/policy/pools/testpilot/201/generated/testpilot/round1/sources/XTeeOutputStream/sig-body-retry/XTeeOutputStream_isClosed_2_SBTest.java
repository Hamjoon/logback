package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.XTeeOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;

public class XTeeOutputStream_isClosed_2_SBTest {

    @Test
    public void testIsClosed() throws IOException {
        // Arrange: create two underlying streams
        ByteArrayOutputStream primaryBaos = new ByteArrayOutputStream();
        ByteArrayOutputStream secondaryBaos = new ByteArrayOutputStream();

        PrintStream primary = new PrintStream(primaryBaos);
        PrintStream secondary = new PrintStream(secondaryBaos);

        // Act: instantiate XTeeOutputStream
        XTeeOutputStream xtee = new XTeeOutputStream(primary, secondary);

        // Assert: initially the stream is not closed
        assertFalse("Stream should be open initially", xtee.isClosed());

        // Act: close the stream
        xtee.close();

        // Assert: after close, isClosed() must return true
        assertTrue("Stream should report closed after close()", xtee.isClosed());
    }
}
