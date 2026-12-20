package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OptionHelper_extractDefaultReplacement_Test {

    private static Stream<Arguments> provideExtractDefaultReplacementCases() {
        return Stream.of(// Null input – already covered by a dedicated test, but kept for completeness
        arguments(null, null, null), // Simple key without delimiter
        arguments("myKey", "myKey", null), // Single delimiter
        arguments("myKey:-defaultValue", "myKey", "defaultValue"), // Key ends with delimiter, no default value
        arguments("myKey:-", "myKey", ""), // Key starts with delimiter, empty key part
        arguments(":-defaultOnly", "", "defaultOnly"), // Multiple delimiters – only first is used
        arguments("a:-b:-c", "a", "b:-c"), // Key containing other delimiters (e.g., ${…})
        arguments("prefix${variable}:-fallback", "prefix${variable}", "fallback"));
    }

    private static Stream<Arguments> provideExtractDefaultReplacementAdditionalCases() {
        return Stream.of(// Empty string input
        arguments("", "", null), // String consisting only of the delimiter
        arguments(":-", "", ""), // Colon without hyphen – not a delimiter
        arguments("key:default", "key:default", null), // Default part itself starts with the delimiter sequence
        arguments("key:-:-def", "key", ":-def"), // Whitespace is preserved
        arguments("   key   :-   default   ", "   key   ", "   default   "), // Unicode characters
        arguments("unicodeΔ:-默认值", "unicodeΔ", "默认值"), // Hyphens inside the key are normal characters
        arguments("key-with-hyphen:-value", "key-with-hyphen", "value"));
    }

    @Test
    void whenKeyIsNull_returnsArrayWithBothElementsNull() {
        String[] result = OptionHelper.extractDefaultReplacement(null);
        assertNotNull(result, "Result array should never be null");
        assertEquals(2, result.length, "Result array must have length 2");
        assertNull(result[0], "First element should be null for null input");
        assertNull(result[1], "Second element should be null for null input");
    }

    @Test
    void whenKeyHasNoDefaultDelimiter_returnsKeyInFirstElementAndNullInSecond() {
        String key = "myKey";
        String[] result = OptionHelper.extractDefaultReplacement(key);
        assertArrayEquals(new String[] { key, null }, result);
    }

    @Test
    void whenKeyContainsDefaultDelimiter_splitsIntoKeyAndDefault() {
        String key = "myKey:-defaultValue";
        String[] result = OptionHelper.extractDefaultReplacement(key);
        assertArrayEquals(new String[] { "myKey", "defaultValue" }, result);
    }

    @Test
    void whenKeyStartsWithDelimiter_thenFirstElementIsEmptyString() {
        String key = ":-onlyDefault";
        String[] result = OptionHelper.extractDefaultReplacement(key);
        assertArrayEquals(new String[] { "", "onlyDefault" }, result);
    }

    @Test
    void whenKeyEndsWithDelimiter_thenSecondElementIsEmptyString() {
        String key = "keyOnly:-";
        String[] result = OptionHelper.extractDefaultReplacement(key);
        assertArrayEquals(new String[] { "keyOnly", "" }, result);
    }

    @Test
    void whenKeyContainsMultipleDelimiters_onlyFirstIsUsedForSplitting() {
        String key = "first:-second:-third";
        String[] result = OptionHelper.extractDefaultReplacement(key);
        // Expected: split at the first ":-"
        assertArrayEquals(new String[] { "first", "second:-third" }, result);
    }

    @Test
    void whenKeyContainsDelimiterButNoCharactersBefore_itReturnsEmptyFirstElement() {
        String key = ":-";
        String[] result = OptionHelper.extractDefaultReplacement(key);
        assertArrayEquals(new String[] { "", "" }, result);
    }

    /**
     * Parameterized test covering the main group "extractDefaultReplacement".
     */
    @ParameterizedTest(name = "[{index}] key=''{0}'' → [{1}, {2}]")
    @MethodSource("provideExtractDefaultReplacementCases")
    void extractDefaultReplacement_parameterized(String key, String expectedFirst, String expectedSecond) {
        String[] result = OptionHelper.extractDefaultReplacement(key);
        assertArrayEquals(new String[] { expectedFirst, expectedSecond }, result);
    }

    /**
     * Parameterized test covering the additional group "extractDefaultReplacement_additional".
     */
    @ParameterizedTest(name = "[{index}] key=''{0}'' → [{1}, {2}]")
    @MethodSource("provideExtractDefaultReplacementAdditionalCases")
    void extractDefaultReplacementAdditional_parameterized(String key, String expectedFirst, String expectedSecond) {
        String[] result = OptionHelper.extractDefaultReplacement(key);
        assertArrayEquals(new String[] { expectedFirst, expectedSecond }, result);
    }
}