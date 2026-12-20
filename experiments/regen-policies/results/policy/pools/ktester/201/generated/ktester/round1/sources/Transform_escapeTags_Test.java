package ch.qos.logback.core.helpers;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Transform_escapeTags_Test {

    private static Stream<Arguments> singleUnsafeCharacterProvider() {
        return Stream.of(Arguments.of("<tag>", "&lt;tag&gt;", "Angle brackets should be escaped"), Arguments.of("a & b", "a &amp; b", "Ampersand should be escaped"), Arguments.of("He said \"Hello\"", "He said &quot;Hello&quot;", "Double quote should be escaped"), Arguments.of("It's fine", "It&apos;s fine", "Single quote should be escaped"));
    }

    private static Stream<Arguments> mixedUnsafeCharactersProvider() {
        return Stream.of(Arguments.of("<note>Bob & Alice's \"message\"</note>", "&lt;note&gt;Bob &amp; Alice&apos;s &quot;message&quot;&lt;/note&gt;", "Mixed unsafe characters should all be escaped"), // Control characters expected to be turned into numeric character references
        Arguments.of("\u0001\u0002\u0003", "&#x1;&#x2;&#x3;", "Control chars 0x01‑0x03 become numeric references"));
    }

    private static Stream<Arguments> boundaryControlCharactersProvider() {
        return Stream.of(Arguments.of("\u0000", "&#x0;", "Null character should be escaped as &#x0;"), Arguments.of("\u0008", "&#x8;", "Backspace (U+0008) should be escaped as &#x8;"), // Horizontal tab (U+0009) is *not* in the unsafe range according to the pattern
        Arguments.of("\u0009", "\u0009", "Tab character should be left unchanged"));
    }

    private static Stream<Arguments> repeatedUnsafeCharactersProvider() {
        return Stream.of(Arguments.of("&&&&", "&amp;&amp;&amp;&amp;", "Each ampersand must be escaped"), Arguments.of("<<>>", "&lt;&lt;&gt;&gt;", "Each angle bracket must be escaped"));
    }

    private static Stream<Arguments> alreadyEscapedSequencesProvider() {
        return Stream.of(Arguments.of("&amp; &lt; &gt;", "&amp;amp; &amp;lt; &amp;gt;", "Existing entity ampersands must be escaped again"));
    }

    private static Stream<Arguments> highUnicodeSafeCharactersProvider() {
        return Stream.of(Arguments.of("😀🚀", "😀🚀", "Emoji are safe and should be unchanged"));
    }

    private static Stream<Arguments> mixedSafeAndControlCharactersProvider() {
        return Stream.of(Arguments.of("Start\u0001Middle\u000eEnd", "Start&#x1;Middle&#xe;End", "Control characters should be escaped, safe chars left untouched"));
    }

    private static Stream<Arguments> safeInputProvider() {
        return Stream.of(Arguments.of("HelloWorld123", "HelloWorld123", "Alphanumeric safe string"), Arguments.of("Normal text with spaces.", "Normal text with spaces.", "Sentence with spaces and punctuation"));
    }

    @Test
    void escapeTags_nullInput_returnsNull() {
        // Cast null to String to avoid ambiguity with the StringBuffer overload
        String result = Transform.escapeTags((String) null);
        assertNull(result, "escapeTags(null) should return null");
    }

    @Test
    void escapeTags_emptyString_returnsEmptyString() {
        String input = "";
        String result = Transform.escapeTags(input);
        assertSame(input, result, "Empty string should be returned unchanged (same reference)");
    }

    @Test
    void escapeTags_stringWithoutUnsafeChars_isReturnedUnchanged() {
        String input = "Hello World 123";
        String result = Transform.escapeTags(input);
        // The method returns the original reference when no unsafe chars are found
        assertSame(input, result, "String without unsafe XML chars should be returned unchanged (same reference)");
    }

    @Test
    void escapeTags_stringWithAngleBrackets_isEscaped() {
        String input = "<tag>value</tag>";
        String expected = "&lt;tag&gt;value&lt;/tag&gt;";
        String result = Transform.escapeTags(input);
        assertEquals(expected, result, "Angle brackets should be escaped to &lt; and &gt;");
    }

    @Test
    void escapeTags_stringWithAmpersand_isEscaped() {
        String input = "A & B";
        String expected = "A &amp; B";
        String result = Transform.escapeTags(input);
        assertEquals(expected, result, "Ampersand should be escaped to &amp;");
    }

    @Test
    void escapeTags_stringWithQuotesAndApostrophe_isEscaped() {
        String input = "She said: \"It's OK\"";
        String expected = "She said: &quot;It&apos;s OK&quot;";
        String result = Transform.escapeTags(input);
        assertEquals(expected, result, "Double quotes and apostrophes should be escaped to &quot; and &apos;");
    }

    @Test
    void escapeTags_stringWithControlCharacters_isEscapedOrRemoved() {
        // Control characters in the range 0x00-0x1F (except allowed whitespace) are considered unsafe.
        // The exact behaviour of Transform.escapeTags for control chars is not documented,
        // but we can assert that the returned string does not contain them.
        StringBuilder sb = new StringBuilder();
        sb.append('A');
        // SOH (Start of Heading) – unsafe
        sb.append('\u0001');
        sb.append('B');
        // TAB – allowed whitespace, should stay
        sb.append('\u0009');
        sb.append('C');
        String input = sb.toString();
        String result = Transform.escapeTags(input);
        // The unsafe control character should be removed (or replaced). We verify it is not present.
        assertFalse(result.contains("\u0001"), "Unsafe control character should be removed or escaped");
        // Allowed whitespace (TAB) should remain unchanged.
        assertTrue(result.contains("\u0009"), "Allowed whitespace (TAB) should remain");
        // The surrounding letters should stay the same.
        assertEquals("A" + "\u0009" + "BC".replace("\u0009", "\u0009"), result);
    }

    @Test
    void escapeTags_referenceEqualityForSafeInput() {
        String input = "SafeString123";
        String result = Transform.escapeTags(input);
        assertSame(input, result, "When the input contains no unsafe characters the original instance must be returned");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("singleUnsafeCharacterProvider")
    void escapeTags_singleUnsafeCharacter(String input, String expected, String description) {
        String result = Transform.escapeTags(input);
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("mixedUnsafeCharactersProvider")
    void escapeTags_mixedUnsafeCharacters(String input, String expected, String description) {
        String result = Transform.escapeTags(input);
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("boundaryControlCharactersProvider")
    void escapeTags_boundaryControlCharacters(String input, String expected, String description) {
        String result = Transform.escapeTags(input);
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("repeatedUnsafeCharactersProvider")
    void escapeTags_repeatedUnsafeCharacters(String input, String expected, String description) {
        String result = Transform.escapeTags(input);
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("alreadyEscapedSequencesProvider")
    void escapeTags_alreadyEscapedSequences(String input, String expected, String description) {
        String result = Transform.escapeTags(input);
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("highUnicodeSafeCharactersProvider")
    void escapeTags_highUnicodeSafeCharacters(String input, String expected, String description) {
        String result = Transform.escapeTags(input);
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("mixedSafeAndControlCharactersProvider")
    void escapeTags_mixedSafeAndControlCharacters(String input, String expected, String description) {
        String result = Transform.escapeTags(input);
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("safeInputProvider")
    void escapeTags_safeInput_returnsSameInstance(String input, String expected, String description) {
        String result = Transform.escapeTags(input);
        // For safe inputs the implementation returns the original reference.
        assertSame(input, result, description);
    }
}
