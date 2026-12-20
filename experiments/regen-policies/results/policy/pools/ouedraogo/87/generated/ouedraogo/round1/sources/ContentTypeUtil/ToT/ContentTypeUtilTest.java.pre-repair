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
    public void isTextual_ShouldReturnFalse_WhenInputIsNull() {
        assertFalse(ContentTypeUtil.isTextual(null));
    }

    @Test
    public void isTextual_ShouldReturnFalse_WhenInputDoesNotStartWithText() {
        assertFalse(ContentTypeUtil.isTextual("application/json"));
        assertFalse(ContentTypeUtil.isTextual("image/png"));
    }

    @Test
    public void isTextual_ShouldReturnTrue_WhenInputStartsWithTextExactly() {
        assertTrue(ContentTypeUtil.isTextual("text"));
        assertTrue(ContentTypeUtil.isTextual("text/plain"));
        assertTrue(ContentTypeUtil.isTextual("text/html"));
    }

    @Test
    public void isTextual_ShouldReturnTrue_WhenInputStartsWithTextButHasAdditionalChars() {
        // "textual" still starts with "text"
        assertTrue(ContentTypeUtil.isTextual("textual"));
    }

    @Test
    public void isTextual_ShouldBeCaseSensitive() {
        // Upper‑case "Text" does NOT start with lower‑case "text"
        assertFalse(ContentTypeUtil.isTextual("Text/plain"));
    }

    /* -------------------------------------------------------
     * Tests for ContentTypeUtil.getSubType(String)
     * ------------------------------------------------------- */

    @Test
    public void getSubType_ShouldReturnNull_WhenInputIsNull() {
        assertNull(ContentTypeUtil.getSubType(null));
    }

    @Test
    public void getSubType_ShouldReturnNull_WhenNoSlashIsPresent() {
        assertNull(ContentTypeUtil.getSubType("textplain"));
        assertNull(ContentTypeUtil.getSubType("applicationjson"));
    }

    @Test
    public void getSubType_ShouldReturnNull_WhenSlashIsLastCharacter() {
        assertNull(ContentTypeUtil.getSubType("text/"));
        assertNull(ContentTypeUtil.getSubType("application/"));
    }

    @Test
    public void getSubType_ShouldReturnSubType_AfterFirstSlash() {
        assertEquals("plain", ContentTypeUtil.getSubType("text/plain"));
        assertEquals("html", ContentTypeUtil.getSubType("text/html"));
        assertEquals("json", ContentTypeUtil.getSubType("application/json"));
    }

    @Test
    public void getSubType_ShouldReturnEverythingAfterFirstSlash_EvenIfMultipleSlashesExist() {
        // Only the part after the first '/' is returned
        assertEquals("vnd.api+json", ContentTypeUtil.getSubType("application/vnd.api+json"));
        assertEquals("json", ContentTypeUtil.getSubType("multipart/mixed;boundary=json"));
    }

    @Test
    public void getSubType_ShouldHandleLeadingSlash() {
        // Index will be 0, sub‑type starts at 1
        assertEquals("json", ContentTypeUtil.getSubType("/json"));
    }

    @Test
    public void getSubType_ShouldPreserveCaseAndWhitespace() {
        assertEquals(" Plain ", ContentTypeUtil.getSubType("text/ Plain "));
        assertEquals("HTML", ContentTypeUtil.getSubType("text/HTML"));
    }

    @Test
    public void getSubType_ShouldWorkWithEmptyStringBeforeSlash() {
        // Empty primary type is allowed by the implementation
        assertEquals("json", ContentTypeUtil.getSubType("/json"));
    }

    @Test
    public void getSubType_ShouldReturnNull_ForStringEndingWithSlashAfterWhitespace() {
        assertNull(ContentTypeUtil.getSubType("text/   "));
    }

    @Test
    public void getSubType_ShouldReturnCorrectSubstring_ForComplexTypes() {
        // Complex MIME type with parameters
        assertEquals("mixed; boundary=abc", ContentTypeUtil.getSubType("multipart/mixed; boundary=abc"));
    }

    @Test
    public void getSubType_ShouldBeConsistent_WithHamcrestMatcher() {
        String result = ContentTypeUtil.getSubType("application/xml");
        assertThat(result, both(notNullValue()).and(equalTo("xml")));
    }
}
