package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import java.util.List;
import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Token_getValue_Test {

    /**
     * Supplies the test data for {@link #testGetValue_BasicFunctionality(Token, String)}.
     *
     * Each {@link Arguments} entry corresponds to a case from the JSON specification.
     */
    static Stream<Arguments> provideTokensForGetValue() {
        return Stream.of(// 1. Literal with non‑null value
        Arguments.of(new Token(Token.LITERAL, "sample"), "sample"), // 2. Literal with empty string
        Arguments.of(new Token(Token.LITERAL, ""), ""), // 3. Token created with type only → value is null
        Arguments.of(new Token(Token.PERCENT), null), // 4. Predefined EOF_TOKEN constant
        Arguments.of(Token.EOF_TOKEN, "EOF"), // 5. Predefined BARE_COMPOSITE_KEYWORD_TOKEN constant
        Arguments.of(Token.BARE_COMPOSITE_KEYWORD_TOKEN, "BARE"), // 6. FORMAT_MODIFIER with custom value
        Arguments.of(new Token(Token.FORMAT_MODIFIER, "fmt"), "fmt"), // 7. SIMPLE_KEYWORD with custom value (also checks consistency)
        Arguments.of(new Token(Token.SIMPLE_KEYWORD, "key"), "key"));
    }

    @Test
    @DisplayName("getValue() returns the value supplied via constructor")
    void testGetValue_WithNonNullValue() {
        // given
        String expected = "sampleValue";
        Token token = new Token(Token.LITERAL, expected);
        // when
        String actual = token.getValue();
        // then
        assertEquals(expected, actual, "getValue() should return the value passed to the constructor");
    }

    @Test
    @DisplayName("getValue() returns null when no value is supplied")
    void testGetValue_WithNullValue() {
        // given
        // uses the (int type) constructor → value == null
        Token token = new Token(Token.PERCENT);
        // when
        String actual = token.getValue();
        // then
        assertNull(actual, "getValue() should return null when the token was created without a value");
    }

    @Test
    @DisplayName("getValue() returns null when constructed with only options list")
    void testGetValue_WithOptionsOnly() {
        // given
        List<String> options = Arrays.asList("opt1", "opt2");
        // value == null
        Token token = new Token(Token.FORMAT_MODIFIER, options);
        // when
        String actual = token.getValue();
        // then
        assertNull(actual, "getValue() should be null when the token is created with only an options list");
    }

    @Test
    @DisplayName("getValue() returns the value even when options list is also supplied")
    void testGetValue_WithValueAndOptions() {
        // given
        String expected = "compositeKey";
        List<String> options = Arrays.asList("optA", "optB");
        Token token = new Token(Token.COMPOSITE_KEYWORD, expected, options);
        // when
        String actual = token.getValue();
        // then
        assertEquals(expected, actual, "getValue() must return the supplied value regardless of the presence of an options list");
    }

    /**
     * Parameterized test that covers the basic functionality group of
     * {@code Token#getValue()} as described in the JSON test cases.
     *
     * For each supplied {@link Token} instance we invoke {@code getValue()}
     * twice to ensure the method is idempotent and returns a consistent result.
     */
    @ParameterizedTest(name = "[{index}] token={0}, expected={1}")
    @MethodSource("provideTokensForGetValue")
    @DisplayName("Token#getValue() basic functionality")
    void testGetValue_BasicFunctionality(Token token, String expected) {
        // when – first call
        String firstCall = token.getValue();
        // then – verify first call result
        if (expected == null) {
            assertNull(firstCall, "Expected null value for token: " + token);
        } else {
            assertEquals(expected, firstCall, "First call to getValue() should return the expected string");
        }
        // when – second call (idempotency check)
        String secondCall = token.getValue();
        // then – verify second call result matches the first one
        if (expected == null) {
            assertNull(secondCall, "Second call to getValue() should also return null");
        } else {
            assertEquals(expected, secondCall, "Second call to getValue() should return the same value as the first call");
        }
    }

    @Test
    @DisplayName("Calling getValue() on a null Token reference throws NullPointerException")
    void testGetValue_NullToken() {
        // given
        Token token = null;
        // when / then
        assertThrows(NullPointerException.class, token::getValue, "Invoking getValue() on a null reference must throw NullPointerException");
    }
}