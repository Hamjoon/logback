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
        // Null input should return false
        assertFalse(ContentTypeUtil.isTextual(null));

        // Empty string does not start with "text"
        assertFalse(ContentTypeUtil.isTextual(""));

        // Exact "text" prefix – should be true
        assertTrue(ContentTypeUtil.isTextual("text"));
        assertTrue(ContentTypeUtil.isTextual("text/plain"));
        assertTrue(ContentTypeUtil.isTextual("text/html; charset=UTF-8"));
        assertTrue(ContentTypeUtil.isTextual("textual")); // starts with "text"

        // Non‑textual content types – should be false
        assertFalse(ContentTypeUtil.isTextual("application/json"));
        assertFalse(ContentTypeUtil.isTextual("image/png"));
        assertFalse(ContentTypeUtil.isTextual("TEXT/plain")); // case‑sensitive

        // Using Hamcrest for a more expressive assertion
        assertThat(ContentTypeUtil.isTextual("text/xml"), Matchers.is(true));
        assertThat(ContentTypeUtil.isTextual("application/xml"), Matchers.is(false));
    }
}
