package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class Token_toString_Test {

    /**
     * Supplies all test cases defined in the JSON document.
     */
    private static Stream<Arguments> tokenToStringProvider() {
        return Stream.of(// PERCENT token
        arguments(Token.PERCENT, null, "Token(%)"), arguments(Token.PERCENT, "percent", "Token(%, \"percent\")"), // FORMAT_MODIFIER token
        arguments(Token.FORMAT_MODIFIER, null, "Token(FormatModifier)"), arguments(Token.FORMAT_MODIFIER, "fmt", "Token(FormatModifier, \"fmt\")"), // LITERAL token
        arguments(Token.LITERAL, null, "Token(LITERAL)"), arguments(Token.LITERAL, "abc", "Token(LITERAL, \"abc\")"), // OPTION token
        arguments(Token.OPTION, null, "Token(OPTION)"), arguments(Token.OPTION, "opt", "Token(OPTION, \"opt\")"), // SIMPLE_KEYWORD token
        arguments(Token.SIMPLE_KEYWORD, null, "Token(SIMPLE_KEYWORD)"), arguments(Token.SIMPLE_KEYWORD, "simple", "Token(SIMPLE_KEYWORD, \"simple\")"), // COMPOSITE_KEYWORD token
        arguments(Token.COMPOSITE_KEYWORD, null, "Token(COMPOSITE_KEYWORD)"), arguments(Token.COMPOSITE_KEYWORD, "comp", "Token(COMPOSITE_KEYWORD, \"comp\")"), // RIGHT_PARENTHESIS token
        arguments(Token.RIGHT_PARENTHESIS, null, "Token(RIGHT_PARENTHESIS)"), arguments(Token.RIGHT_PARENTHESIS, ")", "Token(RIGHT_PARENTHESIS, \")\")"), // UNKNOWN (default) token
        arguments(9999, null, "Token(UNKNOWN)"), arguments(9999, "x", "Token(UNKNOWN, \"x\")"), // EOF token (Integer.MAX_VALUE)
        arguments(Token.EOF, null, "Token(UNKNOWN)"), // Empty string value
        arguments(Token.LITERAL, "", "Token(LITERAL, \"\")"), arguments(Token.PERCENT, "", "Token(%, \"\")"), // Special characters
        arguments(Token.OPTION, "line\nbreak", "Token(OPTION, \"line\\nbreak\")"), arguments(Token.SIMPLE_KEYWORD, "quote\"test", "Token(SIMPLE_KEYWORD, \"quote\\\"test\")"), arguments(Token.COMPOSITE_KEYWORD, "back\\slash", "Token(COMPOSITE_KEYWORD, \"back\\\\slash\")"), // Long value (100 'a's)
        arguments(Token.SIMPLE_KEYWORD, "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "Token(SIMPLE_KEYWORD, \"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa\")"));
    }

    @Test
    void toString_percentToken_withoutValue() {
        Token token = new Token(Token.PERCENT);
        assertEquals("Token(%)", token.toString(), "Percent token without a value should render as Token(%)");
    }

    @Test
    void toString_literalToken_withValue() {
        Token token = new Token(Token.LITERAL, "abc");
        assertEquals("Token(LITERAL, \"abc\")", token.toString(), "Literal token with a value should include the quoted value.");
    }

    @Test
    void toString_formatModifierToken_withoutValue() {
        Token token = new Token(Token.FORMAT_MODIFIER);
        assertEquals("Token(FormatModifier)", token.toString(), "FormatModifier token without a value should render correctly.");
    }

    @Test
    void toString_optionToken_withValue() {
        Token token = new Token(Token.OPTION, "opt");
        assertEquals("Token(OPTION, \"opt\")", token.toString(), "Option token with a value should include the quoted value.");
    }

    @Test
    void toString_simpleKeywordToken_withoutValue() {
        Token token = new Token(Token.SIMPLE_KEYWORD);
        assertEquals("Token(SIMPLE_KEYWORD)", token.toString(), "Simple keyword token without a value should render correctly.");
    }

    @Test
    void toString_compositeKeywordToken_withoutValue() {
        Token token = new Token(Token.COMPOSITE_KEYWORD);
        assertEquals("Token(COMPOSITE_KEYWORD)", token.toString(), "Composite keyword token without a value should render correctly.");
    }

    @Test
    void toString_rightParenthesisToken_withoutValue() {
        Token token = new Token(Token.RIGHT_PARENTHESIS);
        assertEquals("Token(RIGHT_PARENTHESIS)", token.toString(), "Right parenthesis token without a value should render correctly.");
    }

    @Test
    void toString_unknownToken_withoutValue() {
        // 999 is not a defined constant
        Token token = new Token(999);
        assertEquals("Token(UNKNOWN)", token.toString(), "Unknown token type should render as Token(UNKNOWN).");
    }

    @Test
    void toString_tokenWithOptionsList_andNoValue() {
        List<String> options = Collections.singletonList("opt1");
        Token token = new Token(Token.OPTION, null, options);
        // toString() does not consider optionsList, only value.
        assertEquals("Token(OPTION)", token.toString(), "Token with options list but no value should ignore the list in toString().");
    }

    /**
     * Parameterized test that creates a {@link Token} with the supplied type
     * and value (or {@code null}) and verifies the exact string returned by
     * {@link Token#toString()}.
     */
    @ParameterizedTest(name = "{index} => type={0}, value={1}, expected={2}")
    @MethodSource("tokenToStringProvider")
    void toString_variousTokens(int type, String value, String expected) {
        Token token = (value == null) ? new Token(type) : new Token(type, value);
        assertEquals(expected, token.toString(), () -> "Token of type " + type + " with value [" + value + "] produced unexpected string.");
    }

    @Test
    void toString_staticTokens() {
        // RIGHT_PARENTHESIS_TOKEN has a null value
        assertEquals("Token(RIGHT_PARENTHESIS)", Token.RIGHT_PARENTHESIS_TOKEN.toString(), "Static RIGHT_PARENTHESIS_TOKEN should render without a value.");
        // PERCENT_TOKEN has a null value
        assertEquals("Token(%)", Token.PERCENT_TOKEN.toString(), "Static PERCENT_TOKEN should render without a value.");
        // BARE_COMPOSITE_KEYWORD_TOKEN has a non‑null value "BARE"
        assertEquals("Token(COMPOSITE_KEYWORD, \"BARE\")", Token.BARE_COMPOSITE_KEYWORD_TOKEN.toString(), "Static BARE_COMPOSITE_KEYWORD_TOKEN should include its value.");
    }
}
