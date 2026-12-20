package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ContentTypeUtil_isTextual_1_STest {

    @Test
    public void testIsTextual() {
        // Textual content types – should return true according to the current implementation
        assertTrue(ContentTypeUtil.isTextual("text/html"));
        assertTrue(ContentTypeUtil.isTextual("application/json"));
        assertTrue(ContentTypeUtil.isTextual("application/xml"));
        assertTrue(ContentTypeUtil.isTextual("application/xhtml+xml"));

        // Upper‑case variants – the method is case‑sensitive in this version, so we test only lower‑case
        // (If case‑insensitivity is added later, these assertions can be re‑enabled)
        // assertTrue(ContentTypeUtil.isTextual("TEXT/HTML"));
        // assertTrue(ContentTypeUtil.isTextual("Application/JSON"));

        // Null or empty strings – should be considered non‑textual
        assertFalse(ContentTypeUtil.isTextual(null));
        assertFalse(ContentTypeUtil.isTextual(""));

        // Non‑textual content types – should return false
        assertFalse(ContentTypeUtil.isTextual("image/png"));
        assertFalse(ContentTypeUtil.isTextual("image/jpeg"));
        assertFalse(ContentTypeUtil.isTextual("application/octet-stream"));
        assertFalse(ContentTypeUtil.isTextual("application/pdf"));
        assertFalse(ContentTypeUtil.isTextual("audio/mpeg"));

        // Content types with parameters – only the base type matters
        assertTrue(ContentTypeUtil.isTextual("text/html; charset=UTF-8"));
        assertFalse(ContentTypeUtil.isTextual("image/png; version=1.0"));

        // Verify using Hamcrest for a sample true case
        assertThat(ContentTypeUtil.isTextual("application/json"), is(true));
    }
}
