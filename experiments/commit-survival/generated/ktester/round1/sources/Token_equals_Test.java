package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import java.util.Arrays;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Token_equals_Test {

    // Tokens that are reused across several test cases
    private static Token tokenTypeA_ValueX;

    private static Token tokenTypeA_ValueX_DiffOptions;

    private static Token tokenTypeA_ValueY;

    private static Token tokenTypeB_ValueX;

    private static Token tokenTypeA_NullValue;

    private static Token tokenTypeA_NullValue_Alt;

    @BeforeAll
    static void setupBeforeAll() {
        // Create tokens once for the whole test suite
        tokenTypeA_ValueX = new Token(1, "X");
        tokenTypeA_ValueX_DiffOptions = new Token(1, "X", Arrays.asList("opt1", "opt2"));
        tokenTypeA_ValueY = new Token(1, "Y");
        tokenTypeB_ValueX = new Token(2, "X");
        tokenTypeA_NullValue = new Token(1, (String) null);
        tokenTypeA_NullValue_Alt = new Token(1, (String) null, Arrays.asList("opt"));
    }

    @AfterAll
    static void teardownAfterAll() {
        // Nullify static references to help GC (optional)
        tokenTypeA_ValueX = null;
        tokenTypeA_ValueX_DiffOptions = null;
        tokenTypeA_ValueY = null;
        tokenTypeB_ValueX = null;
        tokenTypeA_NullValue = null;
        tokenTypeA_NullValue_Alt = null;
    }

    private static Stream<Arguments> provideEqualsMethodTestCases() {
        Token tokenWithNull = new Token(Token.EOF, (String) null);
        // same as tokenTypeA_ValueX
        Token tokenWithValueX = new Token(1, "X");
        return Stream.of(// Identity check – same instance
        Arguments.of(tokenWithValueX, tokenWithValueX, true, "Identity check – the argument refers to the same object, should return true."), // Different class
        Arguments.of(tokenWithValueX, "someString", false, "Argument is not a Token (different class), instanceof check fails, should return false."), // Different type
        Arguments.of(tokenWithValueX, new Token(Token.MINUS, "-"), false, "Both objects are Tokens but have different 'type' fields, should return false."), // Both null values, same type (EOF)
        Arguments.of(new Token(Token.EOF, (String) null), new Token(Token.EOF, (String) null), true, "Both Tokens have the same type and both 'value' fields are null, equality should be true."), // One null value, one non‑null value (EOF)
        Arguments.of(new Token(Token.EOF, (String) null), new Token(Token.EOF, "EOF"), false, "One Token has a null value while the other has a non‑null value; should return false."), // Same type and equal non‑null values (COMPOSITE_KEYWORD)
        Arguments.of(new Token(Token.COMPOSITE_KEYWORD, "BARE"), new Token(Token.COMPOSITE_KEYWORD, "BARE"), true, "Same type and equal non‑null values, should return true."), // Same type but different non‑null values (COMPOSITE_KEYWORD)
        Arguments.of(new Token(Token.COMPOSITE_KEYWORD, "BARE"), new Token(Token.COMPOSITE_KEYWORD, "OTHER"), false, "Same type but different non‑null values, should return false."), // Argument is null
        Arguments.of(tokenWithValueX, null, false, "Argument is null; instanceof check fails, should return false."));
    }

    private static Stream<Arguments> provideAdditionalEqualsTestCases() {
        // Helper tokens
        Token percentTokenNoValue = new Token(Token.PERCENT);
        Token percentTokenWithValue = new Token(Token.PERCENT, "%");
        Token rightParenToken = new Token(Token.RIGHT_PARENTHESIS);
        Token literalAbc = new Token(Token.LITERAL, "abc");
        Token literalDef = new Token(Token.LITERAL, "def");
        Token literalEmpty = new Token(Token.LITERAL, "");
        // static instance with type EOF and value "EOF"
        Token eofStatic = Token.EOF_TOKEN;
        return Stream.of(// Two distinct PERCENT tokens, both values null
        Arguments.of(percentTokenNoValue, new Token(Token.PERCENT), true, "Two distinct Token instances of type PERCENT with both values null are considered equal."), // PERCENT token with null value vs token with non‑null value
        Arguments.of(percentTokenNoValue, percentTokenWithValue, false, "Tokens share the same type (PERCENT) but one has a null value while the other has a non‑null value, so equality is false."), // Two distinct RIGHT_PARENTHESIS tokens, both values null
        Arguments.of(rightParenToken, new Token(Token.RIGHT_PARENTHESIS), true, "Two distinct Token instances of type RIGHT_PARENTHESIS with null values are equal."), // LITERAL tokens with identical non‑null values
        Arguments.of(literalAbc, new Token(Token.LITERAL, "abc"), true, "Tokens of type LITERAL with identical non‑null values \"abc\" are equal."), // LITERAL tokens with different non‑null values
        Arguments.of(literalAbc, literalDef, false, "Tokens of type LITERAL with different non‑null values (\"abc\" vs \"def\") are not equal."), // LITERAL tokens with empty strings
        Arguments.of(literalEmpty, new Token(Token.LITERAL, ""), true, "Tokens of type LITERAL where both values are empty strings are equal."), // LITERAL token empty string vs null value
        Arguments.of(literalEmpty, new Token(Token.LITERAL, (String) null), false, "Tokens of type LITERAL where one value is empty string and the other is null are not equal."), // Comparing static EOF_TOKEN with a new equivalent token
        Arguments.of(eofStatic, new Token(Token.EOF, "EOF"), true, "Comparing a Token created with new Token(Token.EOF, \"EOF\") to the static EOF_TOKEN (same type and same non‑null value) yields true."), // EOF token with value "EOF" vs token with null value
        Arguments.of(new Token(Token.EOF, "EOF"), new Token(Token.EOF, (String) null), false, "Tokens of type EOF where one has value \"EOF\" and the other has null are not equal."));
    }

    @Test
    void equals_sameInstance_returnsTrue() {
        assertTrue(tokenTypeA_ValueX.equals(tokenTypeA_ValueX), "Token should be equal to itself");
    }

    @Test
    void equals_nullObject_returnsFalse() {
        assertFalse(tokenTypeA_ValueX.equals(null), "Token should not be equal to null");
    }

    @Test
    void equals_differentClass_returnsFalse() {
        assertFalse(tokenTypeA_ValueX.equals("some string"), "Token should not be equal to an object of a different class");
    }

    @Test
    void equals_differentType_returnsFalse() {
        assertFalse(tokenTypeA_ValueX.equals(tokenTypeB_ValueX), "Tokens with different 'type' values should not be equal");
    }

    @Test
    void equals_differentValue_returnsFalse() {
        assertFalse(tokenTypeA_ValueX.equals(tokenTypeA_ValueY), "Tokens with the same type but different values should not be equal");
    }

    @Test
    void equals_sameTypeAndValue_returnsTrue() {
        // tokenTypeA_ValueX_DiffOptions has a different options list but equals() ignores it
        assertTrue(tokenTypeA_ValueX.equals(tokenTypeA_ValueX_DiffOptions), "Tokens with identical type and value should be equal regardless of options list");
    }

    @Test
    void equals_bothValuesNull_returnsTrue() {
        assertTrue(tokenTypeA_NullValue.equals(tokenTypeA_NullValue_Alt), "Tokens with same type and both null values should be equal");
    }

    @Test
    void equals_oneValueNull_otherNotNull_returnsFalse() {
        assertFalse(tokenTypeA_NullValue.equals(tokenTypeA_ValueX), "Token with null value should not be equal to token with non‑null value");
    }

    /**
     * Test cases that belong to the "Token.equals method tests" group.
     */
    @ParameterizedTest(name = "{index} => o={1}, expected={2} : {3}")
    @MethodSource("provideEqualsMethodTestCases")
    void equals_methodTests(Token reference, Object o, boolean expected, String description) {
        // The reference token is always tokenTypeA_ValueX (type=1, value="X")
        // except for the special case where we need a token with null value.
        Token ref = (reference != null) ? reference : tokenTypeA_ValueX;
        assertEquals(expected, ref.equals(o), description);
    }

    /**
     * Test cases that belong to the "Token.equals additional tests" group.
     */
    @ParameterizedTest(name = "{index} => o={1}, expected={2} : {3}")
    @MethodSource("provideAdditionalEqualsTestCases")
    void equals_additionalTests(Token reference, Object o, boolean expected, String description) {
        Token ref = (reference != null) ? reference : tokenTypeA_ValueX;
        assertEquals(expected, ref.equals(o), description);
    }
}
