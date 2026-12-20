package ch.qos.logback.core;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class PropertyDefinerBase_booleanAsStr_Test {

    /**
     * Provider for value‑equality cases.
     */
    static Stream<Arguments> booleanAsStrValueEqualityProvider() {
        return Stream.of(Arguments.of(true, "true"), Arguments.of(false, "false"));
    }

    /**
     * Provider for reference‑equality cases.
     */
    static Stream<Arguments> booleanAsStrReferenceEqualityProvider() {
        return Stream.of(// The third argument indicates which Boolean constant we expect to match.
        Arguments.of(true, "true", "TRUE"), Arguments.of(false, "false", "FALSE"));
    }

    /**
     * Provider for no‑exception cases.
     */
    static Stream<Arguments> booleanAsStrNoExceptionProvider() {
        return Stream.of(Arguments.of(true, "true"), Arguments.of(false, "false"));
    }

    /**
     * Verify that {@code booleanAsStr(true)} returns the string "true".
     */
    @Test
    void whenTrue_thenReturnsStringTrue() {
        // given
        boolean input = true;
        // when
        String result = PropertyDefinerBase.booleanAsStr(input);
        // then
        assertEquals("true", result, "booleanAsStr(true) should return \"true\"");
    }

    /**
     * Verify that {@code booleanAsStr(false)} returns the string "false".
     */
    @Test
    void whenFalse_thenReturnsStringFalse() {
        // given
        boolean input = false;
        // when
        String result = PropertyDefinerBase.booleanAsStr(input);
        // then
        assertEquals("false", result, "booleanAsStr(false) should return \"false\"");
    }

    /**
     * Value‑equality test group (booleanAsStr).
     *
     * <p>Ensures that the method returns the expected textual representation.
     */
    @ParameterizedTest(name = "booleanAsStr({0}) → \"{1}\"")
    @MethodSource("booleanAsStrValueEqualityProvider")
    void booleanAsStr_valueEquality(boolean input, String expected) {
        // when
        String result = PropertyDefinerBase.booleanAsStr(input);
        // then
        assertEquals(expected, result, () -> "Expected booleanAsStr(" + input + ") to return \"" + expected + "\"");
    }

    /**
     * Reference‑equality test group (booleanAsStr_referenceEquality).
     *
     * <p>Verifies that the returned string is the exact same instance as the
     * {@link Boolean} constants' {@code toString()} results.
     */
    @ParameterizedTest(name = "booleanAsStr({0}) returns same instance as Boolean.{1}.toString()")
    @MethodSource("booleanAsStrReferenceEqualityProvider")
    void booleanAsStr_referenceEquality(boolean input, String expected, String booleanConstant) {
        // when
        String result = PropertyDefinerBase.booleanAsStr(input);
        // then
        String canonical = Boolean.valueOf(booleanConstant).toString();
        assertSame(canonical, result, () -> "Expected booleanAsStr(" + input + ") to return the same instance as " + "Boolean." + booleanConstant + ".toString()");
    }

    /**
     * No‑exception test group (booleanAsStr_noException).
     *
     * <p>Simply calls the method and asserts that no exception is thrown.
     * The returned value is also checked for completeness.
     */
    @ParameterizedTest(name = "booleanAsStr({0}) completes without exception")
    @MethodSource("booleanAsStrNoExceptionProvider")
    void booleanAsStr_noException(boolean input, String expected) {
        // when / then
        assertDoesNotThrow(() -> {
            String result = PropertyDefinerBase.booleanAsStr(input);
            // additional sanity check
            assertEquals(expected, result);
        }, "booleanAsStr should not throw for input: " + input);
    }
}
