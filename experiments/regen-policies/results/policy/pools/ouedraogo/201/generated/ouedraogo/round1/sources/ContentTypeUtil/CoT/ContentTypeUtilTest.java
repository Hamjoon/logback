package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ContentTypeUtilTest {

    /*** 1. Public method signatures ***/
    // public static boolean isTextual(String contextType)
    // public static String getSubType(String contextType)

    /*** 2. Basic functionality tests ***/

    @Test
    public void testIsTextual_WithTypicalTextualContentType() {
        assertTrue("Content type starting with 'text' should be textual",
                ContentTypeUtil.isTextual("text/plain"));
    }

    @Test
    public void testIsTextual_WithNonTextualContentType() {
        assertFalse("Content type not starting with 'text' should not be textual",
                ContentTypeUtil.isTextual("application/json"));
    }

    @Test
    public void testGetSubType_WithTypicalContentType() {
        assertEquals("Subtype should be the part after '/'",
                "html", ContentTypeUtil.getSubType("text/html"));
    }

    @Test
    public void testGetSubType_WithAnotherTypicalContentType() {
        assertEquals("Subtype should be the part after '/'",
                "json", ContentTypeUtil.getSubType("application/json"));
    }

    /*** 3. Edge cases and exception‑handling scenarios ***/

    // isTextual edge cases
    @Test
    public void testIsTextual_NullInput() {
        assertFalse("null should be treated as non‑textual", ContentTypeUtil.isTextual(null));
    }

    @Test
    public void testIsTextual_EmptyString() {
        assertFalse("empty string should be non‑textual", ContentTypeUtil.isTextual(""));
    }

    @Test
    public void testIsTextual_ExactMatch() {
        assertTrue("'text' alone should be considered textual", ContentTypeUtil.isTextual("text"));
    }

    @Test
    public void testIsTextual_CaseSensitivity() {
        assertFalse("Method is case‑sensitive; 'Text/plain' should be false",
                ContentTypeUtil.isTextual("Text/plain"));
    }

    @Test
    public void testIsTextual_WithLeadingWhitespace() {
        assertFalse("Leading whitespace prevents startsWith('text')", 
                ContentTypeUtil.isTextual(" text/plain"));
    }

    @Test
    public void testIsTextual_TextPrefixButDifferentMediaType() {
        assertTrue("Any string starting with 'text' is considered textual", 
                ContentTypeUtil.isTextual("textual"));
    }

    // getSubType edge cases
    @Test
    public void testGetSubType_NullInput() {
        assertNull("null input should return null", ContentTypeUtil.getSubType(null));
    }

    @Test
    public void testGetSubType_NoSlash() {
        assertNull("String without '/' should return null", ContentTypeUtil.getSubType("text"));
    }

    @Test
    public void testGetSubType_SlashAtEnd() {
        assertNull("String ending with '/' should return null", ContentTypeUtil.getSubType("text/"));
    }

    @Test
    public void testGetSubType_SlashAtStart() {
        assertEquals("When '/' is the first character, subtype is the remainder",
                "plain", ContentTypeUtil.getSubType("/plain"));
    }

    @Test
    public void testGetSubType_EmptyString() {
        assertNull("Empty string has no '/', thus null", ContentTypeUtil.getSubType(""));
    }

    @Test
    public void testGetSubType_MultipleSlashes() {
        assertEquals("Method returns everything after the first '/'",
                "vnd.api+json", ContentTypeUtil.getSubType("application/vnd.api+json"));
    }

    @Test
    public void testGetSubType_SubtypeWithParameters() {
        assertEquals("Parameters after ';' are part of the returned subtype",
                "html; charset=utf-8", ContentTypeUtil.getSubType("text/html; charset=utf-8"));
    }

    /*** 4. Combined sanity checks using Hamcrest matchers ***/

    @Test
    public void testIsTextualAndGetSubType_CombinedScenarios() {
        String ct = "text/xml; version=1.0";
        assertThat("isTextual should be true for 'text/xml; version=1.0'",
                ContentTypeUtil.isTextual(ct), is(true));
        assertThat("getSubType should return 'xml; version=1.0'",
                ContentTypeUtil.getSubType(ct), equalTo("xml; version=1.0"));
    }

    @Test
    public void testNonTextualWithSlash() {
        String ct = "application/octet-stream";
        assertThat("isTextual should be false for non‑text types",
                ContentTypeUtil.isTextual(ct), is(false));
        assertThat("getSubType should correctly extract 'octet-stream'",
                ContentTypeUtil.getSubType(ct), equalTo("octet-stream"));
    }
}
