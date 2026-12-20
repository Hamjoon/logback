package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Arrays;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Token_getType_Test {

    /**
     * Supplies a stream of arguments for {@link #getType_variousTokens(String, Token, int)}.
     * Each argument consists of:
     * <ol>
     *   <li>A description (used as the test name).</li>
     *   <li>A {@link Token} instance constructed according to the JSON case.</li>
     *   <li>The expected integer type returned by {@code getType()}.</li>
     * </ol>
     */
    static Stream<org.junit.jupiter.params.provider.Arguments> tokenProvider() {
        return Stream.of(// Static token PERCENT_TOKEN → 37
        org.junit.jupiter.params.provider.Arguments.of("Static token PERCENT_TOKEN should return its type constant PERCENT (37).", Token.PERCENT_TOKEN, Token.PERCENT), // Static token RIGHT_PARENTHESIS_TOKEN → 41
        org.junit.jupiter.params.provider.Arguments.of("Static token RIGHT_PARENTHESIS_TOKEN should return its type constant RIGHT_PARENTHESIS (41).", Token.RIGHT_PARENTHESIS_TOKEN, Token.RIGHT_PARENTHESIS), // LITERAL token created with (int, String)
        org.junit.jupiter.params.provider.Arguments.of("A newly created Token with type LITERAL (1000) and a string value should return 1000 from getType().", new Token(Token.LITERAL, "literalValue"), Token.LITERAL), // FORMAT_MODIFIER token created with single‑int constructor
        org.junit.jupiter.params.provider.Arguments.of("A newly created Token with type FORMAT_MODIFIER (1002) using the single‑argument constructor should return 1002.", new Token(Token.FORMAT_MODIFIER), Token.FORMAT_MODIFIER), // Static EOF token
        org.junit.jupiter.params.provider.Arguments.of("Static token EOF_TOKEN should return Integer.MAX_VALUE as its type.", Token.EOF_TOKEN, Token.EOF), // Negative type value
        org.junit.jupiter.params.provider.Arguments.of("A Token constructed with a negative type value should return that exact negative value.", new Token(-1), -1), // Zero type value
        org.junit.jupiter.params.provider.Arguments.of("A Token constructed with type 0 should return 0.", new Token(0), 0), // Arbitrary large type
        org.junit.jupiter.params.provider.Arguments.of("A Token constructed with an arbitrary large type (9999) should return 9999.", new Token(9999), 9999), // SIMPLE_KEYWORD token with value
        org.junit.jupiter.params.provider.Arguments.of("After calling getValue() on a token of type SIMPLE_KEYWORD (1004), getType() must still return 1004.", new Token(Token.SIMPLE_KEYWORD, "simpleKeyword"), Token.SIMPLE_KEYWORD), // OPTION token using int‑only constructor
        org.junit.jupiter.params.provider.Arguments.of("A Token created with type OPTION (1006) should return 1006, confirming that getType() works for option tokens.", new Token(Token.OPTION), Token.OPTION));
    }

    @Test
    void getType_returnsTypeProvidedInSingleIntConstructor() {
        Token token = new Token(Token.PERCENT);
        assertEquals(Token.PERCENT, token.getType(), "Token.getType() should return the type supplied to the int‑only constructor");
    }

    @Test
    void getType_returnsTypeProvidedInIntAndValueConstructor() {
        Token token = new Token(Token.LITERAL, "some literal");
        assertEquals(Token.LITERAL, token.getType(), "Token.getType() should return the type supplied to the (int, String) constructor");
    }

    @Test
    void getType_returnsTypeProvidedInIntAndOptionsListConstructor() {
        List<String> options = Arrays.asList("opt1", "opt2");
        Token token = new Token(Token.OPTION, options);
        assertEquals(Token.OPTION, token.getType(), "Token.getType() should return the type supplied to the (int, List<String>) constructor");
    }

    @Test
    void getType_returnsTypeProvidedInFullConstructor() {
        List<String> options = Arrays.asList("fmt");
        Token token = new Token(Token.FORMAT_MODIFIER, "format", options);
        assertEquals(Token.FORMAT_MODIFIER, token.getType(), "Token.getType() should return the type supplied to the full (int, String, List<String>) constructor");
    }

    @Test
    void getType_matchesStaticConstantTokens() {
        assertEquals(Token.EOF, Token.EOF_TOKEN.getType(), "EOF_TOKEN should have type Token.EOF");
        assertEquals(Token.RIGHT_PARENTHESIS, Token.RIGHT_PARENTHESIS_TOKEN.getType(), "RIGHT_PARENTHESIS_TOKEN should have type Token.RIGHT_PARENTHESIS");
        assertEquals(Token.PERCENT, Token.PERCENT_TOKEN.getType(), "PERCENT_TOKEN should have type Token.PERCENT");
        assertEquals(Token.COMPOSITE_KEYWORD, Token.BARE_COMPOSITE_KEYWORD_TOKEN.getType(), "BARE_COMPOSITE_KEYWORD_TOKEN should have type Token.COMPOSITE_KEYWORD");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("tokenProvider")
    void getType_variousTokens(String description, Token token, int expected) {
        // Act & Assert
        assertEquals(expected, token.getType(), description);
    }

    @Test
    void getType_nullToken_throwsNullPointerException() {
        Token token = null;
        assertThrows(NullPointerException.class, token::getType, "Calling getType() on a null Token reference should throw NullPointerException.");
    }
}
