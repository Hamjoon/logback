package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ContentTypeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContentTypeUtil_getSubType_2_STest {

    @Test
    public void testGetSubType() {
        // standard content types
        assertEquals("html", ContentTypeUtil.getSubType("text/html"));
        assertEquals("json", ContentTypeUtil.getSubType("application/json; charset=UTF-8"));
        assertEquals("jpeg", ContentTypeUtil.getSubType("image/jpeg"));
        assertEquals("plain", ContentTypeUtil.getSubType("text/plain   "));

        // content type with parameters and extra whitespace
        assertEquals("xml", ContentTypeUtil.getSubType("application/xml ; version=1.0"));
        assertEquals("svg", ContentTypeUtil.getSubType("image/svg+xml"));

        // malformed or edge‑case inputs
        assertNull(ContentTypeUtil.getSubType(null));
        assertNull(ContentTypeUtil.getSubType(""));
        assertNull(ContentTypeUtil.getSubType("invalid"));
        assertNull(ContentTypeUtil.getSubType("noslash; charset=UTF-8"));
    }
}
