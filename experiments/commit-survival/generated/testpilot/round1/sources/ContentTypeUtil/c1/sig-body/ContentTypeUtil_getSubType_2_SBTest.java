package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ContentTypeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ContentTypeUtil_getSubType_2_SBTest {

    @Test
    public void testGetSubType() {
        // null input should return null
        assertNull(ContentTypeUtil.getSubType(null));

        // No '/' character should return null
        assertNull(ContentTypeUtil.getSubType("textplain"));

        // '/' at the end should return null
        assertNull(ContentTypeUtil.getSubType("application/"));

        // Normal case: type/subtype
        assertEquals("plain", ContentTypeUtil.getSubType("text/plain"));
        assertEquals("json", ContentTypeUtil.getSubType("application/json"));

        // Multiple '/' characters: only the first slash is used as delimiter
        assertEquals("vnd.ms-excel", ContentTypeUtil.getSubType("application/vnd.ms-excel"));
        // Anything after the first slash, including further slashes, is part of the subtype
        assertEquals("vnd.ms-excel; charset=UTF-8", ContentTypeUtil.getSubType("application/vnd.ms-excel; charset=UTF-8"));

        // Leading/trailing whitespace is preserved (method does not trim)
        assertEquals(" plain ", ContentTypeUtil.getSubType("text/ plain "));
    }
}
