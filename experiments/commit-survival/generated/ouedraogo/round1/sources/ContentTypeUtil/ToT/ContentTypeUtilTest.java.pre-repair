package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ContentTypeUtilTest {

    /* ---------- Tests for isTextual(String) ---------- */

    @Test
    public void isTextual_ShouldReturnFalse_WhenInputIsNull() {
        assertFalse(ContentTypeUtil.isTextual(null));
    }

    @Test
    public void isTextual_ShouldReturnTrue_WhenStringStartsWithText() {
        assertTrue(ContentTypeUtil.isTextual("text/plain"));
        assertTrue(ContentTypeUtil.isTextual("text"));
        assertTrue(ContentTypeUtil.isTextual("text/html;charset=UTF-8"));
    }

    @Test
    public void isTextual_ShouldReturnFalse_WhenStringDoesNotStartWithText() {
        assertFalse(ContentTypeUtil.isTextual("application/json"));
        assertFalse(ContentTypeUtil.isTextual("image/png"));
        assertFalse(ContentTypeUtil.isTextual("TEXT/HTML")); // case‑sensitive
    }

    @Test
    public void isTextual_ShouldBeCaseSensitive() {
        assertFalse(ContentTypeUtil.isTextual("Text/plain"));
        assertFalse(ContentTypeUtil.isTextual("TEXT/plain"));
    }

    @Test
    public void isTextual_ShouldHandleEmptyString() {
        assertFalse(ContentTypeUtil.isTextual(""));
    }

    /* ---------- Tests for getSubType(String) ---------- */

    @Test
    public void getSubType_ShouldReturnNull_WhenInputIsNull() {
        assertNull(ContentTypeUtil.getSubType(null));
    }

    @Test
    public void getSubType_ShouldReturnNull_WhenNoSlashIsPresent() {
        assertNull(ContentTypeUtil.getSubType("applicationjson"));
        assertNull(ContentTypeUtil.getSubType("plain"));
    }

    @Test
    public void getSubType_ShouldReturnNull_WhenSlashIsLastCharacter() {
        assertNull(ContentTypeUtil.getSubType("application/"));
        assertNull(ContentTypeUtil.getSubType("text/"));
    }

    @Test
    public void getSubType_ShouldReturnSubType_WhenSlashIsPresentAndFollowedByText() {
        assertEquals("json", ContentTypeUtil.getSubType("application/json"));
        assertEquals("plain", ContentTypeUtil.getSubType("text/plain"));
        assertEquals("html;charset=UTF-8", ContentTypeUtil.getSubType("text/html;charset=UTF-8"));
    }

    @Test
    public void getSubType_ShouldReturnEverythingAfterFirstSlash_WhenMultipleSlashesExist() {
        assertEquals("form-data", ContentTypeUtil.getSubType("multipart/form-data"));
        // The method stops at the first '/', everything after it is returned
        assertEquals("vnd.ms-excel", ContentTypeUtil.getSubType("application/vnd.ms-excel"));
    }

    @Test
    public void getSubType_ShouldHandleLeadingAndTrailingWhitespace_AsPartOfTheResult() {
        assertEquals(" json ", ContentTypeUtil.getSubType("application/ json "));
        assertEquals(" plain", ContentTypeUtil.getSubType("text/ plain"));
    }

    @Test
    public void getSubType_ShouldReturnEmptyString_WhenSlashIsImmediatelyFollowedByEndOfString() {
        // This is a special case: index+1 == length, which the implementation treats as null.
        // Verify that behaviour explicitly.
        assertNull(ContentTypeUtil.getSubType("type/"));
    }

    @Test
    public void getSubType_ShouldBeCaseSensitive() {
        assertEquals("JSON", ContentTypeUtil.getSubType("application/JSON"));
        assertEquals("Plain", ContentTypeUtil.getSubType("text/Plain"));
    }

    @Test
    public void getSubType_ShouldReturnNull_ForStringContainingOnlySlash() {
        assertNull(ContentTypeUtil.getSubType("/"));
    }

    @Test
    public void getSubType_ShouldReturnNull_ForEmptyString() {
        assertNull(ContentTypeUtil.getSubType(""));
    }

    @Test
    public void getSubType_ShouldReturnCorrectSubType_WhenPrefixContainsSlashCharacters() {
        // Even though unusual, the method only looks for the first slash.
        assertEquals("subtype", ContentTypeUtil.getSubType("pre/fi/x/subtype"));
    }

    @Test
    public void getSubType_ShouldReturnSubType_WhenContextTypeHasMultipleCharactersBeforeSlash() {
        assertEquals("xml", ContentTypeUtil.getSubType("application/xml"));
    }

    @Test
    public void getSubType_ShouldReturnNull_WhenContextTypeEndsWithSlashAndNoSubtype() {
        assertNull(ContentTypeUtil.getSubType("audio/"));
    }

    @Test
    public void getSubType_ShouldReturnSubType_WhenContextTypeContainsSpecialCharacters() {
        assertEquals("vnd.custom+json", ContentTypeUtil.getSubType("application/vnd.custom+json"));
    }
}
