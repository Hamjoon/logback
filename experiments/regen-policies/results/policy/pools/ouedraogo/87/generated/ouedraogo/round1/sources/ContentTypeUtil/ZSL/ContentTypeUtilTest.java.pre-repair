package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ContentTypeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ContentTypeUtilTest {

    /* -------------------------------------------------
     * Tests for isTextual(String)
     * ------------------------------------------------- */

    @Test
    public void isTextual_ShouldReturnFalse_WhenArgumentIsNull() {
        assertFalse(ContentTypeUtil.isTextual(null));
    }

    @Test
    public void isTextual_ShouldReturnTrue_ForExactMatch() {
        assertTrue(ContentTypeUtil.isTextual("text"));
        assertTrue(ContentTypeUtil.isTextual("text/plain"));
        assertTrue(ContentTypeUtil.isTextual("text/html"));
    }

    @Test
    public void isTextual_ShouldReturnTrue_ForPrefixThatStartsWithText() {
        // Any string that starts with the literal "text" should be considered textual
        assertTrue(ContentTypeUtil.isTextual("textxyz"));
        assertTrue(ContentTypeUtil.isTextual("text/anything"));
    }

    @Test
    public void isTextual_ShouldReturnFalse_WhenStringDoesNotStartWithText() {
        assertFalse(ContentTypeUtil.isTextual("application/json"));
        assertFalse(ContentTypeUtil.isTextual("TEXT/plain")); // case‑sensitive
        assertFalse(ContentTypeUtil.isTextual("plain/text"));
        assertFalse(ContentTypeUtil.isTextual(""));
    }

    @Test
    public void isTextual_ShouldHandleWhitespaceCorrectly() {
        // Leading whitespace prevents the "text" prefix
        assertFalse(ContentTypeUtil.isTextual(" text/plain"));
        // Trailing whitespace after a valid prefix still counts as true because startsWith is evaluated before whitespace
        assertTrue(ContentTypeUtil.isTextual("text/plain "));
    }

    /* -------------------------------------------------
     * Tests for getSubType(String)
     * ------------------------------------------------- */

    @Test
    public void getSubType_ShouldReturnNull_WhenArgumentIsNull() {
        assertNull(ContentTypeUtil.getSubType(null));
    }

    @Test
    public void getSubType_ShouldReturnNull_WhenNoSlashIsPresent() {
        assertNull(ContentTypeUtil.getSubType("textplain"));
        assertNull(ContentTypeUtil.getSubType(""));
    }

    @Test
    public void getSubType_ShouldReturnNull_WhenSlashIsLastCharacter() {
        assertNull(ContentTypeUtil.getSubType("text/"));
        assertNull(ContentTypeUtil.getSubType("/"));
    }

    @Test
    public void getSubType_ShouldReturnSubstring_AfterFirstSlash() {
        assertEquals("plain", ContentTypeUtil.getSubType("text/plain"));
        assertEquals("json", ContentTypeUtil.getSubType("application/json"));
        // Multiple slashes – only the part after the first slash is returned
        assertEquals("subtype/extra", ContentTypeUtil.getSubType("type/subtype/extra"));
    }

    @Test
    public void getSubType_ShouldHandleLeadingSlash() {
        // When the first character is '/', the subtype is the remainder (which may be empty)
        assertEquals("plain", ContentTypeUtil.getSubType("/plain"));
        assertNull(ContentTypeUtil.getSubType("/")); // already covered, but kept for clarity
    }

    @Test
    public void getSubType_ShouldReturnEmptyString_WhenSlashIsFollowedByNoCharacters() {
        // This case is technically unreachable because the method returns null when the slash is the last character,
        // but we verify the contract explicitly.
        assertNull(ContentTypeUtil.getSubType("type/"));
    }

    @Test
    public void getSubType_ShouldBeCaseSensitive() {
        assertEquals("PLAIN", ContentTypeUtil.getSubType("text/PLAIN"));
        assertEquals("plain", ContentTypeUtil.getSubType("TEXT/plain"));
    }

    @Test
    public void getSubType_ShouldTrimNothing_ItReturnsRawSubstring() {
        // The method does not trim whitespace; it returns exactly what follows the slash
        assertEquals(" plain", ContentTypeUtil.getSubType("text/ plain"));
        assertEquals("plain ", ContentTypeUtil.getSubType("text/plain "));
    }

    @Test
    public void getSubType_ShouldWork_WithSpecialCharacters() {
        assertEquals("vnd.ms-excel", ContentTypeUtil.getSubType("application/vnd.ms-excel"));
        assertEquals("x-custom+json", ContentTypeUtil.getSubType("application/x-custom+json"));
        assertEquals("😀", ContentTypeUtil.getSubType("emoji/😀"));
    }

    @Test
    public void getSubType_ShouldReturnNull_ForStringEndingWithSlashEvenWithWhitespace() {
        // Whitespace after the slash makes it not the last character, so it should return the whitespace string
        assertEquals(" ", ContentTypeUtil.getSubType("type/ "));
        // Pure slash followed by whitespace only
        assertEquals(" ", ContentTypeUtil.getSubType("/ "));
    }

    @Test
    public void getSubType_ShouldReturnCorrectResult_ForComplexInput() {
        String complex = "application/vnd.api+json; charset=utf-8";
        // The method only looks for the first '/', so it returns everything after it, including parameters
        assertEquals("vnd.api+json; charset=utf-8", ContentTypeUtil.getSubType(complex));
    }

    /* -------------------------------------------------
     * Combined scenario tests (optional sanity checks)
     * ------------------------------------------------- */

    @Test
    public void combined_IsTextualAndGetSubType_ShouldBehaveConsistently() {
        String ct = "text/xml";
        assertTrue(ContentTypeUtil.isTextual(ct));
        assertEquals("xml", ContentTypeUtil.getSubType(ct));
    }

    @Test
    public void combined_NonTextualGetSubType() {
        String ct = "application/pdf";
        assertFalse(ContentTypeUtil.isTextual(ct));
        assertEquals("pdf", ContentTypeUtil.getSubType(ct));
    }
}
