package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ContentTypeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContentTypeUtil_isTextual_1_STest {

    @Test
    public void testIsTextual() {
        // Positive cases – should be recognised as textual
        assertTrue(ContentTypeUtil.isTextual("text/plain"));
        assertTrue(ContentTypeUtil.isTextual("TEXT/HTML"));
        assertTrue(ContentTypeUtil.isTextual("application/json"));
        assertTrue(ContentTypeUtil.isTextual("application/xml;charset=UTF-8"));
        assertTrue(ContentTypeUtil.isTextual("application/vnd.api+json"));
        assertTrue(ContentTypeUtil.isTextual("application/javascript"));
        assertTrue(ContentTypeUtil.isTextual("application/ecmascript"));

        // Negative cases – should NOT be recognised as textual
        assertFalse(ContentTypeUtil.isTextual("image/png"));
        assertFalse(ContentTypeUtil.isTextual("application/octet-stream"));
        assertFalse(ContentTypeUtil.isTextual("audio/mpeg"));
        assertFalse(ContentTypeUtil.isTextual(null));
        assertFalse(ContentTypeUtil.isTextual(""));
    }
}
