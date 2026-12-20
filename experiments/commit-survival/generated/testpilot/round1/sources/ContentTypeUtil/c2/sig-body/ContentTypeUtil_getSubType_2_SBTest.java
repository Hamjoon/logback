package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ContentTypeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContentTypeUtil_getSubType_2_SBTest {

    @Test
    public void testGetSubType() {
        // null input should return null
        assertNull(ContentTypeUtil.getSubType(null));

        // No '/' character – should return null
        assertNull(ContentTypeUtil.getSubType("textplain"));

        // '/' at the end – no subtype present, should return null
        assertNull(ContentTypeUtil.getSubType("application/"));

        // Normal case – returns the part after the first '/'
        assertEquals("plain", ContentTypeUtil.getSubType("text/plain"));

        // Multiple '/' characters – only the part after the first '/' is returned
        assertEquals("subtype/extra", ContentTypeUtil.getSubType("type/subtype/extra"));

        // Leading '/' – subtype starts at index 1
        assertEquals("json", ContentTypeUtil.getSubType("/json"));
    }
}
