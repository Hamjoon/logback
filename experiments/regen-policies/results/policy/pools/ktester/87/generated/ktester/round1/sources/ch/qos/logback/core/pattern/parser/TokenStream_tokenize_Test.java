package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.pattern.util.AlmostAsIsEscapeUtil;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import org.junit.jupiter.api.*;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.util.Collections;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class TokenStream_tokenize_Test {

    @Test
    void shouldRejectEmptyPattern() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> new TokenStream("").tokenize(), "An empty pattern must cause IllegalArgumentException");
        assertTrue(thrown.getMessage().contains("null or empty pattern"));
    }

    @Test
    void shouldTokenizeSingleLiteral() throws ScanException {
        List<Token> actual = new TokenStream("hello").tokenize();
        List<Token> expected = new ArrayList<>();
        expected.add(new Token(Token.LITERAL, "hello"));
        assertEquals(expected, actual);
    }

    @Test
    void shouldHandleEscapedPercentInLiteral() throws ScanException {
        // "hello\%world" → literal "hello%world"
        List<Token> actual = new TokenStream("hello\\%world").tokenize();
        List<Token> expected = new ArrayList<>();
        expected.add(new Token(Token.LITERAL, "hello%world"));
        assertEquals(expected, actual);
    }

    @Test
    void shouldTokenizePercentKeywordSequence() throws ScanException {
        // "%c" → percent token + simple keyword "c"
        List<Token> actual = new TokenStream("%c").tokenize();
        List<Token> expected = new ArrayList<>();
        expected.add(Token.PERCENT_TOKEN);
        expected.add(new Token(Token.SIMPLE_KEYWORD, "c"));
        assertEquals(expected, actual);
    }

    @Test
    void shouldTokenizeMultipleKeywordsAndLiterals() throws ScanException {
        // "xyz%-34c" → literal "xyz", percent, format modifier "-34", keyword "c"
        List<Token> actual = new TokenStream("xyz%-34c").tokenize();
        List<Token> expected = new ArrayList<>();
        expected.add(new Token(Token.LITERAL, "xyz"));
        expected.add(Token.PERCENT_TOKEN);
        expected.add(new Token(Token.FORMAT_MODIFIER, "-34"));
        expected.add(new Token(Token.SIMPLE_KEYWORD, "c"));
        assertEquals(expected, actual);
    }

    @Test
    void shouldParseCompositeKeywordWithParentheses() throws ScanException {
        // "%d(A)" using an escape util that does not alter the characters
        IEscapeUtil escapeUtil = new AlmostAsIsEscapeUtil();
        List<Token> actual = new TokenStream("%d(A)", escapeUtil).tokenize();
        List<Token> expected = new ArrayList<>();
        expected.add(Token.PERCENT_TOKEN);
        expected.add(new Token(Token.COMPOSITE_KEYWORD, "d"));
        expected.add(new Token(Token.LITERAL, "A"));
        expected.add(Token.RIGHT_PARENTHESIS_TOKEN);
        assertEquals(expected, actual);
    }

    @Test
    void shouldParseCompositeKeywordWithOption() throws ScanException {
        // "%d(A){o}" → composite keyword with a single option "o"
        IEscapeUtil escapeUtil = new AlmostAsIsEscapeUtil();
        List<Token> actual = new TokenStream("%d(A){o}", escapeUtil).tokenize();
        List<Token> expected = new ArrayList<>();
        expected.add(Token.PERCENT_TOKEN);
        expected.add(new Token(Token.COMPOSITE_KEYWORD, "d"));
        expected.add(new Token(Token.LITERAL, "A"));
        expected.add(Token.RIGHT_PARENTHESIS_TOKEN);
        List<String> opt = new ArrayList<>();
        opt.add("o");
        expected.add(new Token(Token.OPTION, opt));
        assertEquals(expected, actual);
    }

    @Test
    void shouldParseNestedCompositeKeyword() throws ScanException {
        // "a %subst(%b C)" → literal "a ", percent, composite "subst",
        // inner percent‑keyword "%b", literal " C", right parenthesis
        IEscapeUtil escapeUtil = new AlmostAsIsEscapeUtil();
        List<Token> actual = new TokenStream("a %subst(%b C)", escapeUtil).tokenize();
        List<Token> expected = new ArrayList<>();
        expected.add(new Token(Token.LITERAL, "a "));
        expected.add(Token.PERCENT_TOKEN);
        expected.add(new Token(Token.COMPOSITE_KEYWORD, "subst"));
        expected.add(Token.PERCENT_TOKEN);
        expected.add(new Token(Token.SIMPLE_KEYWORD, "b"));
        expected.add(new Token(Token.LITERAL, " C"));
        expected.add(Token.RIGHT_PARENTHESIS_TOKEN);
        assertEquals(expected, actual);
    }

    @Test
    void shouldThrowWhenPatternEndsPrematurelyInModifierOrOption() {
        // "%-" (format modifier without keyword) should cause ScanException
        ScanException ex = assertThrows(ScanException.class, () -> new TokenStream("%-").tokenize(), "Unexpected end of pattern string should raise ScanException");
        assertTrue(ex.getMessage().contains("Unexpected end of pattern"));
    }

    /**
     * Literal token – verifies that a pattern consisting solely of literal
     * characters results in a single LITERAL token.
     */
    @ParameterizedTest(name = "Literal token for pattern \"{0}\"")
    @CsvSource({ "'abc'", "'Hello World!'", "'12345'" })
    void shouldCreateSingleLiteralToken(String pattern) throws ScanException {
        List<Token> actual = new TokenStream(pattern).tokenize();
        List<Token> expected = new ArrayList<>();
        expected.add(new Token(Token.LITERAL, pattern));
        assertEquals(expected, actual);
    }

    /**
     * Simple keyword token – a pattern that starts with the escape character
     * followed by a keyword name should yield a PERCENT token and a
     * SIMPLE_KEYWORD token.
     */
    @ParameterizedTest(name = "Simple keyword token for pattern \"{0}\"")
    @CsvSource({ "'%msg'", "'%level'", "'%date'" })
    void shouldTokenizeSimpleKeyword(String pattern) throws ScanException {
        // Strip the leading '%' to obtain the keyword text
        String keyword = pattern.substring(1);
        List<Token> actual = new TokenStream(pattern).tokenize();
        List<Token> expected = new ArrayList<>();
        expected.add(Token.PERCENT_TOKEN);
        expected.add(new Token(Token.SIMPLE_KEYWORD, keyword));
        assertEquals(expected, actual);
    }

    /**
     * Right parenthesis token – a solitary ')' should be emitted as the
     * predefined RIGHT_PARENTHESIS_TOKEN.
     */
    @Test
    void shouldEmitRightParenthesisTokenAlone() throws ScanException {
        List<Token> actual = new TokenStream(")").tokenize();
        List<Token> expected = Collections.singletonList(Token.RIGHT_PARENTHESIS_TOKEN);
        assertEquals(expected, actual);
    }

    /**
     * Unexpected end while parsing a format modifier (e.g. "%-").
     */
    @Test
    void shouldThrowOnUnexpectedEndInFormatModifierState() {
        ScanException ex = assertThrows(ScanException.class, () -> new TokenStream("%-").tokenize(), "Pattern ending in a format modifier must raise ScanException");
        assertTrue(ex.getMessage().contains("Unexpected end of pattern"));
    }

    /**
     * Unexpected end while parsing an option block (e.g. "%d{").
     */
    @Test
    void shouldThrowOnUnexpectedEndInOptionState() {
        ScanException ex = assertThrows(ScanException.class, () -> new TokenStream("%d{").tokenize(), "Pattern ending inside an option block must raise ScanException");
        assertTrue(ex.getMessage().contains("Unexpected end of pattern"));
    }

    /**
     * Complete option processing – pattern "%d{HH:mm}" should produce a
     * COMPOSITE_KEYWORD token for 'd' followed by an OPTION token that
     * contains the single option string "HH:mm".
     */
    @Test
    void shouldParseOptionCorrectly() throws ScanException {
        IEscapeUtil escapeUtil = new AlmostAsIsEscapeUtil();
        List<Token> actual = new TokenStream("%d{HH:mm}", escapeUtil).tokenize();
        List<Token> expected = new ArrayList<>();
        expected.add(Token.PERCENT_TOKEN);
        expected.add(new Token(Token.COMPOSITE_KEYWORD, "d"));
        List<String> opt = new ArrayList<>();
        opt.add("HH:mm");
        expected.add(new Token(Token.OPTION, opt));
        assertEquals(expected, actual);
    }

    /**
     * Mixed literal and keyword sequence – verifies that a realistic pattern
     * containing several literals and keywords is tokenised correctly.
     */
    @Test
    void shouldTokenizeMixedLiteralAndKeywordSequence() throws ScanException {
        String pattern = "Start %level - %msg End";
        List<Token> actual = new TokenStream(pattern).tokenize();
        List<Token> expected = new ArrayList<>();
        expected.add(new Token(Token.LITERAL, "Start "));
        expected.add(Token.PERCENT_TOKEN);
        expected.add(new Token(Token.SIMPLE_KEYWORD, "level"));
        expected.add(new Token(Token.LITERAL, " - "));
        expected.add(Token.PERCENT_TOKEN);
        expected.add(new Token(Token.SIMPLE_KEYWORD, "msg"));
        expected.add(new Token(Token.LITERAL, " End"));
        assertEquals(expected, actual);
    }

    /**
     * Null pattern handling – constructing a {@link TokenStream} with a null
     * pattern and invoking {@code tokenize()} should result in a
     * {@link NullPointerException}.
     */
    @Test
    void shouldThrowWhenPatternIsNull() {
        TokenStream ts = new TokenStream(null);
        assertThrows(NullPointerException.class, ts::tokenize, "Calling tokenize() on a TokenStream with a null pattern must throw NPE");
    }
}