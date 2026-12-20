package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class ContentTypeUtilTest {

    /* -------------------------------------------------
     * Tests for ContentTypeUtil.isTextual(String)
     * ------------------------------------------------- */

    @Test
    public void isTextual_WithTextPrefix_ShouldReturnTrue() {
        assertTrue(ContentTypeUtil.isTextual("text/plain"));
        assertTrue(ContentTypeUtil.isTextual("text/html"));
        assertTrue(ContentTypeUtil.isTextual("text"));               // exact match
    }

    @Test
    public void isTextual_WithNonTextPrefix_ShouldReturnFalse() {
        assertFalse(ContentTypeUtil.isTextual("application/json"));
        assertFalse(ContentTypeUtil.isTextual("image/png"));
        assertFalse(ContentTypeUtil.isTextual(""));                  // empty string
    }

    @Test
    public void isTextual_NullInput_ShouldReturnFalse() {
        assertFalse(ContentTypeUtil.isTextual(null));
    }

    /* -------------------------------------------------
     * Tests for ContentTypeUtil.getSubType(String)
     * ------------------------------------------------- */

    @Test
    public void getSubType_ValidContentType_ShouldReturnSubType() {
        assertEquals("plain", ContentTypeUtil.getSubType("text/plain"));
        assertEquals("json", ContentTypeUtil.getSubType("application/json"));
        assertEquals("jpeg", ContentTypeUtil.getSubType("image/jpeg"));
    }

    @Test
    public void getSubType_NoSlash_ShouldReturnNull() {
        assertNull(ContentTypeUtil.getSubType("textplain"));
        assertNull(ContentTypeUtil.getSubType("applicationjson"));
    }

    @Test
    public void getSubType_SlashAtEnd_ShouldReturnNull() {
        assertNull(ContentTypeUtil.getSubType("text/"));
        assertNull(ContentTypeUtil.getSubType("application/"));
    }

    @Test
    public void getSubType_NullInput_ShouldReturnNull() {
        assertNull(ContentTypeUtil.getSubType(null));
    }

    @Test
    public void getSubType_EmptyString_ShouldReturnNull() {
        assertNull(ContentTypeUtil.getSubType(""));
    }

    @Test
    public void getSubType_MultipleSlashes_ShouldReturnEverythingAfterFirstSlash() {
        // The method only looks for the first '/' character.
        assertEquals("plain; charset=UTF-8",
                ContentTypeUtil.getSubType("text/plain; charset=UTF-8"));
        assertEquals("json; version=2",
                ContentTypeUtil.getSubType("application/json; version=2"));
    }

    @Test
    public void getSubType_WhitespaceIsPreserved() {
        // Whitespace is part of the returned substring; the method does not trim.
        assertEquals(" plain", ContentTypeUtil.getSubType("text/ plain"));
        assertEquals("plain ", ContentTypeUtil.getSubType("text/plain "));
    }
}
