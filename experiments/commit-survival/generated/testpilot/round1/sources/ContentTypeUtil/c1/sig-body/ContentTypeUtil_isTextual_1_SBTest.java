package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ContentTypeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ContentTypeUtil_isTextual_1_SBTest {

    @Test
    public void testIsTextual() {
        // null input should be considered non‑textual
        assertFalse(ContentTypeUtil.isTextual(null));

        // plain textual mime types
        assertTrue(ContentTypeUtil.isTextual("text/plain"));
        assertTrue(ContentTypeUtil.isTextual("text/html"));

        // textual mime type with parameters (still starts with "text")
        assertTrue(ContentTypeUtil.isTextual("text/html; charset=UTF-8"));

        // non‑textual mime types
        assertFalse(ContentTypeUtil.isTextual("application/json"));
        assertFalse(ContentTypeUtil.isTextual("image/png"));

        // case‑sensitivity: method uses startsWith which is case‑sensitive
        assertFalse(ContentTypeUtil.isTextual("Text/plain"));

        // leading whitespace prevents the string from starting with "text"
        assertFalse(ContentTypeUtil.isTextual(" text/plain"));
    }
}
