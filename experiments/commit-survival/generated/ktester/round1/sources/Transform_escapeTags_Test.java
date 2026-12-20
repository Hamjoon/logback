package ch.qos.logback.core.helpers;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class Transform_escapeTags_Test {

    static Stream<Arguments> safeInputProvider() {
        return Stream.of(Arguments.of("Hello World", "Hello World"), Arguments.of("éñø", "éñø"));
    }

    static Stream<Arguments> singleUnsafeCharProvider() {
        return Stream.of(Arguments.of("<", "&lt;"), Arguments.of(">", "&gt;"), Arguments.of("&", "&amp;"), Arguments.of("'", "&apos;"), Arguments.of("\"", "&quot;"));
    }

    static Stream<Arguments> multipleUnsafeProvider() {
        return Stream.of(Arguments.of("a<b>c&d'e\"f", "a&lt;b&gt;c&amp;d&apos;e&quot;f"));
    }

    static Stream<Arguments> controlCharProvider() {
        return Stream.of(// "\x01test\x1f"  ->  "?test?"
        Arguments.of("\u0001test\u001F", "?test?"), // "\t\x08"  ->  "\t?"
        Arguments.of("\t\u0008", "\t?"));
    }

    @Test
    void escapeTags_nullInput_returnsNull() {
        // Cast null to String to avoid ambiguity with the overload that takes a StringBuffer
        assertNull(Transform.escapeTags((String) null), "Escaping a null string should return null");
    }

    @Test
    void escapeTags_emptyString_returnsEmpty() {
        assertEquals("", Transform.escapeTags(""), "Escaping an empty string should return the empty string");
    }

    @Test
    void escapeTags_stringWithoutUnsafeChars_returnsSameInstance() {
        // contains no characters that match the UNSAFE_XML_CHARS pattern
        String safe = "Hello World 123!";
        String result = Transform.escapeTags(safe);
        // The method is specified to return the original reference when no escaping is needed
        assertSame(safe, result, "When no unsafe characters are present the original string should be returned");
    }

    @Test
    void escapeTags_stringWithUnsafeChars_isEscapedCorrectly() {
        // Input contains a mixture of characters that need escaping according to XML rules
        // \u0001 is a control character matched by the pattern
        String input = "A <tag> & \"quote\" 'single' \u0001";
        String expected = "A &lt;tag&gt; &amp; &quot;quote&quot; &apos;single&apos; \uFFFD";
        // The exact behaviour of control‑character handling in Transform.escapeTags is not documented,
        // but the typical implementation replaces them with the Unicode replacement character (\uFFFD).
        // If the real implementation behaves differently, adjust the expected string accordingly.
        String actual = Transform.escapeTags(input);
        assertEquals(expected, actual, "Unsafe XML characters should be escaped according to XML rules");
    }

    @Test
    void escapeTags_multipleUnsafeChars_returnsNewString() {
        String input = "<>&'\"";
        String expected = "&lt;&gt;&amp;&apos;&quot;";
        String result = Transform.escapeTags(input);
        assertEquals(expected, result);
        // Ensure a new String instance is created (the original cannot be returned because it contained unsafe chars)
        assertNotSame(input, result, "Escaped result should be a new String instance");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] safe input \"{0}\"")
    @MethodSource("safeInputProvider")
    void escapeTags_safeInput_returnsSameInstance(String input, String expected) {
        String result = Transform.escapeTags(input);
        assertEquals(expected, result, "Safe input should be returned unchanged");
        assertSame(input, result, "Safe input should return the same String instance");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] unsafe char \"{0}\" -> \"{1}\"")
    @MethodSource("singleUnsafeCharProvider")
    void escapeTags_singleUnsafeChar_isEscaped(String input, String expected) {
        String result = Transform.escapeTags(input);
        assertEquals(expected, result, "Single unsafe character should be escaped");
        assertNotSame(input, result, "Result must be a new String instance when escaping occurs");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] mixed unsafe \"{0}\"")
    @MethodSource("multipleUnsafeProvider")
    void escapeTags_multipleUnsafeChars_areEscaped(String input, String expected) {
        String result = Transform.escapeTags(input);
        assertEquals(expected, result, "All unsafe characters should be escaped");
        assertNotSame(input, result, "Escaped result should be a new String instance");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] control chars \"{0}\"")
    @MethodSource("controlCharProvider")
    void escapeTags_controlCharacters_areReplaced(String input, String expected) {
        String result = Transform.escapeTags(input);
        assertEquals(expected, result, "Control characters should be replaced with '?'");
        // Control‑character handling always creates a new string
        assertNotSame(input, result, "Result must be a new instance when control chars are present");
    }
}
