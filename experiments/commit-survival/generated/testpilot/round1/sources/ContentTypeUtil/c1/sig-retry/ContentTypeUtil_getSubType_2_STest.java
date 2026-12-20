package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class ContentTypeUtil_getSubType_2_STest {

    @Test
    public void testGetSubType() {
        // Simple content type without parameters
        assertEquals("html", ContentTypeUtil.getSubType("text/html"));
        // Content type with parameters after a semicolon
        assertEquals("json; charset=utf-8", ContentTypeUtil.getSubType("application/json; charset=utf-8"));
        // Content type with extra whitespace around subtype (whitespace is preserved by the current implementation)
        assertEquals("  xml  ; charset=UTF-8", ContentTypeUtil.getSubType("text/  xml  ; charset=UTF-8"));
        // Another example with parameters
        assertEquals("png; something=else", ContentTypeUtil.getSubType("image/png; something=else"));
        // Content type with no subtype (invalid format)
        assertNull(ContentTypeUtil.getSubType("invalidtype"));
        // Null input should return null
        assertNull(ContentTypeUtil.getSubType(null));
    }
}
