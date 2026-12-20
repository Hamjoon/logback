package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class ContentTypeUtilTest {

    /* --------------------------------------------------------------------- */
    /*  Tests for ContentTypeUtil.isTextual(String)                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsTextual_WithTypicalTextualContentType_ShouldReturnTrue() {
        assertTrue(ContentTypeUtil.isTextual("text/plain"));
        assertTrue(ContentTypeUtil.isTextual("text/html"));
        assertTrue(ContentTypeUtil.isTextual("text"));
    }

    @Test
    public void testIsTextual_WithNonTextualContentType_ShouldReturnFalse() {
        assertFalse(ContentTypeUtil.isTextual("application/json"));
        assertFalse(ContentTypeUtil.isTextual("image/png"));
        assertFalse(ContentTypeUtil.isTextual("binary/data"));
    }

    @Test
    public void testIsTextual_WithNullInput_ShouldReturnFalse() {
        assertFalse(ContentTypeUtil.isTextual(null));
    }

    @Test
    public void testIsTextual_WithEmptyString_ShouldReturnFalse() {
        assertFalse(ContentTypeUtil.isTextual(""));
    }

    @Test
    public void testIsTextual_CaseSensitivity_ShouldBeCaseSensitive() {
        // startsWith is case‑sensitive; only lower‑case "text" matches
        assertFalse(ContentTypeUtil.isTextual("Text/plain"));
        assertFalse(ContentTypeUtil.isTextual("TEXT/HTML"));
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for ContentTypeUtil.getSubType(String)                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetSubType_TypicalContentType_ShouldReturnSubType() {
        assertEquals("plain", ContentTypeUtil.getSubType("text/plain"));
        assertEquals("json", ContentTypeUtil.getSubType("application/json"));
        assertEquals("xml", ContentTypeUtil.getSubType("application/xml"));
    }

    @Test
    public void testGetSubType_NoSlash_ShouldReturnNull() {
        assertNull(ContentTypeUtil.getSubType("textplain"));
        assertNull(ContentTypeUtil.getSubType("applicationjson"));
        assertNull(ContentTypeUtil.getSubType(""));
    }

    @Test
    public void testGetSubType_NullInput_ShouldReturnNull() {
        assertNull(ContentTypeUtil.getSubType(null));
    }

    @Test
    public void testGetSubType_SlashAtEnd_ShouldReturnNull() {
        assertNull(ContentTypeUtil.getSubType("text/"));
        assertNull(ContentTypeUtil.getSubType("application/"));
    }

    @Test
    public void testGetSubType_SlashAtStart_ShouldReturnRemainingString() {
        assertEquals("plain", ContentTypeUtil.getSubType("/plain"));
        assertEquals("json", ContentTypeUtil.getSubType("/json"));
    }

    @Test
    public void testGetSubType_MultipleSlashes_ShouldReturnAfterFirstSlash() {
        assertEquals("b/c", ContentTypeUtil.getSubType("a/b/c"));
        assertEquals("json; charset=utf-8", ContentTypeUtil.getSubType("application/json; charset=utf-8"));
    }
}
