package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class Token_toString_Test {

    /**
     * Supplies the arguments for {@link #toString_parameterized(int, String, String)}.
     *
     * @return a stream of {@link Arguments}
     */
    static Stream<Arguments> provideTokensForToString() {
        return Stream.of(// Percent token
        arguments(Token.PERCENT, null, "Token(%)"), arguments(Token.PERCENT, "percentValue", "Token(%, \"percentValue\")"), // Format modifier token
        arguments(Token.FORMAT_MODIFIER, null, "Token(FormatModifier)"), arguments(Token.FORMAT_MODIFIER, "fmt", "Token(FormatModifier, \"fmt\")"), // Literal token
        arguments(Token.LITERAL, "hello", "Token(LITERAL, \"hello\")"), arguments(Token.LITERAL, null, "Token(LITERAL)"), // Option token
        arguments(Token.OPTION, "opt", "Token(OPTION, \"opt\")"), // Simple keyword token
        arguments(Token.SIMPLE_KEYWORD, "kw", "Token(SIMPLE_KEYWORD, \"kw\")"), // Composite keyword token
        arguments(Token.COMPOSITE_KEYWORD, "comp", "Token(COMPOSITE_KEYWORD, \"comp\")"), // Right parenthesis token
        arguments(Token.RIGHT_PARENTHESIS, null, "Token(RIGHT_PARENTHESIS)"), // Unknown token type
        arguments(9999, null, "Token(UNKNOWN)"), arguments(9999, "x", "Token(UNKNOWN, \"x\")"), // Literal with escaped quotes
        arguments(Token.LITERAL, "He said \"hi\"", "Token(LITERAL, \"He said \\\"hi\\\"\")"));
    }

    @Test
    void toString_percentToken_withoutValue() {
        // GIVEN
        Token token = new Token(Token.PERCENT);
        // WHEN
        String result = token.toString();
        // THEN
        assertEquals("Token(%)", result);
    }

    @Test
    void toString_formatModifierToken_withoutValue() {
        // GIVEN
        Token token = new Token(Token.FORMAT_MODIFIER);
        // WHEN
        String result = token.toString();
        // THEN
        assertEquals("Token(FormatModifier)", result);
    }

    @Test
    void toString_literalToken_withValue() {
        // GIVEN
        String literal = "abc";
        Token token = new Token(Token.LITERAL, literal);
        // WHEN
        String result = token.toString();
        // THEN
        assertEquals("Token(LITERAL, \"abc\")", result);
    }

    @Test
    void toString_optionToken_withoutValue() {
        // GIVEN
        Token token = new Token(Token.OPTION);
        // WHEN
        String result = token.toString();
        // THEN
        assertEquals("Token(OPTION)", result);
    }

    @Test
    void toString_simpleKeywordToken_withoutValue() {
        // GIVEN
        Token token = new Token(Token.SIMPLE_KEYWORD);
        // WHEN
        String result = token.toString();
        // THEN
        assertEquals("Token(SIMPLE_KEYWORD)", result);
    }

    @Test
    void toString_compositeKeywordToken_withoutValue() {
        // GIVEN
        Token token = new Token(Token.COMPOSITE_KEYWORD);
        // WHEN
        String result = token.toString();
        // THEN
        assertEquals("Token(COMPOSITE_KEYWORD)", result);
    }

    @Test
    void toString_rightParenthesisToken_withoutValue() {
        // GIVEN
        Token token = new Token(Token.RIGHT_PARENTHESIS);
        // WHEN
        String result = token.toString();
        // THEN
        assertEquals("Token(RIGHT_PARENTHESIS)", result);
    }

    @Test
    void toString_unknownTokenType() {
        // GIVEN
        int unknownType = 9999;
        Token token = new Token(unknownType);
        // WHEN
        String result = token.toString();
        // THEN
        assertEquals("Token(UNKNOWN)", result);
    }

    @Test
    void toString_tokenWithNullValueAndOptionsList() {
        // GIVEN
        Token token = new Token(Token.LITERAL, null, null);
        // WHEN
        String result = token.toString();
        // THEN
        assertEquals("Token(LITERAL)", result);
    }

    /**
     * Parameterized test that creates a {@link Token} from a type and an optional
     * value and verifies the string representation matches the expectation.
     *
     * @param type     the token type (e.g. {@link Token#PERCENT})
     * @param value    the token value; may be {@code null}
     * @param expected the exact string that {@link Token#toString()} should return
     */
    @ParameterizedTest(name = "{index}: type={0}, value={1} → {2}")
    @MethodSource("provideTokensForToString")
    void toString_parameterized(int type, String value, String expected) {
        // GIVEN
        Token token = (value == null) ? new Token(type) : new Token(type, value);
        // WHEN
        String result = token.toString();
        // THEN
        assertEquals(expected, result);
    }

    @Test
    void toString_staticEOFToken() {
        // EOF token has type Integer.MAX_VALUE and value "EOF"
        assertEquals("Token(UNKNOWN, \"EOF\")", Token.EOF_TOKEN.toString(), "Static EOF_TOKEN should render as UNKNOWN with its value");
    }

    @Test
    void toString_staticRightParenthesisToken() {
        assertEquals("Token(RIGHT_PARENTHESIS)", Token.RIGHT_PARENTHESIS_TOKEN.toString(), "Static RIGHT_PARENTHESIS_TOKEN should render without a value");
    }

    @Test
    void toString_staticBareCompositeKeywordToken() {
        assertEquals("Token(COMPOSITE_KEYWORD, \"BARE\")", Token.BARE_COMPOSITE_KEYWORD_TOKEN.toString(), "Static BARE_COMPOSITE_KEYWORD_TOKEN should render with its value");
    }

    @Test
    void toString_staticPercentToken() {
        assertEquals("Token(%)", Token.PERCENT_TOKEN.toString(), "Static PERCENT_TOKEN should render as % without a value");
    }
}
