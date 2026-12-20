package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class TokenStreamTest {

    // ----------------------------------------------------------------------
    // Constructor validation
    // ----------------------------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsNullPattern() {
        new TokenStream(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsEmptyPattern() {
        new TokenStream("");
    }

    // ----------------------------------------------------------------------
    // Simple literal handling
    // ----------------------------------------------------------------------
    @Test
    public void testLiteralOnly() throws ScanException {
        TokenStream ts = new TokenStream("plainText");
        List<Token> tokens = ts.tokenize();

        assertEquals(1, tokens.size());
        Token t = tokens.get(0);
        assertEquals(Token.LITERAL, t.getType());
        assertEquals("plainText", t.getValue());
    }

    // ----------------------------------------------------------------------
    // Percent token + simple keyword
    // ----------------------------------------------------------------------
    @Test
    public void testPercentFollowedBySimpleKeyword() throws ScanException {
        TokenStream ts = new TokenStream("%logger");
        List<Token> tokens = ts.tokenize();

        assertEquals(2, tokens.size());

        // first token is the percent token (static instance)
        assertSame(Token.PERCENT_TOKEN, tokens.get(0));

        // second token is a simple keyword with value "logger"
        Token kw = tokens.get(1);
        assertEquals(Token.SIMPLE_KEYWORD, kw.getType());
        assertEquals("logger", kw.getValue());
    }

    // ----------------------------------------------------------------------
    // Format modifier before a keyword
    // ----------------------------------------------------------------------
    @Test
    public void testFormatModifierWithKeyword() throws ScanException {
        TokenStream ts = new TokenStream("%5p");
        List<Token> tokens = ts.tokenize();

        assertEquals(3, tokens.size());

        // % token
        assertSame(Token.PERCENT_TOKEN, tokens.get(0));

        // format modifier token (value "5")
        Token fm = tokens.get(1);
        assertEquals(Token.FORMAT_MODIFIER, fm.getType());
        assertEquals("5", fm.getValue());

        // simple keyword token (value "p")
        Token kw = tokens.get(2);
        assertEquals(Token.SIMPLE_KEYWORD, kw.getType());
        assertEquals("p", kw.getValue());
    }

    // ----------------------------------------------------------------------
    // Composite keyword (keyword followed by '(')
    // ----------------------------------------------------------------------
    @Test
    public void testCompositeKeyword() throws ScanException {
        TokenStream ts = new TokenStream("%date(");
        List<Token> tokens = ts.tokenize();

        // Expected tokens: % token, COMPOSITE_KEYWORD token "date"
        assertEquals(2, tokens.size());

        assertSame(Token.PERCENT_TOKEN, tokens.get(0));

        Token comp = tokens.get(1);
        assertEquals(Token.COMPOSITE_KEYWORD, comp.getType());
        assertEquals("date", comp.getValue());
    }

    // ----------------------------------------------------------------------
    // Right parenthesis handling
    // ----------------------------------------------------------------------
    @Test
    public void testRightParenthesisToken() throws ScanException {
        TokenStream ts = new TokenStream("%msg)");
        List<Token> tokens = ts.tokenize();

        // Expected: % token, SIMPLE_KEYWORD "msg", RIGHT_PARENTHESIS token
        assertEquals(3, tokens.size());

        assertSame(Token.PERCENT_TOKEN, tokens.get(0));

        Token kw = tokens.get(1);
        assertEquals(Token.SIMPLE_KEYWORD, kw.getType());
        assertEquals("msg", kw.getValue());

        assertSame(Token.RIGHT_PARENTHESIS_TOKEN, tokens.get(2));
    }

    // ----------------------------------------------------------------------
    // Escape handling in literal state (e.g. "\%" should become a literal "%")
    // ----------------------------------------------------------------------
    @Test
    public void testEscapedPercentInLiteral() throws ScanException {
        // Pattern starts with a backslash (escape char) followed by percent
        TokenStream ts = new TokenStream("\\%");
        List<Token> tokens = ts.tokenize();

        assertEquals(1, tokens.size());
        Token t = tokens.get(0);
        assertEquals(Token.LITERAL, t.getType());
        assertEquals("%", t.getValue());
    }

    @Test
    public void testEscapedLeftParenthesisInLiteral() throws ScanException {
        // "\(" should be treated as a literal '('
        TokenStream ts = new TokenStream("\\(");
        List<Token> tokens = ts.tokenize();

        assertEquals(1, tokens.size());
        Token t = tokens.get(0);
        assertEquals(Token.LITERAL, t.getType());
        assertEquals("(", t.getValue());
    }

    @Test
    public void testEscapedCurlyLeftInLiteral() throws ScanException {
        // "\{" should be treated as a literal '{'
        TokenStream ts = new TokenStream("\\{");
        List<Token> tokens = ts.tokenize();

        assertEquals(1, tokens.size());
        Token t = tokens.get(0);
        assertEquals(Token.LITERAL, t.getType());
        assertEquals("{", t.getValue());
    }

    // ----------------------------------------------------------------------
    // Option parsing (keyword followed by '{...}')
    // ----------------------------------------------------------------------
    @Test
    public void testKeywordWithOption() throws ScanException {
        // Simple option: %replace{'a','b'}
        TokenStream ts = new TokenStream("%replace{'a','b'}");
        List<Token> tokens = ts.tokenize();

        // Expected sequence:
        // 1. % token
        // 2. SIMPLE_KEYWORD token "replace"
        // 3. OPTION token (type Token.OPTION) with the raw option string as its value
        assertEquals(3, tokens.size());

        assertSame(Token.PERCENT_TOKEN, tokens.get(0));

        Token kw = tokens.get(1);
        assertEquals(Token.SIMPLE_KEYWORD, kw.getType());
        assertEquals("replace", kw.getValue());

        Token opt = tokens.get(2);
        assertEquals(Token.OPTION, opt.getType());
        // The option string should be exactly what appears between the braces
        assertEquals("'a','b'", opt.getValue());
    }

    // ----------------------------------------------------------------------
    // Unexpected end of pattern – should raise ScanException
    // ----------------------------------------------------------------------
    @Test(expected = ScanException.class)
    public void testUnexpectedEndAfterPercent() throws ScanException {
        // Pattern ends right after a percent sign – format modifier state left hanging
        TokenStream ts = new TokenStream("%");
        ts.tokenize(); // should throw ScanException
    }

    @Test(expected = ScanException.class)
    public void testUnexpectedEndInOptionState() throws ScanException {
        // Starts an option but never closes the curly brace
        TokenStream ts = new TokenStream("%msg{");
        ts.tokenize(); // should throw ScanException
    }

    // ----------------------------------------------------------------------
    // Complex pattern combining many features
    // ----------------------------------------------------------------------
    @Test
    public void testComplexPattern() throws ScanException {
        // Pattern: literal "START", escaped "%", composite keyword date with option, literal "END"
        String pattern = "START\\% %date{'HH:mm'} END";
        TokenStream ts = new TokenStream(pattern);
        List<Token> tokens = ts.tokenize();

        // Expected token sequence:
        // 0: LITERAL "START% "   (the escaped % becomes a literal, followed by a space)
        // 1: % token
        // 2: COMPOSITE_KEYWORD "date"
        // 3: OPTION token with value "HH:mm"
        // 4: LITERAL " END"
        assertEquals(5, tokens.size());

        // Token 0 – literal
        Token t0 = tokens.get(0);
        assertEquals(Token.LITERAL, t0.getType());
        assertEquals("START% ", t0.getValue());

        // Token 1 – percent
        assertSame(Token.PERCENT_TOKEN, tokens.get(1));

        // Token 2 – composite keyword
        Token t2 = tokens.get(2);
        assertEquals(Token.COMPOSITE_KEYWORD, t2.getType());
        assertEquals("date", t2.getValue());

        // Token 3 – option
        Token t3 = tokens.get(3);
        assertEquals(Token.OPTION, t3.getType());
        assertEquals("HH:mm", t3.getValue());

        // Token 4 – trailing literal
        Token t4 = tokens.get(4);
        assertEquals(Token.LITERAL, t4.getType());
        assertEquals(" END", t4.getValue());
    }

    // ----------------------------------------------------------------------
    // Verify that the internal state transitions are correct when a
    // right parenthesis is followed by an escaped character.
    // ----------------------------------------------------------------------
    @Test
    public void testRightParenthesisFollowedByEscapedChar() throws ScanException {
        // Pattern: %msg)\%  – after closing parenthesis we escape a percent
        TokenStream ts = new TokenStream("%msg)\\%");
        List<Token> tokens = ts.tokenize();

        // Expected: % token, SIMPLE_KEYWORD "msg", RIGHT_PARENTHESIS token,
        //           LITERAL token containing "%"
        assertEquals(4, tokens.size());

        assertSame(Token.PERCENT_TOKEN, tokens.get(0));

        Token kw = tokens.get(1);
        assertEquals(Token.SIMPLE_KEYWORD, kw.getType());
        assertEquals("msg", kw.getValue());

        assertSame(Token.RIGHT_PARENTHESIS_TOKEN, tokens.get(2));

        Token lit = tokens.get(3);
        assertEquals(Token.LITERAL, lit.getType());
        assertEquals("%", lit.getValue());
    }

    // ----------------------------------------------------------------------
    // Verify that option escaping uses the RestrictedEscapeUtil (cannot be
    // directly observed, but we can ensure that a backslash inside an option
    // is retained as a literal backslash).
    // ----------------------------------------------------------------------
    @Test
    public void testOptionWithEscapedBackslash() throws ScanException {
        // Pattern: %replace{'a\\b','c'}  – the option contains an escaped backslash
        TokenStream ts = new TokenStream("%replace{'a\\\\b','c'}");
        List<Token> tokens = ts.tokenize();

        // Expected tokens: % , SIMPLE_KEYWORD "replace", OPTION with value "a\\b','c"
        assertEquals(3, tokens.size());

        assertSame(Token.PERCENT_TOKEN, tokens.get(0));

        Token kw = tokens.get(1);
        assertEquals(Token.SIMPLE_KEYWORD, kw.getType());
        assertEquals("replace", kw.getValue());

        Token opt = tokens.get(2);
        assertEquals(Token.OPTION, opt.getType());
        // The escaped backslash should survive the parsing
        assertEquals("a\\\\b','c", opt.getValue());
    }
}
