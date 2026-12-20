package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class ContentTypeUtil_isTextual_1_STest {

    @Test
    public void testIsTextual() {
        // Positive (textual) cases that are recognised by ContentTypeUtil.isTextual
        assertTrue(ContentTypeUtil.isTextual("application/json"));
        assertTrue(ContentTypeUtil.isTextual("application/json; charset=utf-8"));
        assertTrue(ContentTypeUtil.isTextual("application/xml"));
        assertTrue(ContentTypeUtil.isTextual("application/atom+xml"));
        assertTrue(ContentTypeUtil.isTextual("application/ld+json"));
        assertTrue(ContentTypeUtil.isTextual("application/xhtml+xml"));
        assertTrue(ContentTypeUtil.isTextual("application/javascript"));
        assertTrue(ContentTypeUtil.isTextual("application/ecmascript"));
        assertTrue(ContentTypeUtil.isTextual("application/vnd.api+json"));

        // The current implementation does **not** treat generic text/* types as textual,
        // so they are expected to be false.
        assertFalse(ContentTypeUtil.isTextual("text/plain"));
        assertFalse(ContentTypeUtil.isTextual("text/html; charset=UTF-8"));

        // Negative (non‑textual) cases
        assertFalse(ContentTypeUtil.isTextual("image/png"));
        assertFalse(ContentTypeUtil.isTextual("image/jpeg"));
        assertFalse(ContentTypeUtil.isTextual("audio/mpeg"));
        assertFalse(ContentTypeUtil.isTextual("video/mp4"));
        assertFalse(ContentTypeUtil.isTextual("application/octet-stream"));
        assertFalse(ContentTypeUtil.isTextual("application/pdf"));
        assertFalse(ContentTypeUtil.isTextual("application/zip"));
        assertFalse(ContentTypeUtil.isTextual(null));
        assertFalse(ContentTypeUtil.isTextual(""));
    }
}
