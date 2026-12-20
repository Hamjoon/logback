package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Token_equals_Test {

    // Tokens reused across several tests
    private Token tokenType100ValueA;

    private Token tokenType100ValueB;

    private Token tokenType200ValueA;

    private Token tokenType100NullValue;

    @BeforeEach
    void setupBeforeEach() {
        tokenType100ValueA = new Token(100, "A");
        // same type & value as tokenType100ValueA
        tokenType100ValueB = new Token(100, "A");
        // same value, different type
        tokenType200ValueA = new Token(200, "A");
        // value == null
        tokenType100NullValue = new Token(100);
    }

    /**
     * Provides a {@link Stream} of arguments for {@link #equals_parameterized(Token, Object, boolean, String)}.
     */
    private static Stream<Arguments> equalsTestCases() {
        // 1. Identical reference (this == o) – true
        Token refToken = new Token(1000, "value");
        // 2. Non‑Token object – false
        String nonToken = "some string";
        // 3. Different type – false
        Token diffType = new Token(1001, "value");
        // 4. Both null values – true
        Token nullBothA = new Token(1000, (String) null);
        Token nullBothB = new Token(1000, (String) null);
        // 5. One null, one non‑null – false
        Token nullOne = new Token(1000, (String) null);
        Token nonNullOne = new Token(1000, "nonNull");
        // 6. Same non‑null value – true
        Token sameValA = new Token(1000, "same");
        Token sameValB = new Token(1000, "same");
        // 7. Different non‑null values – false
        Token diffValA = new Token(1000, "first");
        Token diffValB = new Token(1000, "second");
        // 9. Other is null – false
        // 10. EOF token equality – true
        Token eofNew = new Token(Token.EOF, "EOF");
        // 11. EOF token different value – false
        Token eofDiff = new Token(Token.EOF, "different");
        // 12. Case‑sensitive value mismatch – false
        Token caseA = new Token(1000, "Value");
        Token caseB = new Token(1000, "value");
        // 13. Empty strings – true
        Token emptyA = new Token(1000, "");
        Token emptyB = new Token(1000, "");
        return Stream.of(// Identical reference (this == o)
        Arguments.of(refToken, refToken, true, "Identical object reference (this == o) should return true."), // Non‑Token object
        Arguments.of(new Token(1000, "value"), nonToken, false, "Parameter is not an instance of Token; equals should return false."), // Different type
        Arguments.of(new Token(1000, "value"), diffType, false, "Different type fields (type mismatch) should cause equals to return false."), // Both values null
        Arguments.of(nullBothA, nullBothB, true, "Both tokens have the same type and both values are null; equals should return true."), // One null, one non‑null
        Arguments.of(nullOne, nonNullOne, false, "One token has null value while the other has a non‑null value; equals should return false."), // Same non‑null value
        Arguments.of(sameValA, sameValB, true, "Same type and equal non‑null values; equals should return true."), // Different non‑null values
        Arguments.of(diffValA, diffValB, false, "Same type but different non‑null values; equals should return false."), // Other is null
        Arguments.of(new Token(1000, "value"), null, false, "Other object is null; equals should return false."), // EOF token equality
        Arguments.of(Token.EOF_TOKEN, eofNew, true, "Both tokens have the EOF type and identical value; equals should return true."), // EOF token different value
        Arguments.of(Token.EOF_TOKEN, eofDiff, false, "Both tokens have the EOF type but different values; equals should return false."), // Case‑sensitive mismatch
        Arguments.of(caseA, caseB, false, "Values differ only by case; String.equals is case‑sensitive, so equals should return false."), // Empty string values
        Arguments.of(emptyA, emptyB, true, "Both tokens have empty string values; equals should treat empty strings as equal."));
    }

    @Test
    void equals_returnsTrue_whenSameInstance() {
        assertTrue(tokenType100ValueA.equals(tokenType100ValueA), "Token should be equal to itself (reflexivity).");
    }

    @Test
    void equals_returnsTrue_whenDifferentInstanceSameTypeAndValue() {
        assertTrue(tokenType100ValueA.equals(tokenType100ValueB), "Tokens with same type and value must be equal.");
        // Symmetry check
        assertTrue(tokenType100ValueB.equals(tokenType100ValueA), "Equality should be symmetric.");
    }

    @Test
    void equals_returnsFalse_whenDifferentType() {
        assertFalse(tokenType100ValueA.equals(tokenType200ValueA), "Tokens with different types must not be equal even if values match.");
    }

    @Test
    void equals_returnsFalse_whenDifferentValue() {
        Token tokenDifferentValue = new Token(100, "B");
        assertFalse(tokenType100ValueA.equals(tokenDifferentValue), "Tokens with same type but different values must not be equal.");
    }

    @Test
    void equals_returnsTrue_whenBothValuesNullAndSameType() {
        Token anotherNullValueToken = new Token(100);
        assertTrue(tokenType100NullValue.equals(anotherNullValueToken), "Tokens with null values and same type must be equal.");
    }

    @Test
    void equals_returnsFalse_whenOneValueNullAndOtherNot() {
        assertFalse(tokenType100NullValue.equals(tokenType100ValueA), "Token with null value must not equal token with non‑null value.");
        assertFalse(tokenType100ValueA.equals(tokenType100NullValue), "Equality must be symmetric when one value is null.");
    }

    @Test
    void equals_returnsFalse_whenOtherObjectIsNotToken() {
        Object notAToken = new Object();
        assertFalse(tokenType100ValueA.equals(notAToken), "Token should not be equal to an object of a different class.");
    }

    @Test
    void equals_returnsFalse_whenOtherIsNull() {
        assertFalse(tokenType100ValueA.equals(null), "Token should not be equal to null.");
    }

    @Test
    void equals_considersOnlyTypeAndValue_ignoresOptionsList() {
        List<String> options = Collections.singletonList("opt");
        Token tokenWithOptions = new Token(100, "A", options);
        // tokenWithOptions has same type and value as tokenType100ValueA but a non‑null options list.
        assertTrue(tokenType100ValueA.equals(tokenWithOptions), "Equality should be based solely on type and value, ignoring options list.");
    }

    /**
     * Parameterized test that exercises the exhaustive list of scenarios described in the
     * supplied JSON test suite. Each entry is built explicitly to avoid reflection or string parsing.
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("equalsTestCases")
    void equals_parameterized(Token thisToken, Object other, boolean expected, String description) {
        assertEquals(expected, thisToken.equals(other), description);
    }
}
