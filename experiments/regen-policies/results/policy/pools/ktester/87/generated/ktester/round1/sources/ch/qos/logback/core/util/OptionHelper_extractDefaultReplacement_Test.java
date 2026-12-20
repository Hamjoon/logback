package ch.qos.logback.core.util;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class OptionHelper_extractDefaultReplacement_Test {

    static Stream<Arguments> nullInputProvider() {
        return Stream.of(// From JSON: Null input
        Arguments.of(null, null, null));
    }

    static Stream<Arguments> noDelimiterProvider() {
        return Stream.of(// simple key without delimiter
        Arguments.of("simpleKey", "simpleKey", null), // empty string – no delimiter
        Arguments.of("", "", null));
    }

    static Stream<Arguments> keyContainsDelimiterProvider() {
        return Stream.of(// basic split
        Arguments.of("host:-localhost", "host", "localhost"), // another typical case
        Arguments.of("path:-/usr/local/bin", "path", "/usr/local/bin"), // delimiter at end → empty second element
        Arguments.of("prefix:-", "prefix", ""), // delimiter at start → empty first element
        Arguments.of(":-defaultOnly", "", "defaultOnly"));
    }

    static Stream<Arguments> multipleDelimitersProvider() {
        return Stream.of(// only first occurrence matters
        Arguments.of("a:-b:-c", "a", "b:-c"), // another example with spaces after second delimiter
        Arguments.of("x:-y:- z", "x", "y:- z"));
    }

    static Stream<Arguments> delimiterOnlyProvider() {
        return Stream.of(// the string consists solely of the delimiter
        Arguments.of(":-", "", ""));
    }

    static Stream<Arguments> spacesAroundDelimiterProvider() {
        return Stream.of(// whitespace is not trimmed by the method
        Arguments.of("  foo  :-  bar  ", "  foo  ", "  bar  "), // delimiter at end with trailing spaces
        Arguments.of("name:-   ", "name", "   "), // delimiter at start with leading spaces
        Arguments.of("   :-value", "   ", "value"));
    }

    static Stream<Arguments> unicodeProvider() {
        return Stream.of(Arguments.of("ключ:-значение", "ключ", "значение"));
    }

    static Stream<Arguments> similarButNotDelimiterProvider() {
        return Stream.of(// contains ':' and '-' separately but not the exact ":-"
        Arguments.of("a:b-c", "a:b-c", null));
    }

    /* --------------------------------------------------------------------- *
     *  Helper assertion method – centralises array length & null handling.
     * --------------------------------------------------------------------- */
    private static void assertResult(String[] actual, String expectedFirst, String expectedSecond) {
        assertNotNull(actual, "Result array must never be null");
        assertEquals(2, actual.length, "Result array must contain exactly two elements");
        if (expectedFirst == null) {
            assertNull(actual[0], "First element should be null");
        } else {
            assertEquals(expectedFirst, actual[0], "First element mismatch");
        }
        if (expectedSecond == null) {
            assertNull(actual[1], "Second element should be null");
        } else {
            assertEquals(expectedSecond, actual[1], "Second element mismatch");
        }
    }

    @Test
    void whenKeyIsNull_returnsArrayWithBothElementsNull() {
        String[] result = OptionHelper.extractDefaultReplacement(null);
        assertNotNull(result, "Result array must never be null");
        assertEquals(2, result.length, "Result array must have exactly two elements");
        assertNull(result[0], "First element should be null for null input");
        assertNull(result[1], "Second element should be null for null input");
    }

    @Test
    void whenKeyHasNoDefaultDelimiter_returnsKeyInFirstElementAndNullInSecond() {
        String key = "simpleKey";
        String[] result = OptionHelper.extractDefaultReplacement(key);
        assertEquals(key, result[0], "First element must contain the original key");
        assertNull(result[1], "Second element must be null when no default delimiter is present");
    }

    @Test
    void whenKeyContainsDefaultDelimiter_splitsIntoKeyAndDefault() {
        String key = "myKey:-myDefaultValue";
        String[] result = OptionHelper.extractDefaultReplacement(key);
        assertEquals("myKey", result[0], "First element should be the part before the delimiter");
        assertEquals("myDefaultValue", result[1], "Second element should be the part after the delimiter");
    }

    @Test
    void whenKeyContainsMultipleDelimiters_splitsAtFirstOccurrenceOnly() {
        String key = "firstKey:-default1:-default2";
        String[] result = OptionHelper.extractDefaultReplacement(key);
        assertEquals("firstKey", result[0], "Split must occur at the first delimiter");
        assertEquals("default1:-default2", result[1], "Everything after the first delimiter belongs to the default part");
    }

    @Test
    void whenKeyStartsWithDelimiter_thenFirstElementIsEmptyString() {
        String key = ":-onlyDefault";
        String[] result = OptionHelper.extractDefaultReplacement(key);
        assertEquals("", result[0], "Key before delimiter is empty string");
        assertEquals("onlyDefault", result[1], "Default part should be captured correctly");
    }

    @Test
    void whenKeyEndsWithDelimiter_thenSecondElementIsEmptyString() {
        String key = "keyOnly:-";
        String[] result = OptionHelper.extractDefaultReplacement(key);
        assertEquals("keyOnly", result[0], "Key part should be captured correctly");
        assertEquals("", result[1], "Default part after the delimiter is an empty string");
    }

    @Test
    void whenKeyIsEmptyString_returnsArrayWithEmptyFirstElementAndNullSecond() {
        String key = "";
        String[] result = OptionHelper.extractDefaultReplacement(key);
        assertEquals("", result[0], "First element must be the empty string");
        assertNull(result[1], "Second element must be null when delimiter is absent");
    }

    @Test
    void whenKeyContainsDelimiterButNoCharactersAfterDelimiter_returnsEmptySecondElement() {
        String key = "someKey:-";
        String[] result = OptionHelper.extractDefaultReplacement(key);
        assertEquals("someKey", result[0], "Key part should be unchanged");
        assertEquals("", result[1], "Default part should be empty string when nothing follows the delimiter");
    }

    @Test
    void whenKeyContainsDelimiterButNoCharactersBeforeDelimiter_returnsEmptyFirstElement() {
        String key = ":-defaultOnly";
        String[] result = OptionHelper.extractDefaultReplacement(key);
        assertEquals("", result[0], "Key part should be empty string when nothing precedes the delimiter");
        assertEquals("defaultOnly", result[1], "Default part should be captured correctly");
    }

    @ParameterizedTest(name = "[{index}] key=\"{0}\" → [{1}, {2}]")
    @MethodSource("multipleDelimitersProvider")
    void whenMultipleDelimitersOnlyFirstIsUsed(String key, String expectedFirst, String expectedSecond) {
        String[] result = OptionHelper.extractDefaultReplacement(key);
        assertResult(result, expectedFirst, expectedSecond);
    }

    @ParameterizedTest(name = "[{index}] key=\"{0}\" → [{1}, {2}]")
    @MethodSource("delimiterOnlyProvider")
    void whenKeyIsJustDelimiter_thenBothPartsAreEmptyStrings(String key, String expectedFirst, String expectedSecond) {
        String[] result = OptionHelper.extractDefaultReplacement(key);
        assertResult(result, expectedFirst, expectedSecond);
    }

    @ParameterizedTest(name = "[{index}] key=\"{0}\" → [{1}, {2}]")
    @MethodSource("spacesAroundDelimiterProvider")
    void whenKeyHasSpacesAroundDelimiter_spacesArePreserved(String key, String expectedFirst, String expectedSecond) {
        String[] result = OptionHelper.extractDefaultReplacement(key);
        assertResult(result, expectedFirst, expectedSecond);
    }

    @ParameterizedTest(name = "[{index}] key=\"{0}\" → [{1}, {2}]")
    @MethodSource("unicodeProvider")
    void whenKeyContainsUnicodeCharacters_theyAreHandledCorrectly(String key, String expectedFirst, String expectedSecond) {
        String[] result = OptionHelper.extractDefaultReplacement(key);
        assertResult(result, expectedFirst, expectedSecond);
    }

    @ParameterizedTest(name = "[{index}] key=\"{0}\" → [{1}, {2}]")
    @MethodSource("similarButNotDelimiterProvider")
    void whenStringContainsSimilarCharactersButNoExactDelimiter_thenNoSplit(String key, String expectedFirst, String expectedSecond) {
        String[] result = OptionHelper.extractDefaultReplacement(key);
        assertResult(result, expectedFirst, expectedSecond);
    }
}
