package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.ScanException;
import org.junit.jupiter.api.*;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class Tokenizer_tokenize_Test {

    /**
     * Instance under test – created per test case.
     */
    private Tokenizer tokenizer;

    /**
     * Expected list of tokens that will be compared with the actual result.
     */
    private List<Token> expectedTokens;

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a fresh list for each test.
        expectedTokens = new ArrayList<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental cross‑test contamination.
        tokenizer = null;
        expectedTokens.clear();
    }

    @Test
    void literalOnly() throws ScanException {
        // given
        String pattern = "plainText";
        tokenizer = new Tokenizer(pattern);
        expectedTokens.add(new Token(Token.Type.LITERAL, pattern));
        // when
        List<Token> actual = tokenizer.tokenize();
        // then
        assertEquals(expectedTokens, actual);
    }

    @Test
    void simpleVariable() throws ScanException {
        // given
        String pattern = "${var}";
        tokenizer = new Tokenizer(pattern);
        // ${
        expectedTokens.add(Token.START_TOKEN);
        // var
        expectedTokens.add(new Token(Token.Type.LITERAL, "var"));
        // }
        expectedTokens.add(Token.CURLY_RIGHT_TOKEN);
        // when
        List<Token> actual = tokenizer.tokenize();
        // then
        assertEquals(expectedTokens, actual);
    }

    @Test
    void literalWithColonAndDollarEdgeCases() throws ScanException {
        // given – a pattern that ends with a colon and a dollar sign
        String pattern = "a:$";
        tokenizer = new Tokenizer(pattern);
        expectedTokens.add(new Token(Token.Type.LITERAL, "a"));
        expectedTokens.add(new Token(Token.Type.LITERAL, ":$"));
        // when
        List<Token> actual = tokenizer.tokenize();
        // then
        assertEquals(expectedTokens, actual);
    }

    @Test
    void defaultSeparator() throws ScanException {
        // given – default value syntax ${name:-default}
        String pattern = "${name:-default}";
        tokenizer = new Tokenizer(pattern);
        // ${
        expectedTokens.add(Token.START_TOKEN);
        // name
        expectedTokens.add(new Token(Token.Type.LITERAL, "name"));
        // :-
        expectedTokens.add(Token.DEFAULT_SEP_TOKEN);
        expectedTokens.add(new Token(Token.Type.LITERAL, "default"));
        // }
        expectedTokens.add(Token.CURLY_RIGHT_TOKEN);
        // when
        List<Token> actual = tokenizer.tokenize();
        // then
        assertEquals(expectedTokens, actual);
    }

    @Test
    void nestedVariables() throws ScanException {
        // given – nested variable expression ${outer${inner}}
        String pattern = "${outer${inner}}";
        tokenizer = new Tokenizer(pattern);
        // ${
        expectedTokens.add(Token.START_TOKEN);
        expectedTokens.add(new Token(Token.Type.LITERAL, "outer"));
        // ${
        expectedTokens.add(Token.START_TOKEN);
        expectedTokens.add(new Token(Token.Type.LITERAL, "inner"));
        // }
        expectedTokens.add(Token.CURLY_RIGHT_TOKEN);
        // }
        expectedTokens.add(Token.CURLY_RIGHT_TOKEN);
        // when
        List<Token> actual = tokenizer.tokenize();
        // then
        assertEquals(expectedTokens, actual);
    }

    @Test
    @DisplayName("Simple literal pattern – no placeholders")
    void testSimpleLiteral() throws ScanException {
        // given
        String pattern = "plain text without placeholders";
        tokenizer = new Tokenizer(pattern);
        expectedTokens.add(new Token(Token.Type.LITERAL, pattern));
        // when
        List<Token> actual = tokenizer.tokenize();
        // then
        assertEquals(expectedTokens, actual);
    }

    @Test
    @DisplayName("Single variable placeholder")
    void testSingleVariable() throws ScanException {
        // given
        String pattern = "${user}";
        tokenizer = new Tokenizer(pattern);
        // ${
        expectedTokens.add(Token.START_TOKEN);
        // variable name
        expectedTokens.add(new Token(Token.Type.LITERAL, "user"));
        // }
        expectedTokens.add(Token.CURLY_RIGHT_TOKEN);
        // when
        List<Token> actual = tokenizer.tokenize();
        // then
        assertEquals(expectedTokens, actual);
    }

    @Test
    @DisplayName("Variable with default value using ':-' syntax")
    void testVariableWithDefaultValue() throws ScanException {
        // given
        String pattern = "${user:-unknown}";
        tokenizer = new Tokenizer(pattern);
        // ${
        expectedTokens.add(Token.START_TOKEN);
        // name
        expectedTokens.add(new Token(Token.Type.LITERAL, "user"));
        // :-
        expectedTokens.add(Token.DEFAULT_SEP_TOKEN);
        expectedTokens.add(new Token(Token.Type.LITERAL, "unknown"));
        // }
        expectedTokens.add(Token.CURLY_RIGHT_TOKEN);
        // when
        List<Token> actual = tokenizer.tokenize();
        // then
        assertEquals(expectedTokens, actual);
    }

    @Test
    @DisplayName("Trailing colon in default‑value state (LOGBACK‑1140)")
    void testTrailingColonInDefaultValueState() throws ScanException {
        // given
        String pattern = "${user:-}";
        tokenizer = new Tokenizer(pattern);
        // ${
        expectedTokens.add(Token.START_TOKEN);
        // name
        expectedTokens.add(new Token(Token.Type.LITERAL, "user"));
        // :-
        expectedTokens.add(Token.DEFAULT_SEP_TOKEN);
        // the colon after the empty default value is emitted as a literal token
        expectedTokens.add(new Token(Token.Type.LITERAL, ":"));
        // }
        expectedTokens.add(Token.CURLY_RIGHT_TOKEN);
        // when
        List<Token> actual = tokenizer.tokenize();
        // then
        assertEquals(expectedTokens, actual);
    }

    @Test
    @DisplayName("Trailing opening '${' without closing '}' (LOGBACK‑1149)")
    void testTrailingDollarInStartState() throws ScanException {
        // given
        String pattern = "${";
        tokenizer = new Tokenizer(pattern);
        // the whole sequence is emitted as a literal token
        expectedTokens.add(new Token(Token.Type.LITERAL, "${"));
        // when
        List<Token> actual = tokenizer.tokenize();
        // then
        assertEquals(expectedTokens, actual);
    }

    @Test
    @DisplayName("Escaped dollar signs are treated as a literal")
    void testEscapedDollarLiteral() throws ScanException {
        // given
        String pattern = "$$";
        tokenizer = new Tokenizer(pattern);
        expectedTokens.add(new Token(Token.Type.LITERAL, "$$"));
        // when
        List<Token> actual = tokenizer.tokenize();
        // then
        assertEquals(expectedTokens, actual);
    }

    @Test
    @DisplayName("Complex pattern mixing literals, default values and plain variables")
    void testComplexPatternMixedTokens() throws ScanException {
        // given
        String pattern = "User ${user:-guest} logged in at ${time}";
        tokenizer = new Tokenizer(pattern);
        expectedTokens.add(new Token(Token.Type.LITERAL, "User "));
        // ${
        expectedTokens.add(Token.START_TOKEN);
        expectedTokens.add(new Token(Token.Type.LITERAL, "user"));
        // :-
        expectedTokens.add(Token.DEFAULT_SEP_TOKEN);
        expectedTokens.add(new Token(Token.Type.LITERAL, "guest"));
        // }
        expectedTokens.add(Token.CURLY_RIGHT_TOKEN);
        expectedTokens.add(new Token(Token.Type.LITERAL, " logged in at "));
        // ${
        expectedTokens.add(Token.START_TOKEN);
        expectedTokens.add(new Token(Token.Type.LITERAL, "time"));
        // }
        expectedTokens.add(Token.CURLY_RIGHT_TOKEN);
        // when
        List<Token> actual = tokenizer.tokenize();
        // then
        assertEquals(expectedTokens, actual);
    }

    @Test
    @DisplayName("Empty pattern yields an empty token list")
    void testEmptyPattern() throws ScanException {
        // given
        String pattern = "";
        tokenizer = new Tokenizer(pattern);
        // expectedTokens stays empty
        // when
        List<Token> actual = tokenizer.tokenize();
        // then
        assertEquals(expectedTokens, actual);
    }

    @Test
    @DisplayName("Colon outside default‑value state is part of the literal")
    void testPatternEndingWithColonOutsideDefaultState() throws ScanException {
        // given
        String pattern = "path:/home/user";
        tokenizer = new Tokenizer(pattern);
        expectedTokens.add(new Token(Token.Type.LITERAL, "path:/home/user"));
        // when
        List<Token> actual = tokenizer.tokenize();
        // then
        assertEquals(expectedTokens, actual);
    }

    @Test
    @DisplayName("Nested placeholders are not supported – should throw ScanException")
    void testNestedPlaceholderNotSupported() {
        // given
        String pattern = "${outer${inner}}";
        tokenizer = new Tokenizer(pattern);
        // when / then
        assertThrows(ScanException.class, () -> tokenizer.tokenize(), "Tokenizer should throw ScanException for nested placeholders");
    }
}
