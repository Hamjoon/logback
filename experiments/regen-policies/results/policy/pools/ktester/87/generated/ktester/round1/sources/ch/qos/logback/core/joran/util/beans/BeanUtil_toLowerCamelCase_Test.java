package ch.qos.logback.core.joran.util.beans;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class BeanUtil_toLowerCamelCase_Test {

    static Stream<Arguments> nullAndEmptyProvider() {
        return Stream.of(arguments(null, null, "When the input is null the method should return null (first branch)."), arguments("", "", "When the input is an empty string the method should return the same empty string (second branch)."));
    }

    static Stream<Arguments> singleCharacterProvider() {
        return Stream.of(arguments("A", "a", "Single uppercase character should be converted to lowercase."), arguments("b", "b", "Single lowercase character should remain unchanged."));
    }

    static Stream<Arguments> twoCharPrefixProvider() {
        return Stream.of(arguments("AB", "AB", "Both characters uppercase – method returns the original string (preserves acronym)."), arguments("Ab", "ab", "First uppercase, second lowercase – only the first character is lower‑cased."));
    }

    static Stream<Arguments> threeOrMoreUppercasePrefixProvider() {
        return Stream.of(arguments("ABC", "ABC", "First two characters uppercase – original string is returned, regardless of following characters."), arguments("ABc", "ABc", "First two characters uppercase, third lowercase – still returns original string."));
    }

    static Stream<Arguments> standardMixedCaseProvider() {
        return Stream.of(arguments("HelloWorld", "helloWorld", "Typical camel‑case string – only the first character is lower‑cased."), arguments("helloWorld", "helloWorld", "String already starting with a lowercase letter – unchanged."));
    }

    static Stream<Arguments> nonLetterFirstCharProvider() {
        return Stream.of(arguments("1Test", "1Test", "First character is a digit – `toLowerCase` leaves it unchanged, whole string is returned as‑is."), arguments("_Test", "_Test", "First character is an underscore – unchanged."), arguments("A1bc", "a1bc", "First character uppercase, second character a digit – only the first character is lower‑cased."));
    }

    static Stream<Arguments> unicodeAndEmojiProvider() {
        return Stream.of(arguments("Ωmega", "ωmega", "Greek capital omega followed by lowercase – first character is correctly lower‑cased to the Greek small omega."), arguments("😀Test", "😀Test", "String starts with an emoji (surrogate pair) – `Character.isUpperCase` is false, `toLowerCase` leaves the surrogate unchanged, so the original string is returned."));
    }

    @Test
    void shouldReturnNullWhenInputIsNull() {
        // given
        String input = null;
        // when
        String result = BeanUtil.toLowerCamelCase(input);
        // then
        assertNull(result, "Expected null when input is null");
    }

    @Test
    void shouldReturnEmptyWhenInputIsEmpty() {
        // given
        String input = "";
        // when
        String result = BeanUtil.toLowerCamelCase(input);
        // then
        assertEquals("", result, "Empty string should be returned unchanged");
    }

    @Test
    void shouldLeaveStringUnchangedWhenFirstTwoCharsAreUpperCase() {
        // given
        String input = "URL";
        // when
        String result = BeanUtil.toLowerCamelCase(input);
        // then
        assertEquals("URL", result, "String with first two uppercase characters must stay unchanged");
    }

    @Test
    void shouldConvertFirstCharToLowerCaseWhenOnlyFirstCharIsUpperCase() {
        // given
        String input = "Name";
        // when
        String result = BeanUtil.toLowerCamelCase(input);
        // then
        assertEquals("name", result);
    }

    @Test
    void shouldConvertSingleUpperCaseCharToLowerCase() {
        // given
        String input = "A";
        // when
        String result = BeanUtil.toLowerCamelCase(input);
        // then
        assertEquals("a", result);
    }

    @Test
    void shouldLeaveStringUnchangedWhenFirstCharIsAlreadyLowerCase() {
        // given
        String input = "alreadyLower";
        // when
        String result = BeanUtil.toLowerCamelCase(input);
        // then
        assertEquals("alreadyLower", result);
    }

    @Test
    void shouldHandleMixedCaseWhenSecondCharIsLowerCase() {
        // given
        String input = "AbcDef";
        // when
        String result = BeanUtil.toLowerCamelCase(input);
        // then
        assertEquals("abcDef", result);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("nullAndEmptyProvider")
    void shouldHandleNullAndEmptyCases(String input, String expected, String description) {
        // when
        String result = BeanUtil.toLowerCamelCase(input);
        // then
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("singleCharacterProvider")
    void shouldHandleSingleCharacterCases(String input, String expected, String description) {
        String result = BeanUtil.toLowerCamelCase(input);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("twoCharPrefixProvider")
    void shouldHandleTwoCharPrefixCases(String input, String expected, String description) {
        String result = BeanUtil.toLowerCamelCase(input);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("threeOrMoreUppercasePrefixProvider")
    void shouldHandleThreeOrMoreUppercasePrefix(String input, String expected, String description) {
        String result = BeanUtil.toLowerCamelCase(input);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("standardMixedCaseProvider")
    void shouldHandleStandardMixedCaseStrings(String input, String expected, String description) {
        String result = BeanUtil.toLowerCamelCase(input);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("nonLetterFirstCharProvider")
    void shouldHandleNonLetterFirstCharacters(String input, String expected, String description) {
        String result = BeanUtil.toLowerCamelCase(input);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("unicodeAndEmojiProvider")
    void shouldHandleUnicodeAndEmojiCharacters(String input, String expected, String description) {
        String result = BeanUtil.toLowerCamelCase(input);
        assertEquals(expected, result, description);
    }
}
