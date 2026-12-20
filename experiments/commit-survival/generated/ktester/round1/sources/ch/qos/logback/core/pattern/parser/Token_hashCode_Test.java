package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class Token_hashCode_Test {

    // Tokens used in the tests
    private Token tokenWithNullValue;

    private Token tokenWithValue;

    private Token tokenSameAsFirst;

    private Token tokenDifferentValue;

    private Token tokenDifferentType;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise tokens for each test case
        // type = 5, value = null
        tokenWithNullValue = new Token(5);
        // type = 5, value = "abc"
        tokenWithValue = new Token(5, "abc");
        // identical to tokenWithValue
        tokenSameAsFirst = new Token(5, "abc");
        // same type, different value
        tokenDifferentValue = new Token(5, "def");
        // different type, same value
        tokenDifferentType = new Token(6, "abc");
    }

    @Test
    void hashCode_withNullValue_computesCorrectly() {
        // expected = type + 29*type (value == null contributes 0)
        int expected = 5;
        // value is null
        expected = (29 * expected) + 0;
        assertEquals(expected, tokenWithNullValue.hashCode(), "hashCode should match manual calculation when value is null");
    }

    @Test
    void hashCode_withNonNullValue_computesCorrectly() {
        int expected = 5;
        expected = (29 * expected) + "abc".hashCode();
        assertEquals(expected, tokenWithValue.hashCode(), "hashCode should incorporate the value's hash when value is non‑null");
    }

    @Test
    void hashCode_isConsistentForEqualObjects() {
        assertEquals(tokenWithValue.hashCode(), tokenSameAsFirst.hashCode(), "Equal tokens must have identical hash codes");
    }

    @Test
    void hashCode_differsWhenValueDiffers() {
        assertNotEquals(tokenWithValue.hashCode(), tokenDifferentValue.hashCode(), "Tokens with different values should have different hash codes");
    }

    @Test
    void hashCode_differsWhenTypeDiffers() {
        assertNotEquals(tokenWithValue.hashCode(), tokenDifferentType.hashCode(), "Tokens with different types should have different hash codes");
    }

    /**
     * JSON‑driven test case:
     * <pre>
     *   type = 1000 (Token.LITERAL), value = null
     *   expected hash = (29 * 1000) + 0 = 29000
     * </pre>
     */
    @Test
    void hashCode_typeLiteralValueNull_matchesExpectedFromSpecification() {
        // Construct a token using the public constant LITERAL (type = 1000) and a null value.
        Token literalToken = new Token(Token.LITERAL);
        // value is null → contributes 0
        int expected = (29 * Token.LITERAL) + 0;
        assertEquals(29000, expected, "Manual calculation sanity check");
        assertEquals(expected, literalToken.hashCode(), "hashCode for LITERAL token with null value should be 29000");
    }
}
