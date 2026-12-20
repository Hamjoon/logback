package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ContentTypeUtilTest {

    /* --------------------------------------------------------------------- *
     *  Tests for ContentTypeUtil.isTextual(String)
     * --------------------------------------------------------------------- */

    @Test
    public void testIsTextual_WithNull_returnsFalse() {
        assertFalse(ContentTypeUtil.isTextual(null));
    }

    @Test
    public void testIsTextual_WithEmptyString_returnsFalse() {
        assertFalse(ContentTypeUtil.isTextual(""));
    }

    @Test
    public void testIsTextual_WithTextPrefix_returnsTrue() {
        assertTrue(ContentTypeUtil.isTextual("text/plain"));
        assertTrue(ContentTypeUtil.isTextual("text/html"));
        assertTrue(ContentTypeUtil.isTextual("text"));
        // also works when the whole string is exactly "text"
    }

    @Test
    public void testIsTextual_WithNonTextPrefix_returnsFalse() {
        assertFalse(ContentTypeUtil.isTextual("application/json"));
        assertFalse(ContentTypeUtil.isTextual("image/png"));
        assertFalse(ContentTypeUtil.isTextual("TEXT/plain")); // case‑sensitive
    }

    @Test
    public void testIsTextual_WithWhitespaceAround_returnsFalse() {
        // The method does a simple startsWith, so leading whitespace prevents match
        assertFalse(ContentTypeUtil.isTextual("  text/plain"));
    }

    /* --------------------------------------------------------------------- *
     *  Tests for ContentTypeUtil.getSubType(String)
     * --------------------------------------------------------------------- */

    @Test
    public void testGetSubType_WithNull_returnsNull() {
        assertNull(ContentTypeUtil.getSubType(null));
    }

    @Test
    public void testGetSubType_WithNoSlash_returnsNull() {
        assertNull(ContentTypeUtil.getSubType("textplain"));
        assertNull(ContentTypeUtil.getSubType("applicationjson"));
    }

    @Test
    public void testGetSubType_WithSlashAtEnd_returnsNull() {
        assertNull(ContentTypeUtil.getSubType("text/"));
        assertNull(ContentTypeUtil.getSubType("application/"));
    }

    @Test
    public void testGetSubType_WithSingleSlash_returnsSubType() {
        assertEquals("plain", ContentTypeUtil.getSubType("text/plain"));
        assertEquals("json", ContentTypeUtil.getSubType("application/json"));
    }

    @Test
    public void testGetSubType_WithMultipleSlashes_returnsAfterFirstSlash() {
        // Only the first '/' is considered
        assertEquals("vnd.api+json", ContentTypeUtil.getSubType("application/vnd.api+json"));
        assertEquals("sub/part", ContentTypeUtil.getSubType("type/sub/part"));
    }

    @Test
    public void testGetSubType_WithLeadingSlash_returnsRest() {
        assertEquals("plain", ContentTypeUtil.getSubType("/plain"));
        assertEquals("a", ContentTypeUtil.getSubType("/a"));
    }

    @Test
    public void testGetSubType_WithEmptyString_returnsNull() {
        assertNull(ContentTypeUtil.getSubType(""));
    }

    @Test
    public void testGetSubType_WithOnlySlash_returnsNull() {
        assertNull(ContentTypeUtil.getSubType("/"));
    }

    @Test
    public void testGetSubType_WithWhitespacePreserved() {
        // The method does not trim whitespace
        assertEquals(" plain", ContentTypeUtil.getSubType("text/ plain"));
        assertEquals("plain ", ContentTypeUtil.getSubType("text/plain "));
    }

    /* --------------------------------------------------------------------- *
     *  Combined behavioural checks (optional, but useful)
     * --------------------------------------------------------------------- */

    @Test
    public void testIsTextualAndGetSubType_CombinedScenarios() {
        String ct = "text/xml";
        assertTrue(ContentTypeUtil.isTextual(ct));
        assertEquals("xml", ContentTypeUtil.getSubType(ct));

        ct = "application/octet-stream";
        assertFalse(ContentTypeUtil.isTextual(ct));
        assertEquals("octet-stream", ContentTypeUtil.getSubType(ct));
    }
}
