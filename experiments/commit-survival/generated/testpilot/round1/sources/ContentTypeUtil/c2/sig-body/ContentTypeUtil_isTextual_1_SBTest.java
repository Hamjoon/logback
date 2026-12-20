package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class ContentTypeUtil_isTextual_1_SBTest {

    @Test
    public void testIsTextual() {
        // Null input should return false
        assertFalse(ContentTypeUtil.isTextual(null));

        // Exact "text" prefix should be recognised as textual
        assertTrue(ContentTypeUtil.isTextual("text/plain"));
        assertTrue(ContentTypeUtil.isTextual("text/html"));
        assertTrue(ContentTypeUtil.isTextual("text/xml; charset=UTF-8"));

        // Non‑textual content types must return false
        assertFalse(ContentTypeUtil.isTextual("application/json"));
        assertFalse(ContentTypeUtil.isTextual("image/png"));
        assertFalse(ContentTypeUtil.isTextual("application/octet-stream"));

        // The check is case‑sensitive; capitalised prefix is not recognised
        assertFalse(ContentTypeUtil.isTextual("Text/plain"));
        assertFalse(ContentTypeUtil.isTextual("TEXT/HTML"));
    }
}
