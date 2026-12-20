package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link DirectJson#openObject(String)}.
 */
public class DirectJson_openObject_3_STest {

    @Test
    public void testOpenObject() throws Exception {
        // Case 1: opening a root object (no field name)
        DirectJson rootJson = new DirectJson();          // use the no‑arg constructor
        rootJson.openObject(null);
        assertEquals("{", rootJson.toString());

        // Case 2: opening a named object inside another object
        DirectJson namedJson = new DirectJson();         // use the no‑arg constructor
        namedJson.openObject("foo");
        assertEquals("\"foo\":{", namedJson.toString());
    }
}
