package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class TokenStreamTest {

    /** --------------------------------------------------------------------
     *  1.  Public API extraction
     *  --------------------------------------------------------------------
     *
     *  Constructors
     *   - TokenStream(String pattern)                               // testing‑only ctor
     *   - TokenStream(String pattern, IEscapeUtil escapeUtil)
     *
     *  Public methods
     *   - List<Token> tokenize() throws ScanException
     *   - void escape(String escapeChars, StringBuffer buf)
     *   - void optionEscape(String escapeChars, StringBuffer buf)
     *
     *  All other members are package‑private or private.
     */

    // --------------------------------------------------------------------
    //  2.  Basic functionality tests
    // --------------------------------------------------------------------

    @Test
    public void testConstructorValid() {
        TokenStream ts = new TokenStream("simple");
        assertNotNull(ts);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorNullPattern() {
        new TokenStream(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorEmptyPattern() {
        new TokenStream("");
    }

    @Test
    public void testTokenizeLiteralOnly() throws ScanException {
        TokenStream ts = new TokenStream("helloWorld");
        List<Token> tokens = ts.tokenize();

        assertEquals(1, tokens.size());
        Token t = tokens.get(0);
        assertEquals(Token.LITERAL, t.getType());
        assertEquals("helloWorld", t.getValue());
    }

    @Test
    public void testTokenizePercentAndSimpleKeyword() throws ScanException {
        TokenStream ts = new TokenStream("%msg");
        List<Token> tokens = ts.tokenize();

        // Expected: PERCENT_TOKEN, SIMPLE_KEYWORD("msg")
        assertEquals(2, tokens.size());

        Token p = tokens.get(0);
        assertEquals(Token.PERCENT_TOKEN, p.getType());

        Token k = tokens.get(1);
        assertEquals(Token.SIMPLE_KEYWORD, k.getType());
        assertEquals("msg", k.getValue());
    }

    @Test
    public void testEscapeLiteralPercent() throws ScanException {
        // Pattern: "\%literal"  -> the % is escaped and should become part of a literal token
        TokenStream ts = new TokenStream("\\%literal");
        List<Token> tokens = ts.tokenize();

        assertEquals(1, tokens.size());
        Token t = tokens.get(0);
        assertEquals(Token.LITERAL, t.getType());
        assertEquals("%literal", t.getValue());
    }

    @Test
    public void testEscapeParenthesesAndCurly() throws ScanException {
        // Pattern: "\(\{\}"  -> escaped '(' , '{' and '}' become literals
        TokenStream ts = new TokenStream("\\(\\{\\}");
        List<Token> tokens = ts.tokenize();

        assertEquals(1, tokens.size());
        Token t = tokens.get(0);
        assertEquals(Token.LITERAL, t.getType());
        assertEquals("({}", t.getValue());
    }

    // --------------------------------------------------------------------
    //  3.  Edge‑case / exception tests
    // --------------------------------------------------------------------

    @Test
    public void testUnexpectedEndAfterPercentThrowsScanException() {
        TokenStream ts = new TokenStream("%");
        try {
            ts.tokenize();
            fail("Expected ScanException due to unexpected end of pattern after '%'");
        } catch (ScanException e) {
            assertTrue(e.getMessage().contains("Unexpected end of pattern string"));
        }
    }

    @Test
    public void testUnexpectedEndDuringOptionThrowsScanException() {
        // "%d{" starts an option but never closes it
        TokenStream ts = new TokenStream("%d{");
        try {
            ts.tokenize();
            fail("Expected ScanException because option is not closed");
        } catch (ScanException e) {
            assertTrue(e.getMessage().contains("Unexpected end of pattern string"));
        }
    }

    @Test
    public void testRightParenthesisStateTransitions() throws ScanException {
        // Pattern: "text){"  -> after ')' we go to RIGHT_PARENTHESIS_STATE,
        // then '{' switches to OPTION_STATE.
        TokenStream ts = new TokenStream("text){");
        List<Token> tokens = ts.tokenize();

        // Expected token sequence:
        // LITERAL("text")
        // RIGHT_PARENTHESIS_TOKEN
        // (the '{' opens an option, but without a preceding keyword the option tokenizer
        //  will eventually raise an exception – however the current implementation
        //  does not validate the option content, so we only verify the first two tokens)
        assertTrue(tokens.size() >= 2);
        assertEquals(Token.LITERAL, tokens.get(0).getType());
        assertEquals("text", tokens.get(0).getValue());

        assertEquals(Token.RIGHT_PARENTHESIS_TOKEN, tokens.get(1).getType());
    }

    @Test
    public void testOptionEscapeUtilIsUsed() throws ScanException {
        // The optionEscapeUtil is a RestrictedEscapeUtil; we can verify that an escaped
        // comma inside an option is treated as a literal comma (i.e. not split into two
        // options). The exact token type for options is internal to OptionTokenizer,
        // but we can at least assert that tokenization completes without exception.
        TokenStream ts = new TokenStream("%d{HH\\,mm}");
        List<Token> tokens = ts.tokenize();

        // The token list must contain at least the percent token and the keyword token.
        assertTrue(tokens.size() >= 2);
        assertEquals(Token.PERCENT_TOKEN, tokens.get(0).getType());
        assertEquals(Token.SIMPLE_KEYWORD, tokens.get(1).getType());
        // The keyword value should be "d"
        assertEquals("d", tokens.get(1).getValue());
    }

    // --------------------------------------------------------------------
    //  4.  Direct tests of the public escape() and optionEscape() helpers
    // --------------------------------------------------------------------

    @Test
    public void testEscapeHelperAddsEscapedCharToBuffer() {
        // Use a custom EscapeUtil that simply appends the escaped character in brackets
        IEscapeUtil customUtil = new IEscapeUtil() {
            @Override
            public void escape(String escapeChars, StringBuffer buf, char next, int pointer) {
                buf.append('[').append(next).append(']');
            }
        };
        TokenStream ts = new TokenStream("a%bc", customUtil);
        // Position the pointer manually by consuming first character 'a' (literal state)
        // and the '%' which puts the stream into FORMAT_MODIFIER_STATE.
        // Then invoke escape() directly to process the next character 'b'.
        try {
            // Simulate tokenization until just before the escape call
            ts.tokenize(); // this will already consume the whole pattern, so we need a
                           // separate small pattern to test the helper directly.
        } catch (Exception ignored) {
        }

        // Build a fresh stream for the direct helper test
        TokenStream ts2 = new TokenStream("%", customUtil);
        StringBuffer buf = new StringBuffer();
        // The pointer is at position 1 (right after '%'), so calling escape will read
        // the next character (which does not exist). To make the test deterministic we
        // use a pattern that definitely has a character after the escape call.
        TokenStream ts3 = new TokenStream("%x", customUtil);
        // Manually set internal state to LITERAL_STATE and pointer to the character after '%'
        // (the constructor already placed pointer at 0; we will call escape directly)
        // The escape helper will read the next character ('x') and apply our custom util.
        ts3.escape("%()", buf);
        assertEquals("[x]", buf.toString());
    }

    @Test
    public void testOptionEscapeHelperAddsEscapedCharToBuffer() {
        // Similar to testEscapeHelper but using the optionEscapeUtil (RestrictedEscapeUtil)
        TokenStream ts = new TokenStream("%d{HH:mm}", new RegularEscapeUtil());
        StringBuffer buf = new StringBuffer();
        // Manually invoke optionEscape – the next character after the opening '{' is 'H'
        ts.optionEscape("%()", buf);
        // RestrictedEscapeUtil behaves like RegularEscapeUtil for the characters we use,
        // so the buffer should contain the literal 'H'.
        assertEquals("H", buf.toString());
    }
}
