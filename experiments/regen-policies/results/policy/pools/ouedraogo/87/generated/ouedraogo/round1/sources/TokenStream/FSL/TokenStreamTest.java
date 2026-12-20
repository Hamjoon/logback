package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class TokenStreamTest {

    /** Helper to find a token of a given type in the list. */
    private Token findToken(List<Token> list, int type) {
        for (Token t : list) {
            if (t.getType() == type) {
                return t;
            }
        }
        return null;
    }

    @Test
    public void literalOnly() throws Exception {
        TokenStream ts = new TokenStream("plainText");
        List<Token> tokens = ts.tokenize();

        assertEquals(1, tokens.size());
        Token t = tokens.get(0);
        assertEquals(Token.LITERAL, t.getType());
        assertEquals("plainText", t.getValue());
    }

    @Test
    public void escapedPercentInLiteral() throws Exception {
        // pattern: a\%b   -> literal "a%b"
        TokenStream ts = new TokenStream("a\\%b");
        List<Token> tokens = ts.tokenize();

        assertEquals(1, tokens.size());
        Token t = tokens.get(0);
        assertEquals(Token.LITERAL, t.getType());
        assertEquals("a%b", t.getValue());
    }

    @Test
    public void simpleKeywordAfterPercent() throws Exception {
        TokenStream ts = new TokenStream("%msg");
        List<Token> tokens = ts.tokenize();

        // Expected: PERCENT token, SIMPLE_KEYWORD token "msg"
        assertEquals(2, tokens.size());

        Token percent = tokens.get(0);
        assertSame(Token.PERCENT_TOKEN, percent);

        Token keyword = tokens.get(1);
        assertEquals(Token.SIMPLE_KEYWORD, keyword.getType());
        assertEquals("msg", keyword.getValue());
    }

    @Test
    public void formatModifierAndKeyword() throws Exception {
        // pattern: %-5msg  -> format modifier "-5", then keyword "msg"
        TokenStream ts = new TokenStream("%-5msg");
        List<Token> tokens = ts.tokenize();

        assertEquals(3, tokens.size());

        // token[0] = PERCENT
        assertSame(Token.PERCENT_TOKEN, tokens.get(0));

        // token[1] = FORMAT_MODIFIER "-5"
        Token fmt = tokens.get(1);
        assertEquals(Token.FORMAT_MODIFIER, fmt.getType());
        assertEquals("-5", fmt.getValue());

        // token[2] = SIMPLE_KEYWORD "msg"
        Token kw = tokens.get(2);
        assertEquals(Token.SIMPLE_KEYWORD, kw.getType());
        assertEquals("msg", kw.getValue());
    }

    @Test
    public void compositeKeywordWithParenthesis() throws Exception {
        // pattern: %caller(  -> composite keyword "caller" followed by '(' which becomes a literal
        TokenStream ts = new TokenStream("%caller(");
        List<Token> tokens = ts.tokenize();

        // Expected: PERCENT, COMPOSITE_KEYWORD "caller", LITERAL "("
        assertEquals(3, tokens.size());

        assertSame(Token.PERCENT_TOKEN, tokens.get(0));

        Token comp = tokens.get(1);
        assertEquals(Token.COMPOSITE_KEYWORD, comp.getType());
        assertEquals("caller", comp.getValue());

        Token lit = tokens.get(2);
        assertEquals(Token.LITERAL, lit.getType());
        assertEquals("(", lit.getValue());
    }

    @Test
    public void simpleKeywordWithOption() throws Exception {
        // pattern: %msg{opt1,opt2}
        TokenStream ts = new TokenStream("%msg{opt1,opt2}");
        List<Token> tokens = ts.tokenize();

        // Expected: PERCENT, SIMPLE_KEYWORD "msg" with options, no extra literal
        assertEquals(2, tokens.size());

        assertSame(Token.PERCENT_TOKEN, tokens.get(0));

        Token kw = tokens.get(1);
        assertEquals(Token.SIMPLE_KEYWORD, kw.getType());
        assertEquals("msg", kw.getValue());

        // options list should contain the two options
        List<String> opts = kw.getOptionsList();
        assertNotNull(opts);
        assertEquals(2, opts.size());
        assertEquals("opt1", opts.get(0));
        assertEquals("opt2", opts.get(1));
    }

    @Test
    public void optionWithEscapedCurly() throws Exception {
        // pattern: %msg{\\{escaped\\}}
        // The option string after processing should be "{escaped}"
        TokenStream ts = new TokenStream("%msg{\\{escaped\\}}");
        List<Token> tokens = ts.tokenize();

        assertEquals(2, tokens.size());
        Token kw = tokens.get(1);
        assertEquals(Token.SIMPLE_KEYWORD, kw.getType());
        List<String> opts = kw.getOptionsList();
        assertNotNull(opts);
        assertEquals(1, opts.size());
        assertEquals("{escaped}", opts.get(0));
    }

    @Test
    public void rightParenthesisTokenAndFollowingLiteral() throws Exception {
        // pattern: %msg)extra
        TokenStream ts = new TokenStream("%msg)extra");
        List<Token> tokens = ts.tokenize();

        // Expected: PERCENT, SIMPLE_KEYWORD "msg", RIGHT_PARENTHESIS_TOKEN, LITERAL "extra"
        assertEquals(4, tokens.size());

        assertSame(Token.PERCENT_TOKEN, tokens.get(0));

        Token kw = tokens.get(1);
        assertEquals(Token.SIMPLE_KEYWORD, kw.getType());
        assertEquals("msg", kw.getValue());

        Token rp = tokens.get(2);
        assertSame(Token.RIGHT_PARENTHESIS_TOKEN, rp);

        Token lit = tokens.get(3);
        assertEquals(Token.LITERAL, lit.getType());
        assertEquals("extra", lit.getValue());
    }

    @Test
    public void escapedRightParenthesisDoesNotCreateToken() throws Exception {
        // pattern: %msg\)literal
        TokenStream ts = new TokenStream("%msg\\)literal");
        List<Token> tokens = ts.tokenize();

        // Expected: PERCENT, SIMPLE_KEYWORD "msg)literal"
        assertEquals(2, tokens.size());

        assertSame(Token.PERCENT_TOKEN, tokens.get(0));

        Token kw = tokens.get(1);
        assertEquals(Token.SIMPLE_KEYWORD, kw.getType());
        assertEquals("msg)literal", kw.getValue());
    }

    @Test(expected = ScanException.class)
    public void unexpectedEndThrowsException() throws Exception {
        // pattern ends with a single percent – format modifier state left open
        TokenStream ts = new TokenStream("%");
        ts.tokenize(); // should throw ScanException
    }

    @Test
    public void escapeMethodDirectlyViaPattern() throws Exception {
        // Use a pattern that forces the escape() method to be called with a custom escape set
        // e.g., "%(\\%)" – after '(' the escape logic for "%()" is exercised
        TokenStream ts = new TokenStream("%(\\%)");
        List<Token> tokens = ts.tokenize();

        // Expected token sequence:
        // PERCENT, FORMAT_MODIFIER "(" (because '(' after '%' starts a format modifier),
        // LITERAL ")" (the escaped ')' becomes a literal)
        assertEquals(3, tokens.size());

        assertSame(Token.PERCENT_TOKEN, tokens.get(0));

        Token fmt = tokens.get(1);
        assertEquals(Token.FORMAT_MODIFIER, fmt.getType());
        assertEquals("(", fmt.getValue());

        Token lit = tokens.get(2);
        assertEquals(Token.LITERAL, lit.getType());
        assertEquals(")", lit.getValue());
    }
}
