package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class PropertyDefinerBase_booleanAsStr_Test {

    private static Stream<Arguments> referenceEqualityProvider() {
        return Stream.of(Arguments.of(true, Boolean.TRUE.toString()), Arguments.of(false, Boolean.FALSE.toString()));
    }

    private static Stream<Arguments> parsingProvider() {
        return Stream.of(Arguments.of(true), Arguments.of(false));
    }

    @Test
    @DisplayName("booleanAsStr(true) should return \"true\"")
    void shouldReturnTrueStringWhenInputIsTrue() {
        // given
        boolean input = true;
        // when
        String result = PropertyDefinerBase.booleanAsStr(input);
        // then
        assertEquals("true", result, "The method should return the string \"true\" for a true argument");
    }

    @Test
    @DisplayName("booleanAsStr(false) should return \"false\"")
    void shouldReturnFalseStringWhenInputIsFalse() {
        // given
        boolean input = false;
        // when
        String result = PropertyDefinerBase.booleanAsStr(input);
        // then
        assertEquals("false", result, "The method should return the string \"false\" for a false argument");
    }

    /**
     * Verifies that the returned {@code String} instance is exactly the same
     * object as {@code Boolean.TRUE.toString()} or {@code Boolean.FALSE.toString()}
     * depending on the input.  This matches the expectation expressed in the
     * {@code booleanAsStr_reference} test cases.
     */
    @ParameterizedTest(name = "booleanAsStr({0}) should return same instance as Boolean.{1}.toString()")
    @MethodSource("referenceEqualityProvider")
    void shouldReturnSameStringInstanceAsBooleanToString(boolean input, String expectedReference) {
        // when
        String result = PropertyDefinerBase.booleanAsStr(input);
        // then
        assertSame(expectedReference, result, () -> "Expected the same String instance as " + expectedReference);
    }

    /**
     * Ensures that the string produced by {@code booleanAsStr} can be parsed
     * back to the original boolean value using {@link Boolean#parseBoolean(String)}.
     * This satisfies the {@code booleanAsStr_parsing} test cases.
     */
    @ParameterizedTest(name = "booleanAsStr({0}) should parse back to {0}")
    @MethodSource("parsingProvider")
    void shouldParseBackToOriginalBoolean(boolean input) {
        // when
        String result = PropertyDefinerBase.booleanAsStr(input);
        // then
        boolean parsed = Boolean.parseBoolean(result);
        assertEquals(input, parsed, () -> "Parsing the result \"" + result + "\" should yield the original boolean value");
    }
}