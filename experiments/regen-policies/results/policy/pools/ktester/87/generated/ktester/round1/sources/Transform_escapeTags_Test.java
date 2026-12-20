package ch.qos.logback.core.helpers;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Transform_escapeTags_Test {

    static Stream<Arguments> nullInputProvider() {
        return Stream.of(Arguments.of(null, null));
    }

    static Stream<Arguments> emptyStringProvider() {
        return Stream.of(Arguments.of("", ""));
    }

    static Stream<Arguments> noUnsafeCharactersProvider() {
        return Stream.of(Arguments.of("HelloWorld123", "HelloWorld123"));
    }

    static Stream<Arguments> singleUnsafeCharacterProvider() {
        return Stream.of(Arguments.of("<", "&lt;"), Arguments.of(">", "&gt;"), Arguments.of("&", "&amp;"), Arguments.of("'", "&apos;"), Arguments.of("\"", "&quot;"));
    }

    static Stream<Arguments> controlCharactersBoundaryProvider() {
        return Stream.of(Arguments.of("\u0000", "?"), Arguments.of("\u0008", "?"), Arguments.of("\u000B", "?"), Arguments.of("\u000C", "?"), Arguments.of("\u000E", "?"), Arguments.of("\u001F", "?"));
    }

    static Stream<Arguments> mixedSafeAndUnsafeProvider() {
        return Stream.of(// a<b&c>'d"
        Arguments.of("a<b&c>'d\"", "a&lt;b&amp;c&gt;&apos;d&quot;"), // control chars interleaved with letters
        Arguments.of("\u0000a\u0001b", "?a?b"));
    }

    @Test
    void escapeTags_nullInput_returnsNull() {
        // Cast null to String to disambiguate the overloaded methods
        assertNull(Transform.escapeTags((String) null), "Escaping a null input should return null");
    }

    @Test
    void escapeTags_emptyString_returnsEmpty() {
        String input = "";
        String result = Transform.escapeTags(input);
        assertSame(input, result, "Escaping an empty string should return the same instance");
    }

    @Test
    void escapeTags_stringWithoutUnsafeChars_returnsSameInstance() {
        String input = "Hello World 123 - no xml chars!";
        String result = Transform.escapeTags(input);
        // The method returns the original reference when no unsafe characters are found
        assertSame(input, result, "When no unsafe XML characters are present the original string should be returned");
    }

    @Test
    void escapeTags_stringWithUnsafeChars_isEscapedCorrectly() {
        // Input containing characters that must be escaped according to XML rules
        String input = "<tag> & \"quote\" 'single'";
        // Expected XML‑escaped output
        String expected = "&lt;tag&gt; &amp; &quot;quote&quot; &apos;single&apos;";
        String result = Transform.escapeTags(input);
        assertNotSame(input, result, "Escaped result should be a new String instance");
        assertEquals(expected, result, "The XML unsafe characters should be correctly escaped");
    }

    @Test
    void escapeTags_stringWithControlCharacters_isEscapedOrRemoved() {
        // Control characters in the range \u0000‑\u001F (except allowed whitespace) are considered unsafe.
        // The exact behaviour of Transform.escapeTags for control characters is not documented,
        // but we can at least verify that the method does not return the original string unchanged.
        String input = "Start\u0001Middle\u0002End";
        String result = Transform.escapeTags(input);
        // The result must be different because the pattern will match the control chars.
        assertNotSame(input, result, "String containing control characters should be transformed");
        // Ensure that the result no longer contains the original control characters.
        assertFalse(result.contains("\u0001") || result.contains("\u0002"), "Control characters should be removed or escaped");
    }

    /**
     * 1. Null input – already covered above, but kept here for completeness **
     */
    @ParameterizedTest(name = "[{index}] nullInput")
    @MethodSource("nullInputProvider")
    void escapeTags_nullInput_parameterised(String input, String expected) {
        // Cast to String to avoid ambiguity with the StringBuffer overload
        assertNull(Transform.escapeTags((String) input));
    }

    /**
     * 2. Empty string – also covered above **
     */
    @ParameterizedTest(name = "[{index}] emptyString")
    @MethodSource("emptyStringProvider")
    void escapeTags_emptyString_parameterised(String input, String expected) {
        String result = Transform.escapeTags(input);
        assertSame(input, result);
    }

    /**
     * 3. No unsafe characters – should return the same instance **
     */
    @ParameterizedTest(name = "[{index}] noUnsafeCharacters")
    @MethodSource("noUnsafeCharactersProvider")
    void escapeTags_noUnsafeCharacters(String input, String expected) {
        String result = Transform.escapeTags(input);
        assertSame(input, result, "When no unsafe characters are present the original instance must be returned");
        assertEquals(expected, result);
    }

    /**
     * 4. Single unsafe characters – each must be replaced by its XML entity **
     */
    @ParameterizedTest(name = "[{index}] singleUnsafeCharacter: ''{0}'' → ''{1}''")
    @MethodSource("singleUnsafeCharacterProvider")
    void escapeTags_singleUnsafeCharacter(String input, String expected) {
        String result = Transform.escapeTags(input);
        // The result must be a *different* instance because an escape is performed
        assertNotSame(input, result);
        assertEquals(expected, result);
    }

    /**
     * 5. Control‑character boundary handling – expected placeholder is '?' **
     */
    @ParameterizedTest(name = "[{index}] controlCharacter ''{0}'' → ''{1}''")
    @MethodSource("controlCharactersBoundaryProvider")
    void escapeTags_controlCharactersBoundary(String input, String expected) {
        String result = Transform.escapeTags(input);
        assertEquals(expected, result);
    }

    /**
     * 6. Mixed safe and unsafe characters **
     */
    @ParameterizedTest(name = "[{index}] mixedSafeAndUnsafe")
    @MethodSource("mixedSafeAndUnsafeProvider")
    void escapeTags_mixedSafeAndUnsafe(String input, String expected) {
        String result = Transform.escapeTags(input);
        assertEquals(expected, result);
    }

    /**
     * 7. All unsafe characters together **
     */
    @Test
    void escapeTags_allUnsafeCharactersTogether() {
        // Input contains every XML‑unsafe symbol plus two control characters (U+0000 and U+0001)
        String input = "<>&'\"\u0000\u0001";
        // Expected: each symbol replaced by its entity, each control char by '?'
        String expected = "&lt;&gt;&amp;&apos;&quot;??";
        String result = Transform.escapeTags(input);
        assertEquals(expected, result);
    }
}
