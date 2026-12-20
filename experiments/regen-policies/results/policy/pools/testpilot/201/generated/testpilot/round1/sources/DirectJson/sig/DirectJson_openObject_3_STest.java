package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;

/**
 * Tests for {@link DirectJson#openObject(String)}.
 */
public class DirectJson_openObject_3_STest {

    @Test
    public void testOpenObject() throws Exception {
        // Case 1: opening a root object (no field name)
        StringWriter rootWriter = new StringWriter();
        DirectJson rootJson = new DirectJson(rootWriter);
        rootJson.openObject(null);
        assertEquals("{", rootWriter.toString());

        // Case 2: opening a named object inside another object
        StringWriter namedWriter = new StringWriter();
        DirectJson namedJson = new DirectJson(namedWriter);
        namedJson.openObject("foo");
        assertEquals("\"foo\":{", namedWriter.toString());
    }
}
