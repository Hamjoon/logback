package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Token_toString_Test {

    /**
     * Supplies all combinations of token type, optional value, and the expected
     * {@code toString()} output. The list follows the JSON test cases and also
     * includes the variants that were not covered by the explicit tests above.
     */
    private static Stream<Arguments> provideTokensForToString() {
        return Stream.of(// PERCENT
        Arguments.of(Token.PERCENT, null, "Token(%)"), Arguments.of(Token.PERCENT, "percent", "Token(%, \"percent\")"), // FORMAT_MODIFIER
        Arguments.of(Token.FORMAT_MODIFIER, null, "Token(FormatModifier)"), Arguments.of(Token.FORMAT_MODIFIER, "fmt", "Token(FormatModifier, \"fmt\")"), // LITERAL
        Arguments.of(Token.LITERAL, null, "Token(LITERAL)"), Arguments.of(Token.LITERAL, "text", "Token(LITERAL, \"text\")"), // OPTION
        Arguments.of(Token.OPTION, null, "Token(OPTION)"), Arguments.of(Token.OPTION, "opt", "Token(OPTION, \"opt\")"), // SIMPLE_KEYWORD
        Arguments.of(Token.SIMPLE_KEYWORD, null, "Token(SIMPLE_KEYWORD)"), Arguments.of(Token.SIMPLE_KEYWORD, "simple", "Token(SIMPLE_KEYWORD, \"simple\")"), // COMPOSITE_KEYWORD
        Arguments.of(Token.COMPOSITE_KEYWORD, null, "Token(COMPOSITE_KEYWORD)"), Arguments.of(Token.COMPOSITE_KEYWORD, "composite", "Token(COMPOSITE_KEYWORD, \"composite\")"), // RIGHT_PARENTHESIS
        Arguments.of(Token.RIGHT_PARENTHESIS, null, "Token(RIGHT_PARENTHESIS)"), Arguments.of(Token.RIGHT_PARENTHESIS, ")", "Token(RIGHT_PARENTHESIS, \")\")"), // UNKNOWN (using MINUS as an example of an undefined type)
        Arguments.of(Token.MINUS, null, "Token(UNKNOWN)"), Arguments.of(Token.MINUS, "unknown", "Token(UNKNOWN, \"unknown\")"));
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
    void toString_literalToken_withValue() {
        // GIVEN
        Token token = new Token(Token.LITERAL, "some literal");
        // WHEN
        String result = token.toString();
        // THEN
        assertEquals("Token(LITERAL, \"some literal\")", result);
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
    void toString_simpleKeywordToken_withValue() {
        // GIVEN
        Token token = new Token(Token.SIMPLE_KEYWORD, "LEVEL");
        // WHEN
        String result = token.toString();
        // THEN
        assertEquals("Token(SIMPLE_KEYWORD, \"LEVEL\")", result);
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
    void toString_unknownTypeToken() {
        // GIVEN
        // not one of the defined constants
        int unknownType = 9999;
        Token token = new Token(unknownType, "mystery");
        // WHEN
        String result = token.toString();
        // THEN
        assertEquals("Token(UNKNOWN, \"mystery\")", result);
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

    /**
     * Verifies that {@link Token#toString()} produces the correct textual
     * representation for every supported token type, both when the token
     * carries a value and when the value is {@code null}.
     *
     * The data set mirrors the exhaustive list of expectations supplied in
     * the JSON test description.
     */
    @ParameterizedTest(name = "[{index}] type={0}, value={1}")
    @MethodSource("provideTokensForToString")
    void toString_branchCoverage(int type, String value, String expected) {
        // GIVEN – construct the token according to the presence of a value
        Token token = (value == null) ? new Token(type) : new Token(type, value);
        // WHEN
        String actual = token.toString();
        // THEN
        assertEquals(expected, actual);
    }
}