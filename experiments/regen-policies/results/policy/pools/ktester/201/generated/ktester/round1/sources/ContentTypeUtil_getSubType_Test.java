package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ContentTypeUtil_getSubType_Test {

    /**
     * Provides test arguments derived from the JSON test matrix.
     *
     * @return a stream of {@link Arguments} where each argument contains:
     *         <ul>
     *           <li>the input {@code contextType}</li>
     *           <li>the expected result (may be {@code null})</li>
     *           <li>a short description for the {@code @DisplayName}</li>
     *         </ul>
     */
    private static Stream<Arguments> subTypeProvider() {
        return Stream.of(// Null input – should return null
        Arguments.of(null, null, "When the input is null the method should immediately return null."), // Empty string – no '/' character
        Arguments.of("", null, "Empty string contains no '/' character, so the method should return null."), // No slash at all
        Arguments.of("textplain", null, "String without a '/' character should cause the method to return null."), // Leading slash
        Arguments.of("/json", "json", "Slash at the beginning; sub‑type starts at index 1 and should be returned."), // Trailing slash – empty subtype
        Arguments.of("text/", null, "Slash is the last character; there is no sub‑type, so the method returns null."), // Typical MIME type
        Arguments.of("application/json", "json", "Typical MIME type with a sub‑type; method should return the part after the slash."), // MIME type with parameters
        Arguments.of("application/json; charset=utf-8", "json; charset=utf-8", "String contains additional parameters after the sub‑type; method should return everything after the first slash."), // Multiple slashes – only the first one counts
        Arguments.of("a/b/c", "b/c", "Multiple slashes – only the first slash is considered; the method returns the substring after the first slash."));
    }

    @Test
    @DisplayName("Typical content type – returns the part after '/'")
    void typicalSubtype() {
        // given
        String contentType = "text/html";
        // when
        String subType = ContentTypeUtil.getSubType(contentType);
        // then
        assertEquals("html", subType);
    }

    @Test
    @DisplayName("Null argument – returns null")
    void nullArgument() {
        // given
        String contentType = null;
        // when
        String subType = ContentTypeUtil.getSubType(contentType);
        // then
        assertNull(subType);
    }

    @Test
    @DisplayName("No '/' present – returns null")
    void noSlash() {
        // given
        String contentType = "textplain";
        // when
        String subType = ContentTypeUtil.getSubType(contentType);
        // then
        assertNull(subType);
    }

    @Test
    @DisplayName("Slash at the end – empty subtype → null")
    void emptySubtype() {
        // given
        String contentType = "text/";
        // when
        String subType = ContentTypeUtil.getSubType(contentType);
        // then
        assertNull(subType);
    }

    @Test
    @DisplayName("Slash at the beginning – returns everything after the first character")
    void leadingSlash() {
        // given
        String contentType = "/html";
        // when
        String subType = ContentTypeUtil.getSubType(contentType);
        // then
        assertEquals("html", subType);
    }

    @Test
    @DisplayName("Subtype contains additional parameters – returns whole trailing part")
    void subtypeWithParameters() {
        // given
        String contentType = "text/html; charset=UTF-8";
        // when
        String subType = ContentTypeUtil.getSubType(contentType);
        // then
        assertEquals("html; charset=UTF-8", subType);
    }

    @Test
    @DisplayName("Multiple '/' characters – returns part after first '/'")
    void multipleSlashes() {
        // given
        String contentType = "application/vnd.api+json";
        // when
        String subType = ContentTypeUtil.getSubType(contentType);
        // then
        assertEquals("vnd.api+json", subType);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("subTypeProvider")
    @DisplayName("ContentTypeUtil.getSubType – parameterised test covering JSON matrix")
    void getSubType_parameterised(String contextType, String expected, String description) {
        // when
        String actual = ContentTypeUtil.getSubType(contextType);
        // then
        if (expected == null) {
            assertNull(actual, description);
        } else {
            assertEquals(expected, actual, description);
        }
    }
}