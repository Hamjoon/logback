package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ContentTypeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Unit tests for {@link ContentTypeUtil}.
 *
 * These tests cover all logical branches of the two public static methods:
 * <ul>
 *   <li>{@link ContentTypeUtil#isTextual(String)}</li>
 *   <li>{@link ContentTypeUtil#getSubType(String)}</li>
 * </ul>
 *
 * The test cases include null handling, empty strings, normal values,
 * edge‑case positions of the '/' character and case‑sensitivity checks.
 */
public class ContentTypeUtilTest {

    // -----------------------------------------------------------------------
    // Tests for isTextual(String)
    // -----------------------------------------------------------------------

    @Test
    public void isTextualShouldReturnFalseWhenContextIsNull() {
        assertFalse(ContentTypeUtil.isTextual(null));
    }

    @Test
    public void isTextualShouldReturnFalseForEmptyString() {
        assertFalse(ContentTypeUtil.isTextual(""));
    }

    @Test
    public void isTextualShouldReturnTrueWhenStringStartsWithText() {
        assertTrue(ContentTypeUtil.isTextual("text"));
        assertTrue(ContentTypeUtil.isTextual("text/plain"));
        assertTrue(ContentTypeUtil.isTextual("textual"));
        assertTrue(ContentTypeUtil.isTextual("textplain")); // no slash but still starts with "text"
    }

    @Test
    public void isTextualShouldBeCaseSensitive() {
        assertFalse(ContentTypeUtil.isTextual("TEXT/plain"));
        assertFalse(ContentTypeUtil.isTextual("Text/html"));
    }

    @Test
    public void isTextualShouldReturnFalseForNonTextualTypes() {
        assertFalse(ContentTypeUtil.isTextual("application/json"));
        assertFalse(ContentTypeUtil.isTextual("image/png"));
        assertFalse(ContentTypeUtil.isTextual("audio/mpeg"));
    }

    // -----------------------------------------------------------------------
    // Tests for getSubType(String)
    // -----------------------------------------------------------------------

    @Test
    public void getSubTypeShouldReturnNullWhenContextIsNull() {
        assertNull(ContentTypeUtil.getSubType(null));
    }

    @Test
    public void getSubTypeShouldReturnNullWhenNoSlashPresent() {
        assertNull(ContentTypeUtil.getSubType("textplain"));
        assertNull(ContentTypeUtil.getSubType("applicationjson"));
    }

    @Test
    public void getSubTypeShouldReturnNullWhenSlashIsLastCharacter() {
        assertNull(ContentTypeUtil.getSubType("text/"));
        assertNull(ContentTypeUtil.getSubType("/"));
    }

    @Test
    public void getSubTypeShouldReturnSubTypeAfterFirstSlash() {
        assertEquals("plain", ContentTypeUtil.getSubType("text/plain"));
        assertEquals("json", ContentTypeUtil.getSubType("application/json"));
        assertEquals("vnd.ms-excel", ContentTypeUtil.getSubType("application/vnd.ms-excel"));
    }

    @Test
    public void getSubTypeShouldHandleMultipleSlashesCorrectly() {
        // Only the part after the first '/' is returned
        assertEquals("json; charset=utf-8", ContentTypeUtil.getSubType("application/json; charset=utf-8"));
    }

    @Test
    public void getSubTypeShouldHandleSlashAtBeginning() {
        assertEquals("json", ContentTypeUtil.getSubType("/json"));
    }

    @Test
    public void getSubTypeShouldHandleUnicodeCharacters() {
        String unicodeType = "text/✓✓✓";
        assertEquals("✓✓✓", ContentTypeUtil.getSubType(unicodeType));
    }

    @Test
    public void getSubTypeShouldReturnNullForStringEndingWithSlashEvenIfLengthIsTwo() {
        assertNull(ContentTypeUtil.getSubType("a/"));
    }

    @Test
    public void getSubTypeShouldReturnCorrectSubstringWhenSlashIsInMiddle() {
        String complex = "foo/bar/baz";
        // Expected: everything after the first '/', i.e., "bar/baz"
        assertEquals("bar/baz", ContentTypeUtil.getSubType(complex));
    }

    // -----------------------------------------------------------------------
    // Combined sanity checks (optional but useful)
    // -----------------------------------------------------------------------

    @Test
    public void combinedCheckIsTextualAndSubType() {
        String ct = "text/html";
        assertTrue(ContentTypeUtil.isTextual(ct));
        assertEquals("html", ContentTypeUtil.getSubType(ct));
    }
}
