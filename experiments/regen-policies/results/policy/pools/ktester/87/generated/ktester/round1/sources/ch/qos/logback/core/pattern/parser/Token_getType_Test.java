package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class Token_getType_Test {

    /**
     * Provides a stream of arguments: expected token type and a freshly created {@link Token}
     * instance using the various public constructors.
     */
    private static Stream<Arguments> tokenProvider() {
        return Stream.of(// Simple one‑argument constructors (type only)
        Arguments.of(Token.PERCENT, new Token(Token.PERCENT)), Arguments.of(Token.RIGHT_PARENTHESIS, new Token(Token.RIGHT_PARENTHESIS)), Arguments.of(Token.MINUS, new Token(Token.MINUS)), Arguments.of(Token.DOT, new Token(Token.DOT)), Arguments.of(Token.CURLY_LEFT, new Token(Token.CURLY_LEFT)), Arguments.of(Token.CURLY_RIGHT, new Token(Token.CURLY_RIGHT)), Arguments.of(Token.FORMAT_MODIFIER, new Token(Token.FORMAT_MODIFIER)), Arguments.of(Token.EOF, new Token(Token.EOF)), // Two‑argument constructors (type + value)
        Arguments.of(Token.LITERAL, new Token(Token.LITERAL, "some literal")), Arguments.of(Token.SIMPLE_KEYWORD, new Token(Token.SIMPLE_KEYWORD, "keyword")), Arguments.of(Token.COMPOSITE_KEYWORD, new Token(Token.COMPOSITE_KEYWORD, "composite")), // Constructor with options list
        Arguments.of(Token.OPTION, new Token(Token.OPTION, Collections.emptyList())), Arguments.of(Token.OPTION, new Token(Token.OPTION, Arrays.asList("opt1", "opt2"))));
    }

    @Test
    void getType_returnsPercentConstant() {
        Token token = new Token(Token.PERCENT);
        assertEquals(Token.PERCENT, token.getType(), "Token type should be PERCENT (37)");
    }

    @Test
    void getType_returnsRightParenthesisConstant() {
        Token token = new Token(Token.RIGHT_PARENTHESIS);
        assertEquals(Token.RIGHT_PARENTHESIS, token.getType(), "Token type should be RIGHT_PARENTHESIS (41)");
    }

    @Test
    void getType_returnsMinusConstant() {
        Token token = new Token(Token.MINUS);
        assertEquals(Token.MINUS, token.getType(), "Token type should be MINUS (45)");
    }

    @Test
    void getType_returnsDotConstant() {
        Token token = new Token(Token.DOT);
        assertEquals(Token.DOT, token.getType(), "Token type should be DOT (46)");
    }

    @Test
    void getType_returnsCurlyLeftConstant() {
        Token token = new Token(Token.CURLY_LEFT);
        assertEquals(Token.CURLY_LEFT, token.getType(), "Token type should be CURLY_LEFT (123)");
    }

    @Test
    void getType_returnsCurlyRightConstant() {
        Token token = new Token(Token.CURLY_RIGHT);
        assertEquals(Token.CURLY_RIGHT, token.getType(), "Token type should be CURLY_RIGHT (125)");
    }

    @Test
    void getType_returnsLiteralConstant() {
        Token token = new Token(Token.LITERAL, "some literal");
        assertEquals(Token.LITERAL, token.getType(), "Token type should be LITERAL (1000)");
    }

    @Test
    void getType_returnsFormatModifierConstant() {
        Token token = new Token(Token.FORMAT_MODIFIER);
        assertEquals(Token.FORMAT_MODIFIER, token.getType(), "Token type should be FORMAT_MODIFIER (1002)");
    }

    @Test
    void getType_returnsSimpleKeywordConstant() {
        Token token = new Token(Token.SIMPLE_KEYWORD, "keyword");
        assertEquals(Token.SIMPLE_KEYWORD, token.getType(), "Token type should be SIMPLE_KEYWORD (1004)");
    }

    @Test
    void getType_returnsCompositeKeywordConstant() {
        Token token = new Token(Token.COMPOSITE_KEYWORD, "composite");
        assertEquals(Token.COMPOSITE_KEYWORD, token.getType(), "Token type should be COMPOSITE_KEYWORD (1005)");
    }

    @Test
    void getType_returnsOptionConstant() {
        Token token = new Token(Token.OPTION, Collections.emptyList());
        assertEquals(Token.OPTION, token.getType(), "Token type should be OPTION (1006)");
    }

    @Test
    void getType_returnsEofConstant() {
        Token token = new Token(Token.EOF);
        assertEquals(Token.EOF, token.getType(), "Token type should be EOF (Integer.MAX_VALUE)");
    }

    @Test
    void getType_returnsStaticEofTokenConstant() {
        // EOF_TOKEN is a pre‑created static instance.
        assertEquals(Token.EOF, Token.EOF_TOKEN.getType(), "Static EOF_TOKEN should have type EOF");
    }

    @Test
    void getType_returnsStaticRightParenthesisTokenConstant() {
        assertEquals(Token.RIGHT_PARENTHESIS, Token.RIGHT_PARENTHESIS_TOKEN.getType(), "Static RIGHT_PARENTHESIS_TOKEN should have type RIGHT_PARENTHESIS");
    }

    @Test
    void getType_returnsStaticBareCompositeKeywordTokenConstant() {
        assertEquals(Token.COMPOSITE_KEYWORD, Token.BARE_COMPOSITE_KEYWORD_TOKEN.getType(), "Static BARE_COMPOSITE_KEYWORD_TOKEN should have type COMPOSITE_KEYWORD");
    }

    @Test
    void getType_returnsStaticPercentTokenConstant() {
        assertEquals(Token.PERCENT, Token.PERCENT_TOKEN.getType(), "Static PERCENT_TOKEN should have type PERCENT");
    }

    @Test
    void getType_withOptionsListPreservesType() {
        List<String> opts = Arrays.asList("opt1", "opt2");
        Token token = new Token(Token.OPTION, opts);
        assertEquals(Token.OPTION, token.getType(), "Token created with an options list should retain its type");
    }

    @ParameterizedTest(name = "[{index}] type={0}")
    @MethodSource("tokenProvider")
    void getType_returnsCorrectConstant(int expectedType, Token token) {
        assertEquals(expectedType, token.getType(), () -> "Token type should be " + expectedType);
    }

    @Test
    void getType_staticEofToken() {
        assertEquals(Token.EOF, Token.EOF_TOKEN.getType(), "Static EOF_TOKEN should have type EOF");
    }

    @Test
    void getType_staticRightParenthesisToken() {
        assertEquals(Token.RIGHT_PARENTHESIS, Token.RIGHT_PARENTHESIS_TOKEN.getType(), "Static RIGHT_PARENTHESIS_TOKEN should have type RIGHT_PARENTHESIS");
    }

    @Test
    void getType_staticBareCompositeKeywordToken() {
        assertEquals(Token.COMPOSITE_KEYWORD, Token.BARE_COMPOSITE_KEYWORD_TOKEN.getType(), "Static BARE_COMPOSITE_KEYWORD_TOKEN should have type COMPOSITE_KEYWORD");
    }

    @Test
    void getType_staticPercentToken() {
        assertEquals(Token.PERCENT, Token.PERCENT_TOKEN.getType(), "Static PERCENT_TOKEN should have type PERCENT");
    }

    @Test
    void getType_isImmutableAfterHashCode() {
        Token token = new Token(Token.SIMPLE_KEYWORD, "immutable");
        int original = token.getType();
        // Invoke hashCode – should not affect the internal state.
        token.hashCode();
        assertEquals(original, token.getType(), "Token type must remain unchanged after hashCode()");
    }

    @Test
    void getType_isImmutableAfterToString() {
        Token token = new Token(Token.COMPOSITE_KEYWORD, "immutable");
        int original = token.getType();
        // Invoke toString – should not affect the internal state.
        token.toString();
        assertEquals(original, token.getType(), "Token type must remain unchanged after toString()");
    }

    @Test
    void getType_isImmutableAfterEquals() {
        Token token1 = new Token(Token.LITERAL, "value");
        Token token2 = new Token(Token.LITERAL, "value");
        int original = token1.getType();
        // Invoke equals – should not affect the internal state.
        assertTrue(token1.equals(token2), "Tokens with same content should be equal");
        assertEquals(original, token1.getType(), "Token type must remain unchanged after equals()");
    }
}
