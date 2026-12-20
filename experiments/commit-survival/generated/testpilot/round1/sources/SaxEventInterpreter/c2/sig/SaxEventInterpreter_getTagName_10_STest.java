package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEventInterpreter_getTagName_10_STest {

    @Test
    public void testGetTagName() {
        SaxEventInterpreter interpreter = new SaxEventInterpreter();

        // Case 1: localName is non‑empty – should be returned.
        String tag1 = interpreter.getTagName("localTag", "prefix:localTag");
        assertEquals("localTag", tag1);

        // Case 2: localName is empty – qName should be returned.
        String tag2 = interpreter.getTagName("", "prefix:emptyTag");
        assertEquals("prefix:emptyTag", tag2);

        // Case 3: localName is null – qName should be returned.
        String tag3 = interpreter.getTagName(null, "onlyQName");
        assertEquals("onlyQName", tag3);
    }
}
