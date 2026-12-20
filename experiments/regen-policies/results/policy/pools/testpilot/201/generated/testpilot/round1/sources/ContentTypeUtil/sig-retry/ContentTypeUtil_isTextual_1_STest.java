package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class ContentTypeUtil_isTextual_1_STest {

    @Test
    public void testIsTextual() {
        // Positive cases – should be recognised as textual according to the current
        // implementation of ContentTypeUtil.isTextual (case‑sensitive and without
        // parameter handling).
        assertTrue(ContentTypeUtil.isTextual("text/plain"));
        assertTrue(ContentTypeUtil.isTextual("application/json"));
        assertTrue(ContentTypeUtil.isTextual("application/vnd.api+json"));
        assertTrue(ContentTypeUtil.isTextual("application/javascript"));
        assertTrue(ContentTypeUtil.isTextual("application/ecmascript"));

        // The following values are *not* considered textual by the current
        // implementation (they either use a different case or contain parameters).
        assertFalse(ContentTypeUtil.isTextual("TEXT/HTML"));                     // case‑sensitive
        assertFalse(ContentTypeUtil.isTextual("application/xml;charset=UTF-8")); // contains charset

        // Negative cases – should NOT be recognised as textual
        assertFalse(ContentTypeUtil.isTextual("image/png"));
        assertFalse(ContentTypeUtil.isTextual("application/octet-stream"));
        assertFalse(ContentTypeUtil.isTextual("audio/mpeg"));
        assertFalse(ContentTypeUtil.isTextual(null));
        assertFalse(ContentTypeUtil.isTextual(""));
    }
}
