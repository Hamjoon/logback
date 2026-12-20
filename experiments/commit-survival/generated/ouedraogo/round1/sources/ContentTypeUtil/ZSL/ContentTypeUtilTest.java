package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ContentTypeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link ContentTypeUtil}.
 *
 * <p>The tests cover all logical branches of {@code isTextual} and {@code getSubType}
 * methods, including null handling, edge cases with empty strings, and various
 * placements of the '/' character.</p>
 */
public class ContentTypeUtilTest {

    // -------------------------------------------------------------------------
    // Tests for isTextual(String)
    // -------------------------------------------------------------------------

    @Test
    public void isTextual_shouldReturnFalseWhenArgumentIsNull() {
        assertFalse("null input should be considered non‑textual", ContentTypeUtil.isTextual(null));
    }

    @Test
    public void isTextual_shouldReturnTrueWhenStringStartsWithText() {
        assertTrue("\"text/plain\" should be textual", ContentTypeUtil.isTextual("text/plain"));
        assertTrue("\"text\" (exact) should be textual", ContentTypeUtil.isTextual("text"));
        assertTrue("\"text/html; charset=UTF-8\" should be textual", ContentTypeUtil.isTextual("text/html; charset=UTF-8"));
    }

    @Test
    public void isTextual_shouldBeCaseSensitive() {
        assertFalse("\"Text/plain\" should not be recognised as textual (case‑sensitive)",
                ContentTypeUtil.isTextual("Text/plain"));
    }

    @Test
    public void isTextual_shouldReturnFalseWhenStringDoesNotStartWithText() {
        assertFalse("\"application/json\" is not textual", ContentTypeUtil.isTextual("application/json"));
        assertFalse("\"image/png\" is not textual", ContentTypeUtil.isTextual("image/png"));
        assertFalse("\"\" (empty string) is not textual", ContentTypeUtil.isTextual(""));
    }

    // -------------------------------------------------------------------------
    // Tests for getSubType(String)
    // -------------------------------------------------------------------------

    @Test
    public void getSubType_shouldReturnNullWhenArgumentIsNull() {
        assertNull("null input must yield null", ContentTypeUtil.getSubType(null));
    }

    @Test
    public void getSubType_shouldReturnNullWhenNoSlashPresent() {
        assertNull("\"applicationjson\" has no '/' and should return null", ContentTypeUtil.getSubType("applicationjson"));
        assertNull("\"plain\" has no '/' and should return null", ContentTypeUtil.getSubType("plain"));
    }

    @Test
    public void getSubType_shouldReturnNullWhenSlashIsLastCharacter() {
        assertNull("\"application/\" ends with '/' and should return null", ContentTypeUtil.getSubType("application/"));
        assertNull("\"/\" only slash should return null", ContentTypeUtil.getSubType("/"));
    }

    @Test
    public void getSubType_shouldReturnSubTypeAfterFirstSlash() {
        assertEquals("json", ContentTypeUtil.getSubType("application/json"));
        assertEquals("xml", ContentTypeUtil.getSubType("text/xml"));
        assertEquals("vnd.api+json", ContentTypeUtil.getSubType("application/vnd.api+json"));
    }

    @Test
    public void getSubType_shouldHandleLeadingSlashCorrectly() {
        assertEquals("json", ContentTypeUtil.getSubType("/json"));
        assertEquals("plain", ContentTypeUtil.getSubType("/plain"));
    }

    @Test
    public void getSubType_shouldReturnEmptyStringWhenSlashIsFirstAndSecondIsEnd() {
        // According to the implementation, a slash at position 0 followed by nothing
        // returns null, not an empty string. This test confirms that behaviour.
        assertNull("String \"/\" should yield null, not empty string", ContentTypeUtil.getSubType("/"));
    }

    @Test
    public void getSubType_shouldReturnNullForEmptyString() {
        assertNull("Empty string should return null", ContentTypeUtil.getSubType(""));
    }

    @Test
    public void getSubType_shouldWorkWithMultipleSlashes() {
        // The method returns everything after the first slash.
        assertEquals("sub/part", ContentTypeUtil.getSubType("type/sub/part"));
    }

    @Test
    public void getSubType_shouldTrimNothingAndPreserveCase() {
        assertEquals("JSON", ContentTypeUtil.getSubType("APPLICATION/JSON"));
        assertEquals("UpperCase/Sub", ContentTypeUtil.getSubType("X/UpperCase/Sub"));
    }

    // -------------------------------------------------------------------------
    // Combined scenario tests (optional but useful for coverage)
    // -------------------------------------------------------------------------

    @Test
    public void combined_isTextualAndGetSubType_behaviour() {
        String ct = "text/markdown";
        assertTrue("Content type should be textual", ContentTypeUtil.isTextual(ct));
        assertEquals("markdown", ContentTypeUtil.getSubType(ct));
    }

    @Test
    public void combined_nonTextualAndGetSubType_behaviour() {
        String ct = "application/octet-stream";
        assertFalse("Content type should not be textual", ContentTypeUtil.isTextual(ct));
        assertEquals("octet-stream", ContentTypeUtil.getSubType(ct));
    }

    @Test
    public void combined_nullInputs() {
        assertFalse(ContentTypeUtil.isTextual(null));
        assertNull(ContentTypeUtil.getSubType(null));
    }
}
