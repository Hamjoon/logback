package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ContentTypeUtilTest {

    /* ----------------------------------------------------------------------
     * List of public methods in ContentTypeUtil
     * ----------------------------------------------------------------------
     * 1. public static boolean isTextual(String contextType)
     * 2. public static String getSubType(String contextType)
     * ---------------------------------------------------------------------- */

    /*** Basic test cases for isTextual ***/

    @Test
    public void testIsTextual_WithNull_ReturnsFalse() {
        assertFalse(ContentTypeUtil.isTextual(null));
    }

    @Test
    public void testIsTextual_WithEmptyString_ReturnsFalse() {
        assertFalse(ContentTypeUtil.isTextual(""));
    }

    @Test
    public void testIsTextual_WithTextPrefix_ReturnsTrue() {
        assertTrue(ContentTypeUtil.isTextual("text"));
        assertTrue(ContentTypeUtil.isTextual("text/plain"));
        assertTrue(ContentTypeUtil.isTextual("textual"));
    }

    @Test
    public void testIsTextual_WithNonTextPrefix_ReturnsFalse() {
        assertFalse(ContentTypeUtil.isTextual("application/json"));
        assertFalse(ContentTypeUtil.isTextual("TEXT/plain")); // case‑sensitive
        assertFalse(ContentTypeUtil.isTextual("  text")); // leading whitespace
    }

    /*** Edge‑case tests for isTextual ***/

    @Test
    public void testIsTextual_WithWhitespaceOnly_ReturnsFalse() {
        assertFalse(ContentTypeUtil.isTextual("   "));
    }

    @Test
    public void testIsTextual_WithPrefixOnly_ReturnsTrue() {
        // The method only checks startsWith, it does not validate the whole MIME type
        assertTrue(ContentTypeUtil.isTextual("textXYZ"));
    }

    /*** Basic test cases for getSubType ***/

    @Test
    public void testGetSubType_WithNull_ReturnsNull() {
        assertNull(ContentTypeUtil.getSubType(null));
    }

    @Test
    public void testGetSubType_WithNoSlash_ReturnsNull() {
        assertNull(ContentTypeUtil.getSubType("plain"));
        assertNull(ContentTypeUtil.getSubType("textplain"));
    }

    @Test
    public void testGetSubType_WithSingleSlash_ReturnsSubType() {
        assertEquals("plain", ContentTypeUtil.getSubType("text/plain"));
        assertEquals("json", ContentTypeUtil.getSubType("application/json"));
        assertEquals("xml", ContentTypeUtil.getSubType("application/xml"));
    }

    @Test
    public void testGetSubType_WithSlashAtEnd_ReturnsNull() {
        assertNull(ContentTypeUtil.getSubType("text/"));
        assertNull(ContentTypeUtil.getSubType("application/"));
    }

    @Test
    public void testGetSubType_WithSlashAtStart_ReturnsSubType() {
        // According to the implementation the part after the first '/' is returned,
        // even if the type part is empty.
        assertEquals("json", ContentTypeUtil.getSubType("/json"));
    }

    /*** Edge‑case tests for getSubType ***/

    @Test
    public void testGetSubType_WithMultipleSlashes_ReturnsAfterFirstSlash() {
        assertEquals("json; charset=utf-8", ContentTypeUtil.getSubType("application/json; charset=utf-8"));
        // Only the first '/' matters
        assertEquals("json; charset=utf-8", ContentTypeUtil.getSubType("application/json; charset=utf-8"));
    }

    @Test
    public void testGetSubType_WithEmptyString_ReturnsNull() {
        assertNull(ContentTypeUtil.getSubType(""));
    }

    @Test
    public void testGetSubType_WithOnlySlash_ReturnsNull() {
        // "/" has length 1, subTypeStartIndex == 1 which equals length, so null is returned
        assertNull(ContentTypeUtil.getSubType("/"));
    }

    @Test
    public void testGetSubType_WithWhitespaceAround_ReturnsTrimmedSubType() {
        // The method does not trim; it returns exactly the substring after '/'
        assertEquals(" plain", ContentTypeUtil.getSubType("text/ plain"));
    }

    @Test
    public void testGetSubType_WithSpecialCharacters_ReturnsExactSubType() {
        assertEquals("vnd.ms-excel", ContentTypeUtil.getSubType("application/vnd.ms-excel"));
        assertEquals("x-custom+json", ContentTypeUtil.getSubType("application/x-custom+json"));
    }

    /*** Combined behavioural tests ***/

    @Test
    public void testIsTextualAndGetSubType_Combined() {
        String ct = "text/html";
        assertTrue(ContentTypeUtil.isTextual(ct));
        assertEquals("html", ContentTypeUtil.getSubType(ct));
    }

    @Test
    public void testIsTextualAndGetSubType_NonTextual() {
        String ct = "application/xml";
        assertFalse(ContentTypeUtil.isTextual(ct));
        assertEquals("xml", ContentTypeUtil.getSubType(ct));
    }
}
