package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class Token_hashCode_Test {

    @Test
    void hashCode_shouldReturnExpectedValue_whenValueIsNull() {
        // given
        // any constant, e.g., 37
        int type = Token.PERCENT;
        // value is null
        Token token = new Token(type);
        // when
        int actualHash = token.hashCode();
        // then
        // because value is null -> added 0
        int expectedHash = 29 * type;
        assertEquals(expectedHash, actualHash, "hashCode should be 29 * type when value is null");
    }

    @Test
    void hashCode_shouldReturnExpectedValue_whenValueIsNonNull() {
        // given
        // any constant, e.g., 1005
        int type = Token.COMPOSITE_KEYWORD;
        String value = "SOME_VALUE";
        Token token = new Token(type, value);
        // when
        int actualHash = token.hashCode();
        // then
        int expectedHash = 29 * type + value.hashCode();
        assertEquals(expectedHash, actualHash, "hashCode should combine type and value hash correctly");
    }

    @Test
    void hashCode_shouldBeConsistentAcrossMultipleInvocations() {
        // given
        Token token = new Token(Token.MINUS, "minus");
        // when
        int first = token.hashCode();
        int second = token.hashCode();
        int third = token.hashCode();
        // then
        assertEquals(first, second, "hashCode must be consistent on repeated calls");
        assertEquals(second, third, "hashCode must be consistent on repeated calls");
    }

    @Test
    void hashCode_shouldDifferForDifferentValues() {
        // given
        Token tokenA = new Token(Token.DOT, "a");
        Token tokenB = new Token(Token.DOT, "b");
        // when
        int hashA = tokenA.hashCode();
        int hashB = tokenB.hashCode();
        // then
        assertNotEquals(hashA, hashB, "Tokens with different non‑null values should produce different hash codes");
    }

    @Test
    void hashCode_shouldDifferForDifferentTypesEvenIfValuesAreEqual() {
        // given
        String commonValue = "common";
        Token tokenType1 = new Token(Token.PERCENT, commonValue);
        Token tokenType2 = new Token(Token.RIGHT_PARENTHESIS, commonValue);
        // when
        int hash1 = tokenType1.hashCode();
        int hash2 = tokenType2.hashCode();
        // then
        assertNotEquals(hash1, hash2, "Tokens with the same value but different types should produce different hash codes");
    }

    /**
     * Group: hashCode - null value
     * Token created with type Token.PERCENT (37) and null value.
     * Expected hash = 29 * 37 = 1073.
     */
    @Test
    void hashCode_nullValue_expectedHash() {
        // constructor without value -> null
        Token token = new Token(Token.PERCENT);
        int actual = token.hashCode();
        // 1073
        int expected = 29 * Token.PERCENT;
        assertEquals(expected, actual, "Hash code for null value should be 29 * type");
    }

    /**
     * Group: hashCode - non‑null value
     * Token created with type Token.COMPOSITE_KEYWORD (1005) and value "BARE".
     * Expected hash = 29 * 1005 + "BARE".hashCode() = 2060427.
     */
    @Test
    void hashCode_nonNullValue_expectedHash() {
        Token token = new Token(Token.COMPOSITE_KEYWORD, "BARE");
        int actual = token.hashCode();
        // 2060427
        int expected = 29 * Token.COMPOSITE_KEYWORD + "BARE".hashCode();
        assertEquals(expected, actual, "Hash code should match the documented calculation for non‑null value");
    }

    /**
     * Group: hashCode - empty string value
     * Token created with type Token.MINUS (45) and value "".
     * Empty string hashCode() is 0, so expected hash = 29 * 45 = 1455.
     */
    @Test
    void hashCode_emptyStringValue_expectedHash() {
        Token token = new Token(Token.MINUS, "");
        int actual = token.hashCode();
        // 1455
        int expected = 29 * Token.MINUS;
        assertEquals(expected, actual, "Empty string is non‑null but its hashCode is 0, therefore result = 29 * type");
    }

    /**
     * Group: hashCode - consistency for equal objects
     * Two tokens with identical type and value must produce the same hash.
     */
    @Test
    void hashCode_consistencyForEqualObjects() {
        Token t1 = new Token(Token.COMPOSITE_KEYWORD, "BARE");
        Token t2 = new Token(Token.COMPOSITE_KEYWORD, "BARE");
        assertEquals(t1.hashCode(), t2.hashCode(), "Identical tokens must have identical hash codes");
    }

    /**
     * Group: hashCode - different objects produce different hash
     * One token has null value, the other has a non‑null value.
     */
    @Test
    void hashCode_differentObjectsProduceDifferentHash() {
        // null value
        Token nullToken = new Token(Token.PERCENT);
        Token nonNullToken = new Token(Token.PERCENT, "x");
        assertNotEquals(nullToken.hashCode(), nonNullToken.hashCode(), "Tokens differing by value (null vs non‑null) must have different hash codes");
    }

    /**
     * Group: hashCode - EOF token with null value
     * Token type = Integer.MAX_VALUE, value = null.
     * Expected hash = 29 * Integer.MAX_VALUE (overflowed to 2147483619).
     */
    @Test
    void hashCode_EOFToken_nullValue_overflowHash() {
        // value is null
        Token token = new Token(Token.EOF);
        int actual = token.hashCode();
        // int overflow occurs automatically
        int expected = 29 * Token.EOF;
        assertEquals(expected, actual, "EOF token with null value should produce overflowed hash as per Java int arithmetic");
    }

    /**
     * Group: hashCode - EOF token with non‑null value
     * Token type = Integer.MAX_VALUE, value = "EOF".
     * Expected hash = (29 * Integer.MAX_VALUE) + "EOF".hashCode() (overflowed to 68799).
     */
    @Test
    void hashCode_EOFToken_nonNullValue_overflowHash() {
        Token token = new Token(Token.EOF, "EOF");
        int actual = token.hashCode();
        // overflowed result
        int expected = 29 * Token.EOF + "EOF".hashCode();
        assertEquals(expected, actual, "EOF token with non‑null value should produce overflowed hash as per Java int arithmetic");
    }

    /**
     * Group: hashCode - null vs empty string equivalence
     * Two tokens with same type (CURLY_LEFT) – one with null, one with "".
     * Both hashes should be equal (29 * 123 = 3567).
     */
    @Test
    void hashCode_nullVsEmptyString_equivalentHash() {
        // null value
        Token nullToken = new Token(Token.CURLY_LEFT);
        // empty string
        Token emptyToken = new Token(Token.CURLY_LEFT, "");
        assertEquals(nullToken.hashCode(), emptyToken.hashCode(), "Null value and empty string should yield identical hash codes when type is equal");
    }

    /**
     * Group: hashCode - consistency across multiple calls
     * Token with type MINUS and value "test". Expected hash = 3,557,803.
     */
    @Test
    void hashCode_consistencyMultipleCalls_expectedHash() {
        Token token = new Token(Token.MINUS, "test");
        // 3,557,803
        int expected = 29 * Token.MINUS + "test".hashCode();
        int first = token.hashCode();
        int second = token.hashCode();
        int third = token.hashCode();
        assertAll(() -> assertEquals(expected, first, "First invocation hash mismatch"), () -> assertEquals(expected, second, "Second invocation hash mismatch"), () -> assertEquals(expected, third, "Third invocation hash mismatch"));
    }

    /**
     * Group: hashCode - different values with same hash (collision)
     * Two different strings "FB" and "Ea" have the same Java hashCode (2236).
     * With identical type SIMPLE_KEYWORD, the token hashes must be equal.
     */
    @Test
    void hashCode_collisionDifferentValues_sameHash() {
        // Verify the string hash collision first (sanity check)
        assertEquals("FB".hashCode(), "Ea".hashCode(), "Sanity check: \"FB\" and \"Ea\" must have identical String hashCode");
        Token token1 = new Token(Token.SIMPLE_KEYWORD, "FB");
        Token token2 = new Token(Token.SIMPLE_KEYWORD, "Ea");
        assertEquals(token1.hashCode(), token2.hashCode(), "Tokens with different values but colliding string hashCodes must produce equal token hashCodes");
    }
}
