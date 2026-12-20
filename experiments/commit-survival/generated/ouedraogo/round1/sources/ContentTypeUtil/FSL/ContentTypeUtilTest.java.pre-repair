package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class ContentTypeUtilTest {

    /* -------------------- isTextual() tests -------------------- */

    @Test
    public void testIsTextual_NullInput() {
        assertFalse(ContentTypeUtil.isTextual(null));
    }

    @Test
    public void testIsTextual_EmptyString() {
        assertFalse(ContentTypeUtil.isTextual(""));
    }

    @Test
    public void testIsTextual_PositiveExactMatch() {
        assertTrue(ContentTypeUtil.isTextual("text"));
        assertTrue(ContentTypeUtil.isTextual("text/plain"));
        assertTrue(ContentTypeUtil.isTextual("text/html"));
        assertTrue(ContentTypeUtil.isTextual("text/xml"));
    }

    @Test
    public void testIsTextual_PositiveWithParameters() {
        assertTrue(ContentTypeUtil.isTextual("text/plain; charset=UTF-8"));
        assertTrue(ContentTypeUtil.isTextual("text/html; version=2.0"));
    }

    @Test
    public void testIsTextual_NegativeDifferentPrefix() {
        assertFalse(ContentTypeUtil.isTextual("application/json"));
        assertFalse(ContentTypeUtil.isTextual("image/png"));
        assertFalse(ContentTypeUtil.isTextual("TEXT/plain")); // case‑sensitive
    }

    @Test
    public void testIsTextual_NegativeSimilarPrefix() {
        assertFalse(ContentTypeUtil.isTextual("texthtml"));
        assertFalse(ContentTypeUtil.isTextual("textual"));
        assertFalse(ContentTypeUtil.isTextual("text ")); // trailing space
        assertFalse(ContentTypeUtil.isTextual(" text/plain")); // leading space
    }

    /* -------------------- getSubType() tests -------------------- */

    @Test
    public void testGetSubType_NullInput() {
        assertNull(ContentTypeUtil.getSubType(null));
    }

    @Test
    public void testGetSubType_NoSlash() {
        assertNull(ContentTypeUtil.getSubType("textplain"));
        assertNull(ContentTypeUtil.getSubType(""));
    }

    @Test
    public void testGetSubType_SlashAtEnd() {
        assertNull(ContentTypeUtil.getSubType("text/"));
        assertNull(ContentTypeUtil.getSubType("/"));
    }

    @Test
    public void testGetSubType_SimpleSubType() {
        assertEquals("plain", ContentTypeUtil.getSubType("text/plain"));
        assertEquals("html", ContentTypeUtil.getSubType("text/html"));
        assertEquals("json", ContentTypeUtil.getSubType("application/json"));
    }

    @Test
    public void testGetSubType_SubTypeWithParameters() {
        assertEquals("plain; charset=UTF-8", ContentTypeUtil.getSubType("text/plain; charset=UTF-8"));
        assertEquals("html; version=2.0", ContentTypeUtil.getSubType("text/html; version=2.0"));
    }

    @Test
    public void testGetSubType_MultipleSlashes() {
        // Only the first slash is considered a separator.
        assertEquals("subtype/extra", ContentTypeUtil.getSubType("type/subtype/extra"));
        assertEquals("/leadingSlash", ContentTypeUtil.getSubType("type//leadingSlash"));
    }

    @Test
    public void testGetSubType_LeadingSlashOnly() {
        // When the first character is '/', the subtype starts at index 1.
        assertEquals("foo", ContentTypeUtil.getSubType("/foo"));
    }

    @Test
    public void testGetSubType_WhitespacePreservation() {
        // The method does not trim; whitespace is part of the result.
        assertEquals(" plain ", ContentTypeUtil.getSubType("text/ plain "));
        assertEquals(" ", ContentTypeUtil.getSubType("text/ "));
    }

    @Test
    public void testGetSubType_NonAsciiCharacters() {
        assertEquals("ñññ", ContentTypeUtil.getSubType("type/ñññ"));
        assertEquals("数据", ContentTypeUtil.getSubType("application/数据"));
    }

    @Test
    public void testGetSubType_ComplexEdgeCases() {
        // Very long string with many characters
        String longContext = "application/" + "a".repeat(1000);
        assertEquals("a".repeat(1000), ContentTypeUtil.getSubType(longContext));

        // Subtype containing another slash but no characters after the first slash
        assertEquals("", ContentTypeUtil.getSubType("type/"));
        // The implementation returns null for a trailing slash, but we already covered that.
        // Here we explicitly verify that an empty subtype after the slash is treated as null.
        assertNull(ContentTypeUtil.getSubType("type/"));
    }
}
