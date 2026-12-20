package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEventInterpreter_getTagName_10_SBTest {

    @Test
    public void testGetTagName() {
        SaxEventInterpreter interpreter = new SaxEventInterpreter();

        // 1. Normal case: localName is non‑empty, should be returned.
        assertEquals("foo", interpreter.getTagName("foo", "bar"));

        // 2. localName is null, qName should be used.
        assertEquals("bar", interpreter.getTagName(null, "bar"));

        // 3. localName is empty string, qName should be used.
        assertEquals("bar", interpreter.getTagName("", "bar"));

        // 4. localName is whitespace only (length > 0), it is returned as‑is.
        assertEquals("   ", interpreter.getTagName("   ", "bar"));

        // 5. Both arguments are null – method returns null (no NPE).
        assertNull(interpreter.getTagName(null, null));
    }
}
