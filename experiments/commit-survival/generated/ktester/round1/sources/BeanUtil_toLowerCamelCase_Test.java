package ch.qos.logback.core.joran.util.beans;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class BeanUtil_toLowerCamelCase_Test {

    /**
     * Supplies the test data extracted from the JSON specification.
     */
    static Stream<Arguments> provideToLowerCamelCaseCases() {
        return Stream.of(// Null handling
        Arguments.of(null, null, "When the input is null the method should return null."), // Empty string
        Arguments.of("", "", "When the input is an empty string the method should return the same empty string."), // Two‑character upper‑case prefix – should stay unchanged
        Arguments.of("ABc", "ABc", "First two characters are uppercase and length > 1, so the original string must be returned unchanged."), Arguments.of("ABC", "ABC", "All characters are uppercase; the condition (first two chars uppercase) holds, so the method returns the original string."), // Normal conversion
        Arguments.of("Hello", "hello", "Standard case: first character uppercase, second character lower case; method should convert the first character to lower case."), // Single‑character cases
        Arguments.of("Z", "z", "Single‑character string that is uppercase; method should lower‑case that character."), Arguments.of("a", "a", "Single‑character string already lower case; method should leave it unchanged."), // Already lower camel case
        Arguments.of("hello", "hello", "String already in lower camel case (first character is lower case); method should return the original string unchanged."), // Two‑character mixed case
        Arguments.of("Ab", "ab", "Two‑character string where first character is upper case and second is lower case; method should lower‑case the first character."), Arguments.of("AB", "AB", "Two‑character string with both characters upper case; the special condition (first two characters uppercase) holds, so the original string is returned."), // Lower case first, upper case second – unchanged
        Arguments.of("aBcd", "aBcd", "First character already lower case while the second is upper case; method should leave the string unchanged."), // Non‑letter leading characters – unchanged
        Arguments.of("1Test", "1Test", "String starts with a digit; Character.toLowerCase on a non‑letter leaves it unchanged, so the method returns the original string."), Arguments.of("#Name", "#Name", "String starts with a non‑alphabetic symbol; the method should not modify the first character."), Arguments.of("_private", "_private", "String starts with an underscore; the method should return the string unchanged."), // Unicode upper‑case letter
        Arguments.of("Äbc", "äbc", "String starts with a Unicode uppercase letter (German A with umlaut); method should correctly lower‑case it."), // Emoji / surrogate pair – unchanged
        Arguments.of("😀Test", "😀Test", "String starts with an emoji (non‑letter code point); lower‑casing has no effect, so the original string is returned."), // Single non‑letter character
        Arguments.of("1", "1", "Single‑character string that is not a letter; method should return it unchanged."));
    }

    @Test
    @DisplayName("toLowerCamelCase returns null when input is null")
    void shouldReturnNullWhenInputIsNull() {
        assertNull(BeanUtil.toLowerCamelCase(null));
    }

    @Test
    @DisplayName("toLowerCamelCase returns empty string unchanged")
    void shouldReturnEmptyStringUnchanged() {
        assertEquals("", BeanUtil.toLowerCamelCase(""));
    }

    @Test
    @DisplayName("toLowerCamelCase leaves a single lower‑case character unchanged")
    void shouldLeaveSingleLowerCaseCharUnchanged() {
        assertEquals("a", BeanUtil.toLowerCamelCase("a"));
    }

    @Test
    @DisplayName("toLowerCamelCase converts a single upper‑case character to lower case")
    void shouldConvertSingleUpperCaseCharToLowerCase() {
        assertEquals("a", BeanUtil.toLowerCamelCase("A"));
    }

    @Test
    @DisplayName("toLowerCamelCase converts first character to lower case when second character is lower case")
    void shouldConvertFirstCharWhenSecondIsLowerCase() {
        assertEquals("myValue", BeanUtil.toLowerCamelCase("MyValue"));
        assertEquals("xYz", BeanUtil.toLowerCamelCase("XYz"));
    }

    @Test
    @DisplayName("toLowerCamelCase returns the original string when the first two characters are upper case")
    void shouldReturnOriginalWhenFirstTwoCharsAreUpperCase() {
        assertEquals("ABc", BeanUtil.toLowerCamelCase("ABc"));
        assertEquals("AB", BeanUtil.toLowerCamelCase("AB"));
        assertEquals("XMLParser", BeanUtil.toLowerCamelCase("XMLParser"));
    }

    @Test
    @DisplayName("toLowerCamelCase handles strings where only the first character is upper case and length is 1")
    void shouldHandleSingleUpperCaseChar() {
        assertEquals("a", BeanUtil.toLowerCamelCase("A"));
    }

    @Test
    @DisplayName("toLowerCamelCase does not modify a string that is already lower camel case")
    void shouldLeaveAlreadyLowerCamelCaseUnchanged() {
        assertEquals("alreadyLowerCamel", BeanUtil.toLowerCamelCase("alreadyLowerCamel"));
    }

    /**
     * Parameterised test that iterates over every case defined in the JSON
     * test‑case list. Each {@link Arguments} instance contains:
     * <ul>
     *   <li>the input string (may be {@code null})</li>
     *   <li>the expected output string (may be {@code null})</li>
     *   <li>a description (used only for readability in the source code)</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: toLowerCamelCase({0}) → {1}")
    @MethodSource("provideToLowerCamelCaseCases")
    void shouldConvertToLowerCamelCaseAccordingToSpecification(String input, String expected, String description) {
        // The description is not used in assertions; it documents the intent of the case.
        assertEquals(expected, BeanUtil.toLowerCamelCase(input), description);
    }
}