package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ContentTypeUtilTest {

    /* -------------------------------------------------------
     * Tests for ContentTypeUtil.isTextual(String)
     * ------------------------------------------------------- */

    @Test
    public void isTextual_shouldReturnFalseWhenInputIsNull() {
        assertFalse(ContentTypeUtil.isTextual(null));
    }

    @Test
    public void isTextual_shouldReturnFalseForEmptyString() {
        assertFalse(ContentTypeUtil.isTextual(""));
    }

    @Test
    public void isTextual_shouldReturnTrueWhenStringStartsWithExactTextPrefix() {
        assertTrue(ContentTypeUtil.isTextual("text"));
        assertTrue(ContentTypeUtil.isTextual("text/plain"));
        assertTrue(ContentTypeUtil.isTextual("textual"));
        assertTrue(ContentTypeUtil.isTextual("textual/xyz"));
    }

    @Test
    public void isTextual_shouldBeCaseSensitive() {
        // "text" in lower‑case is required; any other case must yield false
        assertFalse(ContentTypeUtil.isTextual("Text/plain"));
        assertFalse(ContentTypeUtil.isTextual("TEXT"));
    }

    @Test
    public void isTextual_shouldReturnFalseForNonTextTypes() {
        assertFalse(ContentTypeUtil.isTextual("application/json"));
        assertFalse(ContentTypeUtil.isTextual("image/png"));
    }

    @Test
    public void isTextual_shouldReturnFalseWhenStringHasLeadingWhitespace() {
        assertFalse(ContentTypeUtil.isTextual(" text/plain"));
    }

    /* -------------------------------------------------------
     * Tests for ContentTypeUtil.getSubType(String)
     * ------------------------------------------------------- */

    @Test
    public void getSubType_shouldReturnNullWhenInputIsNull() {
        assertNull(ContentTypeUtil.getSubType(null));
    }

    @Test
    public void getSubType_shouldReturnNullWhenNoSlashIsPresent() {
        assertNull(ContentTypeUtil.getSubType(""));
        assertNull(ContentTypeUtil.getSubType("noslash"));
        assertNull(ContentTypeUtil.getSubType("textplain"));
    }

    @Test
    public void getSubType_shouldReturnPartAfterFirstSlash() {
        assertEquals("plain", ContentTypeUtil.getSubType("text/plain"));
        assertEquals("json", ContentTypeUtil.getSubType("application/json"));
        assertEquals("slash/here", ContentTypeUtil.getSubType("multiple/slash/here"));
    }

    @Test
    public void getSubType_shouldReturnNullWhenSlashIsLastCharacter() {
        assertNull(ContentTypeUtil.getSubType("text/"));
        assertNull(ContentTypeUtil.getSubType("foo/bar/")); // last slash after "bar"
    }

    @Test
    public void getSubType_shouldHandleLeadingSlash() {
        assertEquals("plain", ContentTypeUtil.getSubType("/plain"));
    }

    @Test
    public void getSubType_shouldPreserveRemainingContentAfterSlash() {
        // The method does not parse parameters; it simply returns the substring.
        assertEquals("plain; charset=UTF-8", ContentTypeUtil.getSubType("text/plain; charset=UTF-8"));
    }

    @Test
    public void getSubType_shouldHandleConsecutiveSlashes() {
        // First slash is at index 4, the substring starts at index 5.
        assertEquals("/double", ContentTypeUtil.getSubType("text//double"));
    }

    @Test
    public void getSubType_shouldBeIdempotentForValidInput() {
        String input = "application/xml";
        String first = ContentTypeUtil.getSubType(input);
        String second = ContentTypeUtil.getSubType(input);
        assertEquals(first, second);
    }

    @Test
    public void getSubType_shouldNotModifyOriginalString() {
        String original = "audio/mpeg";
        ContentTypeUtil.getSubType(original);
        // Strings are immutable; the original reference must stay unchanged.
        assertThat(original, is("audio/mpeg"));
    }
}
