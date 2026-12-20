package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEventInterpreter_getTagName_10_STest {

    @Test
    public void testGetTagName() {
        // The constructor of SaxEventInterpreter requires several arguments,
        // but the getTagName method does not depend on any of them.
        // Supplying null for all parameters is sufficient for this test.
        SaxEventInterpreter interpreter = new SaxEventInterpreter(null, null, null, null);

        // Case 1: non‑empty localName should be returned
        String result1 = interpreter.getTagName("localTag", "qualifiedTag");
        assertEquals("localTag", result1);

        // Case 2: empty localName should fall back to qName
        String result2 = interpreter.getTagName("", "qualifiedTag");
        assertEquals("qualifiedTag", result2);

        // Case 3: null localName should also fall back to qName
        String result3 = interpreter.getTagName(null, "qualifiedTag");
        assertEquals("qualifiedTag", result3);

        // Case 4: both arguments null – the method should return null
        String result4 = interpreter.getTagName(null, null);
        assertNull(result4);
    }
}
