package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class ContentTypeUtil_getSubType_2_SBTest {

    @Test
    public void testGetSubType() {
        // null input should return null
        assertNull(ContentTypeUtil.getSubType(null));

        // No '/' character should return null
        assertNull(ContentTypeUtil.getSubType("applicationjson"));
        assertNull(ContentTypeUtil.getSubType("textplain"));

        // '/' at the very end should return null
        assertNull(ContentTypeUtil.getSubType("application/"));
        assertNull(ContentTypeUtil.getSubType("image/"));

        // Normal cases: return the part after the first '/'
        assertEquals("json", ContentTypeUtil.getSubType("application/json"));
        assertEquals("plain", ContentTypeUtil.getSubType("text/plain"));
        assertEquals("jpeg", ContentTypeUtil.getSubType("image/jpeg"));
        // Multiple '/' characters – only the first delimiter is considered
        assertEquals("vnd.ms-excel", ContentTypeUtil.getSubType("application/vnd.ms-excel"));
        // Leading whitespace should be preserved as part of the subtype
        assertEquals(" json", ContentTypeUtil.getSubType("application/ json"));
        // Upper‑case handling – method does not modify case
        assertEquals("XML", ContentTypeUtil.getSubType("application/XML"));
    }
}
