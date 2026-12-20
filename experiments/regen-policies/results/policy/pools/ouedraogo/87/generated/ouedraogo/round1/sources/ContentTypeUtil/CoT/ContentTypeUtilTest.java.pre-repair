package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ContentTypeUtilTest {

    // ----------------------------------------------------------------------
    // List of public methods in ContentTypeUtil
    // ----------------------------------------------------------------------
    // 1. public static boolean isTextual(String contextType)
    // 2. public static String getSubType(String contextType)

    // ----------------------------------------------------------------------
    // Basic functionality tests
    // ----------------------------------------------------------------------

    @Test
    public void testIsTextual_WithTextPrefix_ShouldReturnTrue() {
        assertTrue(ContentTypeUtil.isTextual("text/plain"));
        assertTrue(ContentTypeUtil.isTextual("text/html"));
        assertTrue(ContentTypeUtil.isTextual("text"));
    }

    @Test
    public void testIsTextual_WithoutTextPrefix_ShouldReturnFalse() {
        assertFalse(ContentTypeUtil.isTextual("application/json"));
        assertFalse(ContentTypeUtil.isTextual("image/png"));
        assertFalse(ContentTypeUtil.isTextual("TEXT/plain")); // case‑sensitive
    }

    @Test
    public void testGetSubType_WithValidSlash_ShouldReturnSubType() {
        assertEquals("plain", ContentTypeUtil.getSubType("text/plain"));
        assertEquals("json", ContentTypeUtil.getSubType("application/json"));
        assertEquals("vnd.api+json", ContentTypeUtil.getSubType("application/vnd.api+json"));
    }

    // ----------------------------------------------------------------------
    // Edge case and exception handling tests
    // ----------------------------------------------------------------------

    @Test
    public void testIsTextual_NullInput_ShouldReturnFalse() {
        assertFalse(ContentTypeUtil.isTextual(null));
    }

    @Test
    public void testIsTextual_EmptyString_ShouldReturnFalse() {
        assertFalse(ContentTypeUtil.isTextual(""));
    }

    @Test
    public void testGetSubType_NullInput_ShouldReturnNull() {
        assertNull(ContentTypeUtil.getSubType(null));
    }

    @Test
    public void testGetSubType_EmptyString_ShouldReturnNull() {
        assertNull(ContentTypeUtil.getSubType(""));
    }

    @Test
    public void testGetSubType_NoSlash_ShouldReturnNull() {
        assertNull(ContentTypeUtil.getSubType("textplain"));
        assertNull(ContentTypeUtil.getSubType("applicationjson"));
    }

    @Test
    public void testGetSubType_SlashAtEnd_ShouldReturnNull() {
        assertNull(ContentTypeUtil.getSubType("text/"));
        assertNull(ContentTypeUtil.getSubType("application/"));
    }

    @Test
    public void testGetSubType_SlashAtStart_ShouldReturnRemaining() {
        // According to the implementation, the prefix before '/' is ignored.
        assertEquals("json", ContentTypeUtil.getSubType("/json"));
        assertEquals("plain", ContentTypeUtil.getSubType("/plain"));
    }

    @Test
    public void testGetSubType_MultipleSlashes_ShouldReturnAfterFirstSlash() {
        assertEquals("vnd.api+json", ContentTypeUtil.getSubType("application/vnd.api+json"));
        assertEquals("subtype/extra", ContentTypeUtil.getSubType("type/subtype/extra"));
    }

    @Test
    public void testIsTextual_StringStartingWithTextButNotPrefix_ShouldBeCaseSensitive() {
        // "textual" does not start with "text" as a separate token, but starts with those letters.
        // The method uses startsWith, so it will return true.
        assertTrue(ContentTypeUtil.isTextual("textual"));
    }

    @Test
    public void testIsTextual_StringStartsWithWhitespaceAndText_ShouldReturnFalse() {
        assertFalse(ContentTypeUtil.isTextual(" text/plain"));
    }

    @Test
    public void testGetSubType_WhitespaceAroundSlash_ShouldPreserveWhitespace() {
        assertEquals(" plain", ContentTypeUtil.getSubType("text/ plain"));
        assertEquals("plain ", ContentTypeUtil.getSubType("text/plain "));
    }

    // ----------------------------------------------------------------------
    // Additional sanity checks using Hamcrest matchers
    // ----------------------------------------------------------------------
    @Test
    public void testIsTextual_HamcrestMatchers() {
        assertThat(ContentTypeUtil.isTextual("text/xml"), is(true));
        assertThat(ContentTypeUtil.isTextual("application/xml"), is(false));
    }

    @Test
    public void testGetSubType_HamcrestMatchers() {
        assertThat(ContentTypeUtil.getSubType("image/jpeg"), is("jpeg"));
        assertThat(ContentTypeUtil.getSubType("audio/"), nullValue());
    }
}
