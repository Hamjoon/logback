package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_toString_10_STest {

    @Test
    public void testToString() {
        ElementPath path = new ElementPath();

        // Empty path should produce an empty string
        assertEquals("", path.toString());

        // Build up the path step by step
        path.push("configuration");
        assertEquals("configuration", path.toString());

        path.push("appender");
        assertEquals("configuration/appender", path.toString());

        path.push("file");
        assertEquals("configuration/appender/file", path.toString());

        // Remove elements and verify the string updates accordingly
        path.pop();
        assertEquals("configuration/appender", path.toString());

        path.pop();
        assertEquals("configuration", path.toString());

        path.pop();
        assertEquals("", path.toString());
    }
}
