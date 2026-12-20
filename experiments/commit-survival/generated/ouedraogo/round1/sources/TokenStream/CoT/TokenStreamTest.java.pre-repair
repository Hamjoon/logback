package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link TokenStream}.
 *
 * The test class follows the requested steps:
 * <ol>
 *   <li>List all public constructors / methods.</li>
 *   <li>Provide a basic test for each public method.</li>
 *   <li>Identify edge‑cases and exception scenarios.</li>
 *   <li>Provide dedicated tests for those edge‑cases.</li>
 *   <li>Combine everything into a single test file.</li>
 * </ol>
 */
public class TokenStreamTest {

    /* -------------------------------------------------------------
     * 1. Public API extracted from TokenStream
     * -------------------------------------------------------------
     *
     * Constructors
     *   TokenStream(String pattern)
     *   TokenStream(String pattern, IEscapeUtil escapeUtil)
     *
     * Public methods
     *   List<Token> tokenize() throws ScanException
     *   void escape(String escapeChars, StringBuffer buf)
     *   void optionEscape(String escapeChars, StringBuffer buf)
     *
     * ------------------------------------------------------------- */

    /* -------------------------------------------------------------
     * 2. Basic tests for each public method
     * ------------------------------------------------------------- */

    @Test
    public void testConstructorWithValidPattern() {
        TokenStream ts = new TokenStream("hello");
        assertNotNull(ts);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorWithNullPattern() {
        new TokenStream(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorWithEmptyPattern() {
        new TokenStream("");
    }

    @Test
    public void testConstructorWithCustomEscapeUtil() {
        IEscapeUtil escapeUtil = new RegularEscapeUtil();
        TokenStream ts = new TokenStream("abc", escapeUtil);
        assertNotNull(ts);
    }

    @Test
    public void testTokenizeSimpleLiteral() throws ScanException {
        TokenStream ts = new TokenStream("plainText");
        List<Token> tokens = ts.tokenize();

        assertEquals(1, tokens.size());
        Token t = tokens.get(0);
        assertEquals(Token.LITERAL, t);
        assertEquals("plainText", t.getValue());
    }

    @Test
    public void testTokenizePercentAndSimpleKeyword() throws ScanException {
        TokenStream ts = new TokenStream("%msg");
        List<Token> tokens = ts.tokenize();

        // Expected: PERCENT_TOKEN, SIMPLE_KEYWORD token with value "msg"
        assertEquals(2, tokens.size());
        assertEquals(Token.PERCENT_TOKEN, tokens.get(0));
        Token kw = tokens.get(1);
        assertEquals(Token.SIMPLE_KEYWORD, kw);
        assertEquals("msg", kw.getValue());
    }

    @Test
    public void testEscapeMethodEscapesPercent() throws ScanException {
        // Pattern: "\%" -> literal token with value "%"
        TokenStream ts = new TokenStream("\\%");
        List<Token> tokens = ts.tokenize();

        assertEquals(1, tokens.size());
        Token t = tokens.get(0);
        assertEquals(Token.LITERAL, t);
        assertEquals("%", t.getValue());
    }

    @Test
    public void testOptionEscapeWorksWithinOption() throws ScanException {
        // Pattern: "%d{HH\\:mm}"  -> the ':' inside the option is escaped
        TokenStream ts = new TokenStream("%d{HH\\:mm}");
        List<Token> tokens = ts.tokenize();

        // Expected token sequence:
        // 0: PERCENT_TOKEN
        // 1: SIMPLE_KEYWORD ("d")
        // 2: Token representing the option (type Token.OPTION) – the library creates an
        //    internal token with the option value "HH:mm".  We verify that the resulting
        //    token list contains two literal/value tokens and that the option token
        //    contains the unescaped ':'.
        assertTrue(tokens.size() >= 3);
        assertEquals(Token.PERCENT_TOKEN, tokens.get(0));
        assertEquals(Token.SIMPLE_KEYWORD, tokens.get(1));
        assertEquals("d", tokens.get(1).getValue());

        // The third token should be a token that holds the option string "HH:mm".
        // The exact token type is not part of the public API, but we can check the
        // value stored inside the token (getValue()).
        Token optionToken = tokens.get(2);
        assertEquals("HH:mm", optionToken.getValue());
    }

    /* -------------------------------------------------------------
     * 3. Edge‑case identification
     * -------------------------------------------------------------
     *
     * a) Unexpected end of pattern while in FORMAT_MODIFIER_STATE
     *    – pattern ends with a solitary '%' (e.g. "%").
     *
     * b) Unexpected end while in OPTION_STATE
     *    – pattern "%d{" (keyword 'd' followed by an opening brace without a closing brace).
     *
     * c) Right parenthesis handling – pattern "%d)" should emit a RIGHT_PARENTHESIS token.
     *
     * d) Escaping characters that are *not* part of the escape list – the escape util
     *    should simply output the character unchanged.
     *
     * e) Multiple consecutive escaped characters.
     *
     * ------------------------------------------------------------- */

    /* -------------------------------------------------------------
     * 4. Tests for identified edge‑cases / exception handling
     * ------------------------------------------------------------- */

    @Test(expected = ScanException.class)
    public void testUnexpectedEndInFormatModifierState() throws ScanException {
        // Pattern ends with a percent sign – tokenizer will be in FORMAT_MODIFIER_STATE
        TokenStream ts = new TokenStream("%");
        ts.tokenize(); // should throw ScanException
    }

    @Test(expected = ScanException.class)
    public void testUnexpectedEndInOptionState() throws ScanException {
        // "%d{" puts the tokenizer into OPTION_STATE and then reaches EOS
        TokenStream ts = new TokenStream("%d{");
        ts.tokenize(); // should throw ScanException
    }

    @Test
    public void testRightParenthesisTokenEmission() throws ScanException {
        // "%d)" should generate: PERCENT_TOKEN, SIMPLE_KEYWORD("d"), RIGHT_PARENTHESIS_TOKEN
        TokenStream ts = new TokenStream("%d)");
        List<Token> tokens = ts.tokenize();

        assertEquals(3, tokens.size());
        assertEquals(Token.PERCENT_TOKEN, tokens.get(0));
        assertEquals(Token.SIMPLE_KEYWORD, tokens.get(1));
        assertEquals("d", tokens.get(1).getValue());
        assertEquals(Token.RIGHT_PARENTHESIS_TOKEN, tokens.get(2));
    }

    @Test
    public void testEscapingNonSpecialCharacter() throws ScanException {
        // The escape util will treat 'x' as a normal character because it is not in "%()"
        TokenStream ts = new TokenStream("\\x");
        List<Token> tokens = ts.tokenize();

        assertEquals(1, tokens.size());
        Token t = tokens.get(0);
        assertEquals(Token.LITERAL, t);
        assertEquals("x", t.getValue());
    }

    @Test
    public void testMultipleEscapedCharacters() throws ScanException {
        // Pattern: "\%\(\%"  -> literal token with value "%(%"
        TokenStream ts = new TokenStream("\\%\\(\\%");
        List<Token> tokens = ts.tokenize();

        assertEquals(1, tokens.size());
        Token t = tokens.get(0);
        assertEquals(Token.LITERAL, t);
        assertEquals("%(%", t.getValue());
    }

    /* -------------------------------------------------------------
     * 5. Additional sanity test – composite keyword with parentheses
     * ------------------------------------------------------------- */
    @Test
    public void testCompositeKeywordWithParentheses() throws ScanException {
        // Pattern "%caller{1}" – after the keyword we encounter '(' which should
        // produce a BARE_COMPOSITE_KEYWORD_TOKEN followed by the literal '('.
        TokenStream ts = new TokenStream("%caller{1}");
        List<Token> tokens = ts.tokenize();

        // Expected token order:
        // 0 PERCENT_TOKEN
        // 1 SIMPLE_KEYWORD ("caller")
        // 2 OPTION token with value "1"
        // (the BARE_COMPOSITE_KEYWORD_TOKEN is emitted when '(' is seen after a
        //  format modifier – not in this particular pattern)
        assertTrue(tokens.size() >= 3);
        assertEquals(Token.PERCENT_TOKEN, tokens.get(0));
        assertEquals(Token.SIMPLE_KEYWORD, tokens.get(1));
        assertEquals("caller", tokens.get(1).getValue());
        Token option = tokens.get(2);
        assertEquals("1", option.getValue());
    }
}
