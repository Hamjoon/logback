package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class Token_getType_Test {

    /**
     * Provides a stream of {@link Token} instances together with the expected
     * {@code int} type returned by {@link Token#getType()}.
     *
     * <p>All cases described in the JSON specification are represented here,
     * including constant tokens, custom tokens created via the various
     * constructors, edge‑case numeric values and negative values.</p>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> provideTokensForGetType() {
        return Stream.of(// constants
        arguments(Token.EOF_TOKEN, Token.EOF, "EOF_TOKEN should return Integer.MAX_VALUE"), arguments(Token.RIGHT_PARENTHESIS_TOKEN, Token.RIGHT_PARENTHESIS, "RIGHT_PARENTHESIS_TOKEN should return 41"), arguments(Token.BARE_COMPOSITE_KEYWORD_TOKEN, Token.COMPOSITE_KEYWORD, "BARE_COMPOSITE_KEYWORD_TOKEN should return 1005"), arguments(Token.PERCENT_TOKEN, Token.PERCENT, "PERCENT_TOKEN should return 37"), // custom literals
        arguments(new Token(Token.LITERAL, "literal"), Token.LITERAL, "Custom token with LITERAL type (1000)"), arguments(new Token(1234, "custom"), 1234, "Arbitrary type value 1234"), // additional constants
        arguments(new Token(Token.MINUS), Token.MINUS, "Token created with MINUS constant (45)"), arguments(new Token(Token.DOT), Token.DOT, "Token created with DOT constant (46)"), arguments(new Token(Token.CURLY_LEFT), Token.CURLY_LEFT, "Token created with CURLY_LEFT constant (123)"), arguments(new Token(Token.CURLY_RIGHT), Token.CURLY_RIGHT, "Token created with CURLY_RIGHT constant (125)"), arguments(new Token(Token.FORMAT_MODIFIER), Token.FORMAT_MODIFIER, "Token created with FORMAT_MODIFIER constant (1002)"), arguments(new Token(Token.SIMPLE_KEYWORD), Token.SIMPLE_KEYWORD, "Token created with SIMPLE_KEYWORD constant (1004)"), arguments(new Token(Token.OPTION), Token.OPTION, "Token created with OPTION constant (1006)"), // boundary numeric values
        arguments(new Token(0), 0, "Lowest non‑negative type value (0)"), arguments(new Token(-1), -1, "Negative type value (-1)"), arguments(new Token(Integer.MAX_VALUE - 1), Integer.MAX_VALUE - 1, "Value just below EOF (Integer.MAX_VALUE‑1)"));
    }

    @Test
    void getType_returnsTypeProvidedInSingleArgConstructor() {
        // given
        int expectedType = Token.PERCENT;
        Token token = new Token(expectedType);
        // when
        int actualType = token.getType();
        // then
        assertEquals(expectedType, actualType, "Token#getType() should return the type supplied to the constructor");
    }

    @Test
    void getType_returnsTypeProvidedInTwoArgConstructor() {
        // given
        int expectedType = Token.SIMPLE_KEYWORD;
        String value = "SOME_KEYWORD";
        Token token = new Token(expectedType, value);
        // when
        int actualType = token.getType();
        // then
        assertEquals(expectedType, actualType);
    }

    @Test
    void getType_returnsTypeProvidedInThreeArgConstructorWithOptions() {
        // given
        int expectedType = Token.OPTION;
        List<String> options = Arrays.asList("opt1", "opt2");
        Token token = new Token(expectedType, null, options);
        // when
        int actualType = token.getType();
        // then
        assertEquals(expectedType, actualType);
    }

    @Test
    void getType_returnsTypeProvidedInFullConstructor() {
        // given
        int expectedType = Token.COMPOSITE_KEYWORD;
        String value = "COMPOSITE";
        List<String> options = Collections.singletonList("opt");
        Token token = new Token(expectedType, value, options);
        // when
        int actualType = token.getType();
        // then
        assertEquals(expectedType, actualType);
    }

    @Test
    void getType_returnsSpecialConstant_EOF() {
        // given
        Token token = Token.EOF_TOKEN;
        // when
        int actualType = token.getType();
        // then
        assertEquals(Token.EOF, actualType, "EOF_TOKEN should have type Token.EOF");
    }

    @Test
    void getType_returnsSpecialConstant_RIGHT_PARENTHESIS() {
        // given
        Token token = Token.RIGHT_PARENTHESIS_TOKEN;
        // when
        int actualType = token.getType();
        // then
        assertEquals(Token.RIGHT_PARENTHESIS, actualType);
    }

    @Test
    void getType_returnsSpecialConstant_PERCENT() {
        // given
        Token token = Token.PERCENT_TOKEN;
        // when
        int actualType = token.getType();
        // then
        assertEquals(Token.PERCENT, actualType);
    }

    @Test
    void getType_returnsSpecialConstant_BARE_COMPOSITE_KEYWORD() {
        // given
        Token token = Token.BARE_COMPOSITE_KEYWORD_TOKEN;
        // when
        int actualType = token.getType();
        // then
        assertEquals(Token.COMPOSITE_KEYWORD, actualType);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideTokensForGetType")
    void getType_parameterisedTests(Token token, int expected, String description) {
        // when
        int actual = token.getType();
        // then
        assertEquals(expected, actual, description);
    }

    @Test
    void getType_nullReference_throwsNullPointerException() {
        Token token = null;
        assertThrows(NullPointerException.class, token::getType, "Calling getType() on a null reference should throw NullPointerException");
    }
}
