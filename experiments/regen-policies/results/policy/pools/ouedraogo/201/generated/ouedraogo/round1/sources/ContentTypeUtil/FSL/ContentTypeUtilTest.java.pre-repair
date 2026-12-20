package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ContentTypeUtilTest {

    /* --------------------------------------------------------------------- */
    /* Tests for isTextual                                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void isTextualShouldReturnFalseForNull() {
        assertFalse(ContentTypeUtil.isTextual(null));
    }

    @Test
    public void isTextualShouldReturnFalseForEmptyString() {
        assertFalse(ContentTypeUtil.isTextual(""));
    }

    @Test
    public void isTextualShouldReturnFalseWhenNotStartingWithText() {
        assertFalse(ContentTypeUtil.isTextual("application/json"));
        assertFalse(ContentTypeUtil.isTextual("TEXT/html")); // case‑sensitive
        assertFalse(ContentTypeUtil.isTextual("  text/plain"));
        assertFalse(ContentTypeUtil.isTextual("txt"));
    }

    @Test
    public void isTextualShouldReturnTrueWhenStartingWithText() {
        assertTrue(ContentTypeUtil.isTextual("text"));
        assertTrue(ContentTypeUtil.isTextual("text/plain"));
        assertTrue(ContentTypeUtil.isTextual("text/html; charset=UTF-8"));
        assertTrue(ContentTypeUtil.isTextual("text/xml"));
    }

    @Test
    public void isTextualShouldHandleWhitespaceAndSpecialChars() {
        assertTrue(ContentTypeUtil.isTextual("text/"));
        assertTrue(ContentTypeUtil.isTextual("text   "));
        assertTrue(ContentTypeUtil.isTextual("text123"));
    }

    /* --------------------------------------------------------------------- */
    /* Tests for getSubType                                                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void getSubTypeShouldReturnNullForNullInput() {
        assertNull(ContentTypeUtil.getSubType(null));
    }

    @Test
    public void getSubTypeShouldReturnNullWhenNoSlashPresent() {
        assertNull(ContentTypeUtil.getSubType("application"));
        assertNull(ContentTypeUtil.getSubType("json"));
        assertNull(ContentTypeUtil.getSubType(""));
    }

    @Test
    public void getSubTypeShouldReturnNullWhenSlashIsLastCharacter() {
        assertNull(ContentTypeUtil.getSubType("application/"));
        assertNull(ContentTypeUtil.getSubType("text/"));
    }

    @Test
    public void getSubTypeShouldReturnSubstringAfterFirstSlash() {
        assertEquals("json", ContentTypeUtil.getSubType("application/json"));
        assertEquals("html", ContentTypeUtil.getSubType("text/html"));
        assertEquals("plain; charset=UTF-8", ContentTypeUtil.getSubType("text/plain; charset=UTF-8"));
        assertEquals("vnd.api+json", ContentTypeUtil.getSubType("application/vnd.api+json"));
    }

    @Test
    public void getSubTypeShouldHandleSlashAtBeginning() {
        assertEquals("json", ContentTypeUtil.getSubType("/json"));
        assertEquals("", ContentTypeUtil.getSubType("/")); // edge case: slash at start and end -> length == 1, subTypeStartIndex == 1 == length => null per implementation, but here length is 1, start index 1, so should return null. Verify:
        assertNull(ContentTypeUtil.getSubType("/"));
    }

    @Test
    public void getSubTypeShouldIgnoreAdditionalSlashesAfterFirst() {
        // Only the part after the first slash is returned, even if more slashes exist.
        assertEquals("vnd.api+json", ContentTypeUtil.getSubType("application/vnd.api+json"));
        assertEquals("sub/type/extra", ContentTypeUtil.getSubType("type/sub/type/extra"));
    }

    @Test
    public void getSubTypeShouldPreserveWhitespaceAndCase() {
        assertEquals(" JSON ", ContentTypeUtil.getSubType("application/ JSON "));
        assertEquals("HTML", ContentTypeUtil.getSubType("text/HTML"));
    }

    @Test
    public void getSubTypeShouldWorkWithMultipleCharactersAndSymbols() {
        assertEquals("x-y_z+1", ContentTypeUtil.getSubType("custom/x-y_z+1"));
        assertEquals("12345", ContentTypeUtil.getSubType("num/12345"));
    }
}
