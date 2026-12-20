package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class TokenStreamTest {

    /** Helper that tokenizes a pattern using the default RegularEscapeUtil. */
    private List<Token> tokenize(String pattern) throws ScanException {
        TokenStream ts = new TokenStream(pattern);
        return ts.tokenize();
    }

    /** Helper that builds a token of a given type and optional value for comparison. */
    private Token token(int type, String value) {
        return value == null ? new Token(type) : new Token(type, value);
    }

    @Test
    public void testLiteralOnly() throws Exception {
        List<Token> tokens = tokenize("hello world");
        assertEquals(1, tokens.size());
        Token t = tokens.get(0);
        assertEquals(Token.LITERAL, t.getType());
        assertEquals("hello world", t.getValue());
    }

    @Test
    public void testSimpleKeywordAfterPercent() throws Exception {
        List<Token> tokens = tokenize("%msg");
        assertEquals(2, tokens.size());

        // first token is the percent sign
        assertEquals(Token.PERCENT_TOKEN, tokens.get(0).getType());

        // second token is the simple keyword "msg"
        Token kw = tokens.get(1);
        assertEquals(Token.SIMPLE_KEYWORD, kw.getType());
        assertEquals("msg", kw.getValue());
    }

    @Test
    public void testFormatModifierAndKeyword() throws Exception {
        // pattern contains a format modifier "-5" before the keyword "level"
        List<Token> tokens = tokenize("%-5level");
        assertEquals(3, tokens.size());

        // token 0 – percent sign
        assertEquals(Token.PERCENT_TOKEN, tokens.get(0).getType());

        // token 1 – format modifier "-5"
        Token fmt = tokens.get(1);
        assertEquals(Token.FORMAT_MODIFIER, fmt.getType());
        assertEquals("-5", fmt.getValue());

        // token 2 – simple keyword "level"
        Token kw = tokens.get(2);
        assertEquals(Token.SIMPLE_KEYWORD, kw.getType());
        assertEquals("level", kw.getValue());
    }

    @Test
    public void testCompositeKeyword() throws Exception {
        // composite keyword: %caller(…) – we only check that the parser creates a COMPOSITE_KEYWORD token
        List<Token> tokens = tokenize("%caller(");
        assertEquals(3, tokens.size());

        // % token
        assertEquals(Token.PERCENT_TOKEN, tokens.get(0).getType());

        // COMPOSITE_KEYWORD token (the '(' is consumed by the parser)
        Token comp = tokens.get(1);
        assertEquals(Token.COMPOSITE_KEYWORD, comp.getType());
        assertEquals("caller", comp.getValue());

        // The '(' itself does not generate a token; the next state is LITERAL_STATE.
        // The third token is the literal that follows the '(' – in this case an empty literal.
        Token lit = tokens.get(2);
        assertEquals(Token.LITERAL, lit.getType());
        assertEquals("", lit.getValue());
    }

    @Test
    public void testRightParenthesisToken() throws Exception {
        // pattern ends with a right parenthesis that should be turned into a token
        List<Token> tokens = tokenize("%msg)");
        assertEquals(3, tokens.size());

        assertEquals(Token.PERCENT_TOKEN, tokens.get(0).getType());

        Token kw = tokens.get(1);
        assertEquals(Token.SIMPLE_KEYWORD, kw.getType());
        assertEquals("msg", kw.getValue());

        Token rp = tokens.get(2);
        assertEquals(Token.RIGHT_PARENTHESIS_TOKEN, rp.getType());
        // RIGHT_PARENTHESIS_TOKEN has no value
        assertNull(rp.getValue());
    }

    @Test
    public void testEscapedPercentIsLiteral() throws Exception {
        // The backslash escapes the percent sign; the parser must treat it as a literal character.
        List<Token> tokens = tokenize("abc\\%def");
        assertEquals(1, tokens.size());
        Token t = tokens.get(0);
        assertEquals(Token.LITERAL, t.getType());
        assertEquals("abc%def", t.getValue());
    }

    @Test
    public void testEscapedLeftParenthesisIsLiteral() throws Exception {
        // Backslash before '(' should be emitted as a literal '('
        List<Token> tokens = tokenize("a\\(b");
        assertEquals(1, tokens.size());
        Token t = tokens.get(0);
        assertEquals(Token.LITERAL, t.getType());
        assertEquals("a(b", t.getValue());
    }

    @Test
    public void testEscapedCurlyLeftIsLiteral() throws Exception {
        // Backslash before '{' should be emitted as a literal '{'
        List<Token> tokens = tokenize("x\\{y");
        assertEquals(1, tokens.size());
        Token t = tokens.get(0);
        assertEquals(Token.LITERAL, t.getType());
        assertEquals("x{y", t.getValue());
    }

    @Test
    public void testUnexpectedEndAfterPercentThrows() {
        try {
            tokenize("%");
            fail("Expected ScanException due to unexpected end of pattern");
        } catch (ScanException e) {
            assertTrue(e.getMessage().contains("Unexpected end of pattern string"));
        } catch (Exception e) {
            fail("Expected ScanException, got: " + e);
        }
    }

    @Test
    public void testUnexpectedEndInOptionThrows() {
        try {
            // Starts an option but never closes it
            tokenize("%msg{");
            fail("Expected ScanException due to unexpected end while parsing option");
        } catch (ScanException e) {
            assertTrue(e.getMessage().contains("Unexpected end of pattern string"));
        } catch (Exception e) {
            fail("Expected ScanException, got: " + e);
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNullPatternThrows() {
        new TokenStream(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEmptyPatternThrows() {
        new TokenStream("");
    }

    @Test
    public void testOptionParsingProducesTokenWithOptions() throws Exception {
        // The exact type of the option token is not public, but we can verify that an extra token
        // appears after the simple keyword and that its type is not LITERAL, PERCENT, etc.
        List<Token> tokens = tokenize("%d{HH:mm:ss}");
        // Expected tokens:
        // 0 – PERCENT_TOKEN
        // 1 – SIMPLE_KEYWORD "d"
        // 2 – OPTION token (type unknown, but should be distinct)
        assertTrue(tokens.size() >= 3);
        assertEquals(Token.PERCENT_TOKEN, tokens.get(0).getType());
        Token kw = tokens.get(1);
        assertEquals(Token.SIMPLE_KEYWORD, kw.getType());
        assertEquals("d", kw.getValue());

        Token opt = tokens.get(2);
        // The option token should have a non‑null options list
        assertNotNull(opt.getOptionsList());
        // The first (and only) option should be the format string we supplied
        assertTrue(opt.getOptionsList().contains("HH:mm:ss"));
    }

    @Test
    public void testMixedLiteralAndTokens() throws Exception {
        // A realistic pattern that mixes literals, percent tokens, format modifiers and options.
        String pattern = "Start-%-5level-%msg{upper}%end";
        List<Token> tokens = tokenize(pattern);

        // Expected sequence:
        // LITERAL "Start-"
        // PERCENT_TOKEN
        // FORMAT_MODIFIER "-5"
        // SIMPLE_KEYWORD "level"
        // PERCENT_TOKEN
        // SIMPLE_KEYWORD "msg"
        // OPTION token with option "upper"
        // LITERAL "%end"

        assertEquals(8, tokens.size());

        Token t0 = tokens.get(0);
        assertEquals(Token.LITERAL, t0.getType());
        assertEquals("Start-", t0.getValue());

        assertEquals(Token.PERCENT_TOKEN, tokens.get(1).getType());

        Token fmt = tokens.get(2);
        assertEquals(Token.FORMAT_MODIFIER, fmt.getType());
        assertEquals("-5", fmt.getValue());

        Token kwLevel = tokens.get(3);
        assertEquals(Token.SIMPLE_KEYWORD, kwLevel.getType());
        assertEquals("level", kwLevel.getValue());

        assertEquals(Token.PERCENT_TOKEN, tokens.get(4).getType());

        Token kwMsg = tokens.get(5);
        assertEquals(Token.SIMPLE_KEYWORD, kwMsg.getType());
        assertEquals("msg", kwMsg.getValue());

        Token opt = tokens.get(6);
        assertNotNull(opt.getOptionsList());
        assertTrue(opt.getOptionsList().contains("upper"));

        Token t7 = tokens.get(7);
        assertEquals(Token.LITERAL, t7.getType());
        assertEquals("%end", t7.getValue());
    }
}
