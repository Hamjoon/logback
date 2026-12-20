package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ContentTypeUtilTest {

    /* ----------------------------------------------------------------------
     * Tests for isTextual(String)
     * ---------------------------------------------------------------------- */

    @Test
    public void isTextual_returnsFalseWhenArgumentIsNull() {
        assertFalse(ContentTypeUtil.isTextual(null));
    }

    @Test
    public void isTextual_returnsFalseForEmptyString() {
        assertFalse(ContentTypeUtil.isTextual(""));
    }

    @Test
    public void isTextual_returnsTrueWhenStringStartsExactlyWithText() {
        assertTrue(ContentTypeUtil.isTextual("text"));
        assertTrue(ContentTypeUtil.isTextual("text/plain"));
        assertTrue(ContentTypeUtil.isTextual("text/html; charset=UTF-8"));
    }

    @Test
    public void isTextual_isCaseSensitive() {
        assertFalse(ContentTypeUtil.isTextual("Text/plain"));
        assertFalse(ContentTypeUtil.isTextual("TEXT"));
    }

    @Test
    public void isTextual_returnsTrueForLongerWordsThatStartWithText() {
        // According to the implementation, any string that begins with the literal "text"
        // will be considered textual, even if the word is longer.
        assertTrue(ContentTypeUtil.isTextual("textual"));
        assertTrue(ContentTypeUtil.isTextual("text123"));
    }

    @Test
    public void isTextual_returnsFalseWhenTextIsNotAtStart() {
        assertFalse(ContentTypeUtil.isTextual("application/text"));
        assertFalse(ContentTypeUtil.isTextual("mytext"));
    }

    @Test
    public void isTextual_handlesLeadingWhitespace() {
        // Whitespace is part of the string; the method does a literal startsWith.
        assertFalse(ContentTypeUtil.isTextual(" text/plain"));
        assertFalse(ContentTypeUtil.isTextual("\ttext/xml"));
    }

    /* ----------------------------------------------------------------------
     * Tests for getSubType(String)
     * ---------------------------------------------------------------------- */

    @Test
    public void getSubType_returnsNullWhenArgumentIsNull() {
        assertNull(ContentTypeUtil.getSubType(null));
    }

    @Test
    public void getSubType_returnsNullWhenNoSlashIsPresent() {
        assertNull(ContentTypeUtil.getSubType("application"));
        assertNull(ContentTypeUtil.getSubType("plain"));
        assertNull(ContentTypeUtil.getSubType(""));
    }

    @Test
    public void getSubType_returnsNullWhenSlashIsLastCharacter() {
        assertNull(ContentTypeUtil.getSubType("application/"));
        assertNull(ContentTypeUtil.getSubType("/"));
    }

    @Test
    public void getSubType_returnsSubstringAfterFirstSlash() {
        assertEquals("plain", ContentTypeUtil.getSubType("text/plain"));
        assertEquals("json", ContentTypeUtil.getSubType("application/json"));
        assertEquals("vnd.api+json", ContentTypeUtil.getSubType("application/vnd.api+json"));
    }

    @Test
    public void getSubType_ignoresAdditionalSlashesBeyondFirst() {
        // Only the part after the first '/' is returned, including any further '/' characters.
        assertEquals("vnd.api+json; charset=utf-8", ContentTypeUtil.getSubType("application/vnd.api+json; charset=utf-8"));
        assertEquals("json; version=2/extra", ContentTypeUtil.getSubType("application/json; version=2/extra"));
    }

    @Test
    public void getSubType_handlesSlashAtStart() {
        // A leading slash results in the substring after it.
        assertEquals("json", ContentTypeUtil.getSubType("/json"));
        assertEquals("xml; charset=UTF-8", ContentTypeUtil.getSubType("/xml; charset=UTF-8"));
    }

    @Test
    public void getSubType_preservesWhitespaceAndCase() {
        assertEquals("  JSON  ", ContentTypeUtil.getSubType("application/  JSON  "));
        assertEquals("HTML", ContentTypeUtil.getSubType("text/HTML"));
    }

    @Test
    public void getSubType_returnsEmptyStringWhenSlashIsImmediatelyFollowedByEnd() {
        // This case is already covered by the "slash is last character" test (returns null),
        // but we also verify that a slash followed by an empty string (i.e., length == index+1)
        // yields null, not an empty string.
        assertNull(ContentTypeUtil.getSubType("type/"));
    }

    @Test
    public void getSubType_behavesCorrectlyWithMultipleOccurrencesOfSlash() {
        // The method should stop searching after the first slash.
        String complex = "type/sub/type/extra";
        // Expected: everything after the first slash, i.e., "sub/type/extra"
        assertEquals("sub/type/extra", ContentTypeUtil.getSubType(complex));
    }

    @Test
    public void getSubType_handlesUnicodeCharacters() {
        assertEquals("✓", ContentTypeUtil.getSubType("application/✓"));
        assertEquals("数据", ContentTypeUtil.getSubType("text/数据"));
    }

    @Test
    public void getSubType_isConsistentWithNullAndEmptyInputs() {
        assertNull(ContentTypeUtil.getSubType(null));
        assertNull(ContentTypeUtil.getSubType(""));
        assertNull(ContentTypeUtil.getSubType("noslash"));
        assertNull(ContentTypeUtil.getSubType("endswithslash/"));
    }

    @Test
    public void getSubType_returnsSameStringWhenOnlySlashPresent() {
        // The only slash character results in an empty substring after it,
        // which the implementation treats as null because subTypeStartIndex == length.
        assertNull(ContentTypeUtil.getSubType("/"));
    }

    @Test
    public void getSubType_combinedWithIsTextualLogic() {
        // Verify a realistic scenario: a textual content type should still return its subtype correctly.
        String ct = "text/plain; charset=UTF-8";
        assertTrue(ContentTypeUtil.isTextual(ct));
        assertEquals("plain; charset=UTF-8", ContentTypeUtil.getSubType(ct));
    }

    @Test
    public void getSubType_returnsCorrectSubtypeWhenPrefixIsEmpty() {
        // Empty prefix before '/' is allowed; the method should return the part after '/'.
        assertEquals("json", ContentTypeUtil.getSubType("/json"));
    }

    @Test
    public void getSubType_doesNotTrimResult() {
        // The method does not trim whitespace; the test ensures that behavior.
        assertEquals(" json ", ContentTypeUtil.getSubType("type/ json "));
    }
}
