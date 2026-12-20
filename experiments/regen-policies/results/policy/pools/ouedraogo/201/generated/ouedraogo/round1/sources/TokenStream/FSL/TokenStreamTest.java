package ch.qos.logback.core.pattern.parser;
import ch.qos.logback.core.pattern.util.RestrictedEscapeUtil;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class TokenStreamTest {

    /* --------------------------------------------------------------------- */
    /*  Constructor validation                                               */
    /* --------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void constructorRejectsNullPattern() {
        new TokenStream(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorRejectsEmptyPattern() {
        new TokenStream("");
    }

    /* --------------------------------------------------------------------- */
    /*  Simple literal handling                                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void literalOnlyProducesSingleLiteralToken() throws ScanException {
        TokenStream ts = new TokenStream("plainText");
        List<Token> tokens = ts.tokenize();

        assertEquals(1, tokens.size());
        Token t = tokens.get(0);
        assertEquals(Token.LITERAL, t.getType());
        assertEquals("plainText", t.getValue());
    }

    @Test
    public void escapedPercentIsTreatedAsLiteral() throws ScanException {
        TokenStream ts = new TokenStream("a\\%b");
        List<Token> tokens = ts.tokenize();

        assertEquals(1, tokens.size());
        Token t = tokens.get(0);
        assertEquals(Token.LITERAL, t.getType());
        assertEquals("a%b", t.getValue());
    }

    @Test
    public void escapedParenthesisIsTreatedAsLiteral() throws ScanException {
        TokenStream ts = new TokenStream("pre\\)post");
        List<Token> tokens = ts.tokenize();

        assertEquals(1, tokens.size());
        Token t = tokens.get(0);
        assertEquals(Token.LITERAL, t.getType());
        assertEquals("pre)post", t.getValue());
    }

    /* --------------------------------------------------------------------- */
    /*  Percent handling – simple keyword                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void percentFollowedBySimpleKeyword() throws ScanException {
        TokenStream ts = new TokenStream("%msg");
        List<Token> tokens = ts.tokenize();

        assertEquals(2, tokens.size());

        // first token is the percent token
        Token percent = tokens.get(0);
        assertEquals(Token.PERCENT_TOKEN.getType(), percent.getType());

        // second token is a SIMPLE_KEYWORD with value "msg"
        Token keyword = tokens.get(1);
        assertEquals(Token.SIMPLE_KEYWORD, keyword.getType());
        assertEquals("msg", keyword.getValue());
    }

    @Test
    public void percentWithFormatModifierAndKeyword() throws ScanException {
        TokenStream ts = new TokenStream("%-5msg");
        List<Token> tokens = ts.tokenize();

        assertEquals(3, tokens.size());

        // token 0 – percent
        assertEquals(Token.PERCENT_TOKEN.getType(), tokens.get(0).getType());

        // token 1 – format modifier "-5"
        Token fmt = tokens.get(1);
        assertEquals(Token.FORMAT_MODIFIER, fmt.getType());
        assertEquals("-5", fmt.getValue());

        // token 2 – simple keyword "msg"
        Token kw = tokens.get(2);
        assertEquals(Token.SIMPLE_KEYWORD, kw.getType());
        assertEquals("msg", kw.getValue());
    }

    @Test
    public void percentFollowedByCompositeKeyword() throws ScanException {
        TokenStream ts = new TokenStream("%date(ISO8601)");
        List<Token> tokens = ts.tokenize();

        // Expected sequence:
        // 0 – percent token
        // 1 – composite keyword token (type Token.COMPOSITE_KEYWORD)
        // 2 – literal token containing the option "ISO8601"
        // 3 – right parenthesis token
        assertEquals(4, tokens.size());

        assertEquals(Token.PERCENT_TOKEN.getType(), tokens.get(0).getType());

        Token composite = tokens.get(1);
        assertEquals(Token.COMPOSITE_KEYWORD, composite.getType());
        // the value of a composite keyword token is the keyword name ("date")
        assertEquals("date", composite.getValue());

        Token literalOption = tokens.get(2);
        assertEquals(Token.LITERAL, literalOption.getType());
        assertEquals("ISO8601", literalOption.getValue());

        Token rparen = tokens.get(3);
        assertEquals(Token.RIGHT_PARENTHESIS_TOKEN.getType(), rparen.getType());
    }

    /* --------------------------------------------------------------------- */
    /*  Right parenthesis handling                                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void literalFollowedByRightParenthesis() throws ScanException {
        TokenStream ts = new TokenStream("abc)");
        List<Token> tokens = ts.tokenize();

        assertEquals(2, tokens.size());

        Token lit = tokens.get(0);
        assertEquals(Token.LITERAL, lit.getType());
        assertEquals("abc", lit.getValue());

        Token rparen = tokens.get(1);
        assertEquals(Token.RIGHT_PARENTHESIS_TOKEN.getType(), rparen.getType());
    }

    @Test
    public void escapedRightParenthesisIsLiteral() throws ScanException {
        TokenStream ts = new TokenStream("abc\\)");
        List<Token> tokens = ts.tokenize();

        assertEquals(1, tokens.size());
        Token lit = tokens.get(0);
        assertEquals(Token.LITERAL, lit.getType());
        assertEquals("abc)", lit.getValue());
    }

    /* --------------------------------------------------------------------- */
    /*  Keyword state escape handling                                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void escapeInKeywordStateIsHandledAsLiteral() throws ScanException {
        // pattern: %msg\%extra
        TokenStream ts = new TokenStream("%msg\\%extra");
        List<Token> tokens = ts.tokenize();

        // Expected:
        // 0 – percent token
        // 1 – simple keyword "msg"
        // 2 – literal token containing "%extra"
        assertEquals(3, tokens.size());

        assertEquals(Token.PERCENT_TOKEN.getType(), tokens.get(0).getType());

        Token kw = tokens.get(1);
        assertEquals(Token.SIMPLE_KEYWORD, kw.getType());
        assertEquals("msg", kw.getValue());

        Token lit = tokens.get(2);
        assertEquals(Token.LITERAL, lit.getType());
        assertEquals("%extra", lit.getValue());
    }

    /* --------------------------------------------------------------------- */
    /*  Option state – basic successful parsing (option token is added by   */
    /*  OptionTokenizer – we only verify that tokenization finishes without */
    /*  exception and that the option token appears in the result).        */
    /* --------------------------------------------------------------------- */

    @Test
    public void simpleOptionParsingDoesNotThrow() throws ScanException {
        // The exact token produced for the option depends on OptionTokenizer.
        // We only assert that tokenization succeeds and that the number of
        // tokens is at least 2 (percent + keyword) and that an option token
        // is present after the keyword.
        TokenStream ts = new TokenStream("%msg{key1=value1}");
        List<Token> tokens = ts.tokenize();

        // At minimum we must have: percent, keyword, and at least one more token
        // representing the option.
        assertTrue(tokens.size() >= 3);
        assertEquals(Token.PERCENT_TOKEN.getType(), tokens.get(0).getType());
        Token kw = tokens.get(1);
        assertEquals(Token.SIMPLE_KEYWORD, kw.getType());
        assertEquals("msg", kw.getValue());
        // The third token should be the token generated by OptionTokenizer.
        // Its type is not part of the public API, but we can ensure it is not
        // a literal equal to the raw option string.
        Token third = tokens.get(2);
        assertNotEquals(Token.LITERAL, third.getType());
    }

    /* --------------------------------------------------------------------- */
    /*  Error handling – unexpected end of pattern                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void unexpectedEndInFormatModifierThrowsScanException() {
        TokenStream ts = new TokenStream("%-"); // ends while still in FORMAT_MODIFIER_STATE
        try {
            ts.tokenize();
            fail("Expected ScanException was not thrown");
        } catch (ScanException e) {
            assertEquals("Unexpected end of pattern string", e.getMessage());
        }
    }

    @Test
    public void unexpectedEndInOptionStateThrowsScanException() {
        // pattern starts an option but never closes it
        TokenStream ts = new TokenStream("%msg{");
        try {
            ts.tokenize();
            fail("Expected ScanException was not thrown");
        } catch (ScanException e) {
            // The exact message comes from OptionTokenizer; we only verify that
            // a ScanException is thrown.
            assertNotNull(e.getMessage());
        }
    }

    /* --------------------------------------------------------------------- */
    /*  Verify that custom escape util can be injected (restricted util)    */
    /* --------------------------------------------------------------------- */

    @Test
    public void tokenStreamAcceptsCustomEscapeUtil() throws ScanException {
        IEscapeUtil customEscape = new RestrictedEscapeUtil(); // behaves like default for our test
        TokenStream ts = new TokenStream("a\\%b", customEscape);
        List<Token> tokens = ts.tokenize();

        assertEquals(1, tokens.size());
        Token lit = tokens.get(0);
        assertEquals(Token.LITERAL, lit.getType());
        assertEquals("a%b", lit.getValue());
    }

    /* --------------------------------------------------------------------- */
    /*  Internal state exposure – ensure state transitions are correct       */
    /* --------------------------------------------------------------------- */

    @Test
    public void internalStateTransitionsFollowSpecification() throws ScanException {
        TokenStream ts = new TokenStream("%-5date(ISO8601)");
        // After tokenization we can inspect the final state
        // The stream should end in LITERAL_STATE (no pending state)
        ts.tokenize();
        assertEquals(TokenStream.TokenizerState.LITERAL_STATE, ts.state);
    }
}
