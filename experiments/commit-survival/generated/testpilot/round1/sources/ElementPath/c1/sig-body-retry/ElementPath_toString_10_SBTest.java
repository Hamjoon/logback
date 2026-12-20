package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_toString_10_SBTest {

    @Test
    public void testToString() {
        ElementPath path = new ElementPath();

        // Empty path should yield an empty string
        assertEquals("", path.toString());

        // Single element – Logback's ElementPath wraps the path in brackets
        path.push("configuration");
        assertEquals("[configuration]", path.toString());

        // Multiple elements are joined with '/' and still wrapped in brackets
        path.push("appender");
        path.push("file");
        assertEquals("[configuration/appender/file]", path.toString());

        // After popping the last element the string reflects the new state
        path.pop();
        assertEquals("[configuration/appender]", path.toString());

        // Adding another element continues the '/'‑separated format
        path.push("encoder");
        assertEquals("[configuration/appender/encoder]", path.toString());
    }
}
