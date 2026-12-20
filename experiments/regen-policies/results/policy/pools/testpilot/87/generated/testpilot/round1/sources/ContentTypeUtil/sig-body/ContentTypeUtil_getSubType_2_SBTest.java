package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ContentTypeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ContentTypeUtil_getSubType_2_SBTest {

    @Test
    public void testGetSubType() {
        // null input should return null
        assertNull(ContentTypeUtil.getSubType(null));

        // input without a '/' should return null
        assertNull(ContentTypeUtil.getSubType("applicationjson"));

        // input ending with '/' should return null
        assertNull(ContentTypeUtil.getSubType("text/"));

        // normal content types
        assertEquals("json", ContentTypeUtil.getSubType("application/json"));
        assertEquals("plain", ContentTypeUtil.getSubType("text/plain"));

        // multiple '/' characters – only the first '/' matters
        assertEquals("vnd.ms-excel", ContentTypeUtil.getSubType("application/vnd.ms-excel"));
    }
}
