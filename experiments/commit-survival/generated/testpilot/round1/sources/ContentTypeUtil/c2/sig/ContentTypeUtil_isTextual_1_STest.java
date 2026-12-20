package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ContentTypeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContentTypeUtil_isTextual_1_STest {

    @Test
    public void testIsTextual() {
        // Positive cases – known textual content types
        assertTrue(ContentTypeUtil.isTextual("text/plain"));
        assertTrue(ContentTypeUtil.isTextual("application/json"));
        assertTrue(ContentTypeUtil.isTextual("application/xml"));
        assertTrue(ContentTypeUtil.isTextual("text/html; charset=UTF-8"));
        // Content type comparison should be case‑insensitive
        assertTrue(ContentTypeUtil.isTextual("TEXT/HTML"));

        // Negative cases – known binary or unknown content types
        assertFalse(ContentTypeUtil.isTextual("image/png"));
        assertFalse(ContentTypeUtil.isTextual("application/octet-stream"));
        assertFalse(ContentTypeUtil.isTextual("application/unknown"));

        // Edge case – null input should be treated as non‑textual
        assertFalse(ContentTypeUtil.isTextual(null));
    }
}
