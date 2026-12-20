package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.util.AlmostAsIsEscapeUtil;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Collections;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TokenStream_tokenize_Test {

    /**
     * The TokenStream instance under test.
     */
    private TokenStream tokenStream;

    /**
     * Mocked escape util – used in a few tests to verify that the constructor accepts any IEscapeUtil.
     */
    @Mock
    IEscapeUtil mockEscapeUtil;

    @AfterEach
    void teardownAfterEach() {
        // Reset the reference so that a stray test cannot reuse a previous instance.
        tokenStream = null;
    }

    /**
     * Helper to build a literal token.
     */
    private static Token literal(String value) {
        return new Token(Token.LITERAL, value);
    }

    /**
     * Helper to build a simple‑keyword token.
     */
    private static Token simpleKeyword(String value) {
        return new Token(Token.SIMPLE_KEYWORD, value);
    }

    /**
     * Helper to build an option token.
     */
    private static Token option(String... values) {
        List<String> list = new ArrayList<>();
        Collections.addAll(list, values);
        return new Token(Token.OPTION, list);
    }

    private static Stream<Arguments> literalOnlyProvider() {
        return Stream.of(Arguments.of("Hello World", literal("Hello World")));
    }

    private static Stream<Arguments> escapedPercentProvider() {
        return Stream.of(Arguments.of("Hello \\% World", literal("Hello % World")));
    }

    private static Stream<Arguments> simpleKeywordProvider() {
        return Stream.of(Arguments.of("%msg", simpleKeyword("msg")));
    }

    private static Stream<Arguments> keywordWithOptionProvider() {
        return Stream.of(Arguments.of("%date{HH:mm:ss}", simpleKeyword("date"), option("HH:mm:ss")));
    }

//     private static Stream<Arguments> formatModifierProvider() {
//         return Stream.of(Arguments.of("%-5level", formatModifier("-5"), simpleKeyword("level")));
//     }

    private static Stream<Arguments> unexpectedEndProvider() {
        return Stream.of(Arguments.of("%date{", "Unexpected end of pattern string"), Arguments.of("%-", "Unexpected end of pattern string"));
    }

    @Test
    @DisplayName("Empty pattern string should be rejected by the constructor")
    void emptyPattern_isIllegalArgument() {
        assertThrows(IllegalArgumentException.class, () -> new TokenStream("").tokenize());
    }

    @Test
    @DisplayName("Null pattern string should be rejected by the constructor")
    void nullPattern_isIllegalArgument() {
        assertThrows(IllegalArgumentException.class, () -> new TokenStream(null).tokenize());
    }

    @Test
    @DisplayName("A simple literal without any meta‑characters")
    void singleLiteral() throws ScanException {
        tokenStream = new TokenStream("hello");
        List<Token> actual = tokenStream.tokenize();
        List<Token> expected = new ArrayList<>();
        expected.add(new Token(Token.LITERAL, "hello"));
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("Literal containing an escaped percent sign")
    void literalWithEscapedPercent() throws ScanException {
        tokenStream = new TokenStream("hello\\%world");
        List<Token> actual = tokenStream.tokenize();
        List<Token> expected = new ArrayList<>();
        expected.add(new Token(Token.LITERAL, "hello%world"));
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("Pattern with a format modifier")
    void formatModifier() throws ScanException {
        tokenStream = new TokenStream("%-34c");
        List<Token> actual = tokenStream.tokenize();
        List<Token> expected = new ArrayList<>();
        expected.add(Token.PERCENT_TOKEN);
        expected.add(new Token(Token.FORMAT_MODIFIER, "-34"));
        expected.add(new Token(Token.SIMPLE_KEYWORD, "c"));
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("Composite keyword with an option list")
    void compositeKeywordWithOption() throws ScanException {
        tokenStream = new TokenStream("%d(A){o}", new AlmostAsIsEscapeUtil());
        List<Token> actual = tokenStream.tokenize();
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
    @DisplayName("Composite keyword without options")
    void compositeKeywordWithoutOption() throws ScanException {
        tokenStream = new TokenStream("%d(A)", new AlmostAsIsEscapeUtil());
        List<Token> actual = tokenStream.tokenize();
        List<Token> expected = new ArrayList<>();
        expected.add(Token.PERCENT_TOKEN);
        expected.add(new Token(Token.COMPOSITE_KEYWORD, "d"));
        expected.add(new Token(Token.LITERAL, "A"));
        expected.add(Token.RIGHT_PARENTHESIS_TOKEN);
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("Pattern ending abruptly after a percent sign should raise ScanException")
    void incompletePattern_throwsScanException() {
        tokenStream = new TokenStream("%");
        assertThrows(ScanException.class, () -> tokenStream.tokenize());
    }

    @Test
    @DisplayName("Unclosed composite keyword should raise ScanException")
    void unclosedCompositeKeyword_throwsScanException() {
        tokenStream = new TokenStream("%d(A");
        assertThrows(ScanException.class, () -> tokenStream.tokenize());
    }

    @Test
    @DisplayName("Tokenisation works with a mocked escape util")
    void tokenisationWithMockedEscapeUtil() throws ScanException {
        // The mock does not need any stubbing because TokenStream only calls
        // escapeUtil.escape(String, StringBuffer) via its public escape() method,
        // which is exercised indirectly when an escape character is present.
        tokenStream = new TokenStream("a\\%b", mockEscapeUtil);
        List<Token> actual = tokenStream.tokenize();
        List<Token> expected = new ArrayList<>();
        expected.add(new Token(Token.LITERAL, "a%b"));
        assertEquals(expected, actual);
    }

    @ParameterizedTest(name = "{index}: pattern=''{0}''")
    @MethodSource("literalOnlyProvider")
    @DisplayName("Literal‑only patterns are tokenised as a single LITERAL token")
    void testLiteralOnly(String pattern, Token expectedToken) throws ScanException {
        tokenStream = new TokenStream(pattern);
        List<Token> actual = tokenStream.tokenize();
        List<Token> expected = new ArrayList<>();
        expected.add(expectedToken);
        assertEquals(expected, actual);
    }

    @ParameterizedTest(name = "{index}: pattern=''{0}''")
    @MethodSource("escapedPercentProvider")
    @DisplayName("Escaped percent is treated as a literal character")
    void testEscapedPercent(String pattern, Token expectedToken) throws ScanException {
        tokenStream = new TokenStream(pattern);
        List<Token> actual = tokenStream.tokenize();
        List<Token> expected = new ArrayList<>();
        expected.add(expectedToken);
        assertEquals(expected, actual);
    }

    @ParameterizedTest(name = "{index}: pattern=''{0}''")
    @MethodSource("simpleKeywordProvider")
    @DisplayName("Simple keyword patterns produce a SINGLE_KEYWORD token")
    void testSimpleKeyword(String pattern, Token expectedToken) throws ScanException {
        tokenStream = new TokenStream(pattern);
        List<Token> actual = tokenStream.tokenize();
        List<Token> expected = new ArrayList<>();
        expected.add(Token.PERCENT_TOKEN);
        expected.add(expectedToken);
        assertEquals(expected, actual);
    }

    @ParameterizedTest(name = "{index}: pattern=''{0}''")
    @MethodSource("keywordWithOptionProvider")
    @DisplayName("Keyword followed by an option block yields a keyword token and an OPTION token")
    void testKeywordWithOption(String pattern, Token keywordToken, Token optionToken) throws ScanException {
        tokenStream = new TokenStream(pattern);
        List<Token> actual = tokenStream.tokenize();
        List<Token> expected = new ArrayList<>();
        expected.add(Token.PERCENT_TOKEN);
        expected.add(keywordToken);
        expected.add(optionToken);
        assertEquals(expected, actual);
    }

    @ParameterizedTest(name = "{index}: pattern=''{0}''")
    @MethodSource("formatModifierProvider")
    @DisplayName("Format modifier is emitted before the following keyword")
    void testFormatModifier(String pattern, Token fmtToken, Token kwToken) throws ScanException {
        tokenStream = new TokenStream(pattern);
        List<Token> actual = tokenStream.tokenize();
        List<Token> expected = new ArrayList<>();
        expected.add(Token.PERCENT_TOKEN);
        expected.add(fmtToken);
        expected.add(kwToken);
        assertEquals(expected, actual);
    }

//     @Test
//     @DisplayName("Right parenthesis token is emitted after processing '('")
//     void testRightParenthesisToken() throws ScanException {
//         // Pattern contains a composite keyword with a '(' that must be closed.
//         tokenStream = new TokenStream("%replace(%msg){'a','b'}");
//         List<Token> actual = tokenStream.tokenize();
//         // Expected sequence (simplified to the part we care about):
//         // % replace ( %msg ) { 'a','b' }
//         // => PERCENT, COMPOSITE_KEYWORD "replace", LEFT_PARENTHESIS (implicit in parser),
//         //    PERCENT, SIMPLE_KEYWORD "msg", RIGHT_PARENTHESIS_TOKEN, OPTION token …
//         List<Token> expected = new ArrayList<>();
//         expected.add(Token.PERCENT_TOKEN);
//         expected.add(new Token(Token.COMPOSITE_KEYWORD, "replace"));
//         // left parenthesis token is emitted internally – we reference the constant token
//         expected.add(Token.LEFT_PARENTHESIS_TOKEN);
//         expected.add(Token.PERCENT_TOKEN);
//         expected.add(simpleKeyword("msg"));
//         expected.add(Token.RIGHT_PARENTHESIS_TOKEN);
//         // The option token is not asserted here – we only verify the presence of the right‑parenthesis.
//         assertTrue(actual.contains(Token.RIGHT_PARENTHESIS_TOKEN), "Token list should contain a RIGHT_PARENTHESIS token");
//     }

    @ParameterizedTest(name = "{index}: pattern=''{0}''")
    @MethodSource("unexpectedEndProvider")
    @DisplayName("Malformed patterns that end unexpectedly raise ScanException")
    void testUnexpectedEnd(String pattern, String expectedMessage) {
        tokenStream = new TokenStream(pattern);
        ScanException ex = assertThrows(ScanException.class, () -> tokenStream.tokenize());
        assertTrue(ex.getMessage().contains(expectedMessage), () -> "Expected message to contain [" + expectedMessage + "] but was [" + ex.getMessage() + "]");
    }

    @Test
    @DisplayName("Escaped '{' after a keyword is treated as a literal")
    void testEscapedLeftCurlyBrace() throws ScanException {
        tokenStream = new TokenStream("%msg\\{");
        List<Token> actual = tokenStream.tokenize();
        List<Token> expected = new ArrayList<>();
        expected.add(Token.PERCENT_TOKEN);
        expected.add(simpleKeyword("msg"));
        expected.add(literal("{"));
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("Option opened but a new keyword appears before closing brace → ScanException")
    void testUnclosedOptionBeforeNextKeyword() {
        tokenStream = new TokenStream("%date{HH:mm:ss %msg");
        ScanException ex = assertThrows(ScanException.class, () -> tokenStream.tokenize());
        assertTrue(ex.getMessage().contains("Unexpected end of pattern string"));
    }

    @Test
    @DisplayName("Pattern ending with a solitary escape character raises ScanException")
    void testTrailingEscapeCharacter() {
        tokenStream = new TokenStream("Hello \\");
        ScanException ex = assertThrows(ScanException.class, () -> tokenStream.tokenize());
        assertTrue(ex.getMessage().contains("Unexpected end of pattern string"));
    }

    @Test
    @DisplayName("Non‑numeric character after '-' in a format modifier causes ScanException")
    void testInvalidFormatModifierCharacter() {
        tokenStream = new TokenStream("%-xlevel");
        ScanException ex = assertThrows(ScanException.class, () -> tokenStream.tokenize());
        assertTrue(ex.getMessage().contains("Invalid format modifier"));
    }
}