package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Token_hashCode_Test {

    /**
     * Supplies all test cases extracted from the JSON description.
     * The expected values are the exact integers that the original
     * implementation produces (including Java's 32‑bit overflow behaviour).
     */
    static Stream<Arguments> hashCodeCasesProvider() {
        return Stream.of(// -----------------------------------------------------------------
        // Null value handling
        // -----------------------------------------------------------------
        Arguments.of("Null value – Token.PERCENT (type 37, value null) → (29*37)+0 = 1073", Token.PERCENT, null, 1073), Arguments.of("Non‑null value – Token.EOF (type Integer.MAX_VALUE) with value \"EOF\"", Token.EOF, "EOF", 2147483647), // -----------------------------------------------------------------
        // Non‑null value handling
        // -----------------------------------------------------------------
        Arguments.of("Non‑null – SIMPLE_KEYWORD (1004) with value \"test\"", Token.SIMPLE_KEYWORD, "test", 3585614), Arguments.of("Non‑null – FORMAT_MODIFIER (1002) with empty string value", Token.FORMAT_MODIFIER, "", 29058), Arguments.of("Non‑null – OPTION (1006) with value \"OptionValue\"", Token.OPTION, "OptionValue", 1300575186), // -----------------------------------------------------------------
        // Null value handling – additional cases
        // -----------------------------------------------------------------
        Arguments.of("Null value – COMPOSITE_KEYWORD (1005) created via type‑only ctor", Token.COMPOSITE_KEYWORD, null, 29145), Arguments.of("Null value – type 0, value null", 0, null, 0), Arguments.of("Null value – negative type -1, value null", -1, null, -29), // -----------------------------------------------------------------
        // Zero and empty value combinations
        // -----------------------------------------------------------------
        Arguments.of("Zero type with empty string value", 0, "", 0), // -----------------------------------------------------------------
        // String hash collisions (Java's known “FB” / “Ea” collision)
        // -----------------------------------------------------------------
        Arguments.of("Collision – LITERAL (1000) with value \"FB\"", Token.LITERAL, "FB", 31236), Arguments.of("Collision – LITERAL (1000) with value \"Ea\" (same hash as \"FB\")", Token.LITERAL, "Ea", 31236), // -----------------------------------------------------------------
        // Negative type with non‑null value
        // -----------------------------------------------------------------
        Arguments.of("Negative type -1 with value \"neg\"", -1, "neg", 108915));
    }

    @Test
    void hashCode_withNullValue_returnsExpectedResult() {
        // given
        int type = 5;
        // value is null
        Token token = new Token(type);
        // when
        int actualHash = token.hashCode();
        // then
        // result = type
        int expected = type;
        // value is null → add 0
        expected = 29 * expected + 0;
        assertEquals(expected, actualHash, "Hash code should match the manual calculation when value is null");
    }

    @Test
    void hashCode_withNonNullValue_returnsExpectedResult() {
        // given
        int type = 7;
        String value = "testValue";
        // value is non‑null
        Token token = new Token(type, value);
        // when
        int actualHash = token.hashCode();
        // then
        // result = type
        int expected = type;
        // add value hash
        expected = 29 * expected + value.hashCode();
        assertEquals(expected, actualHash, "Hash code should incorporate the value's hash code when value is non‑null");
    }

    @Test
    void hashCode_isConsistentAcrossMultipleCalls() {
        // given
        Token token = new Token(12, "consistent");
        // when
        int first = token.hashCode();
        int second = token.hashCode();
        int third = token.hashCode();
        // then
        assertEquals(first, second, "Hash code should be consistent between calls");
        assertEquals(second, third, "Hash code should be consistent between calls");
    }

    @Test
    void hashCode_differsWhenValueDiffers() {
        // given
        Token tokenA = new Token(10, "valueA");
        Token tokenB = new Token(10, "valueB");
        // when
        int hashA = tokenA.hashCode();
        int hashB = tokenB.hashCode();
        // then
        assertNotEquals(hashA, hashB, "Tokens with the same type but different values must have different hash codes");
    }

    @Test
    void hashCode_differsWhenTypeDiffers() {
        // given
        Token tokenA = new Token(20, "sameValue");
        Token tokenB = new Token(21, "sameValue");
        // when
        int hashA = tokenA.hashCode();
        int hashB = tokenB.hashCode();
        // then
        assertNotEquals(hashA, hashB, "Tokens with different types but the same value must have different hash codes");
    }

    /**
     * Executes a wide range of hashCode scenarios defined in the JSON input.
     * Each argument set contains:
     *   - a human‑readable description (used as the test name)
     *   - the token type (int)
     *   - the token value (String, may be null)
     *   - the expected hash code (int)
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("hashCodeCasesProvider")
    void hashCode_variousScenarios(String description, int type, String value, int expected) {
        // Build the token – use the one‑arg constructor when value is null
        Token token = (value == null) ? new Token(type) : new Token(type, value);
        // Verify that the computed hash matches the pre‑calculated expectation
        assertEquals(expected, token.hashCode(), description);
    }
}