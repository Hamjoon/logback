package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ContentTypeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContentTypeUtil_isTextual_1_SBTest {

    @Test
    public void testIsTextual() {
        // null input should be considered non‑textual
        assertFalse(ContentTypeUtil.isTextual(null));

        // standard textual content types
        assertTrue(ContentTypeUtil.isTextual("text/plain"));
        assertTrue(ContentTypeUtil.isTextual("text/html"));
        assertTrue(ContentTypeUtil.isTextual("text/xml"));

        // non‑textual content types
        assertFalse(ContentTypeUtil.isTextual("application/json"));
        assertFalse(ContentTypeUtil.isTextual("image/png"));
        assertFalse(ContentTypeUtil.isTextual("application/octet-stream"));

        // case‑sensitivity: method uses startsWith("text") which is case‑sensitive
        assertFalse(ContentTypeUtil.isTextual("Text/plain"));

        // empty string should also be non‑textual
        assertFalse(ContentTypeUtil.isTextual(""));
    }
}
