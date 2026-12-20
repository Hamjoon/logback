package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEventInterpreter_getTagName_10_SBTest {

    @Test
    public void testGetTagName() {
        SaxEventInterpreter interpreter = new SaxEventInterpreter();

        // Case 1: non‑empty localName – should be returned unchanged.
        assertEquals("localTag", interpreter.getTagName("localTag", "qNameTag"));

        // Case 2: null localName – should fall back to qName.
        assertEquals("qNameTag", interpreter.getTagName(null, "qNameTag"));

        // Case 3: empty localName – should also fall back to qName.
        assertEquals("qNameTag", interpreter.getTagName("", "qNameTag"));
    }
}
