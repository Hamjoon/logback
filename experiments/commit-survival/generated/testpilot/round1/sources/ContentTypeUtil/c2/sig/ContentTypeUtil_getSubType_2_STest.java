package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ContentTypeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContentTypeUtil_getSubType_2_STest {

    @Test
    public void testGetSubType() {
        // Simple content type without parameters
        assertEquals("html", ContentTypeUtil.getSubType("text/html"));
        // Content type with parameters – the subtype should be extracted correctly
        assertEquals("html", ContentTypeUtil.getSubType("text/html; charset=UTF-8"));
        // Another common content type
        assertEquals("json", ContentTypeUtil.getSubType("application/json"));
        // Null input should safely return null
        assertNull(ContentTypeUtil.getSubType(null));
        // Upper‑case subtype should be returned as‑is (the method does not alter case)
        assertEquals("XML", ContentTypeUtil.getSubType("application/XML"));
    }
}
