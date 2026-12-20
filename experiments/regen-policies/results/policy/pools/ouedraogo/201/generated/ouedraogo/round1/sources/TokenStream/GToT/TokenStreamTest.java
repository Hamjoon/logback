package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class TokenStreamTest {

    /*** ----------------------------------------------------------------------
     *  1.  Public API extraction (for documentation purposes only)
     * ---------------------------------------------------------------------- ***/
    // Constructors
    //  TokenStream(String pattern)
    //  TokenStream(String pattern, IEscapeUtil escapeUtil)

    // Public methods
    //  List<Token> tokenize() throws ScanException
    //  void escape(String escapeChars, StringBuffer buf)
    //  void optionEscape(String escapeChars, StringBuffer buf)

    /*** ----------------------------------------------------------------------
     *  2.  Basic functionality tests
     * ---------------------------------------------------------------------- ***/

    @Test
    public void testLiteralOnlyPattern() throws Exception {
        TokenStream ts = new TokenStream("simpleLiteral");
        List<Token> tokens = ts.tokenize();

        assertEquals(1, tokens.size());
        Token t = tokens.get(0);
        assertEquals(Token.LITERAL, t.getType());
        assertEquals("simpleLiteral", t.getValue());
    }

    @Test
    public void testEscapedPercentInLiteral() throws Exception {
        // pattern: a\%b   (the backslash escapes the percent)
        TokenStream ts = new TokenStream("a\\%b");
        List<Token> tokens = ts.tokenize();

        assertEquals(1, tokens.size());
        Token t = tokens.get(0);
        assertEquals(Token.LITERAL, t.getType());
        assertEquals("a%b", t.getValue());
    }

    @Test
    public void testSimpleKeywordAfterPercent() throws Exception {
        // pattern: %msg
        TokenStream ts = new TokenStream("%msg");
        List<Token> tokens = ts.tokenize();

        assertEquals(2, tokens.size());

        Token percent = tokens.get(0);
        Token keyword = tokens.get(1);

        assertEquals(Token.PERCENT_TOKEN, percent.getType());

        assertEquals(Token.SIMPLE_KEYWORD, keyword.getType());
        assertEquals("msg", keyword.getValue());
    }

    @Test
    public void testRightParenthesisHandling() throws Exception {
        // pattern: %msg)
        TokenStream ts = new TokenStream("%msg)");
        List<Token> tokens = ts.tokenize();

        assertEquals(3, tokens.size());

        assertEquals(Token.PERCENT_TOKEN, tokens.get(0).getType());
        assertEquals(Token.SIMPLE_KEYWORD, tokens.get(1).getType());
        assertEquals("msg", tokens.get(1).getValue());
        assertEquals(Token.RIGHT_PARENTHESIS_TOKEN, tokens.get(2).getType());
    }

    /*** ----------------------------------------------------------------------
     *  3.  Edge‑case & exception tests
     * ---------------------------------------------------------------------- ***/

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsNullPattern() {
        new TokenStream(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsEmptyPattern() {
        new TokenStream("");
    }

    @Test
    public void testUnexpectedEndAfterPercentThrowsScanException() {
        TokenStream ts = new TokenStream("%");
        try {
            ts.tokenize();
            fail("Expected ScanException due to unexpected end of pattern");
        } catch (ScanException e) {
            assertTrue(e.getMessage().contains("Unexpected end of pattern string"));
        }
    }

    @Test
    public void testUnexpectedEndInsideOptionThrowsScanException() {
        // pattern: %d{   (option opening brace without closing brace)
        TokenStream ts = new TokenStream("%d{");
        try {
            ts.tokenize();
            fail("Expected ScanException because option is not closed");
        } catch (ScanException e) {
            // The exact message depends on OptionTokenizer implementation,
            // we only assert that a ScanException is thrown.
        }
    }

    @Test
    public void testEscapeMethodWhenAtPatternEndDoesNotFail() {
        // pattern ends with an escape character; the escape method should
        // simply do nothing (no IndexOutOfBounds) and the token stream should
        // treat the backslash as a literal escape sequence.
        TokenStream ts = new TokenStream("abc\\");
        List<Token> tokens = null;
        try {
            tokens = ts.tokenize();
        } catch (Exception e) {
            fail("No exception expected, but got: " + e);
        }
        // The backslash is consumed by the escape routine and does not become part of the literal.
        // Therefore the resulting literal token should be "abc".
        assertEquals(1, tokens.size());
        Token t = tokens.get(0);
        assertEquals(Token.LITERAL, t.getType());
        assertEquals("abc", t.getValue());
    }

    @Test
    public void testOptionEscapeUtilityIsInvokedWithoutException() {
        // Directly invoke the optionEscape method to ensure it does not throw.
        // The actual escaping logic is delegated to RestrictedEscapeUtil which
        // is part of the library – we only verify that the method can be called
        // safely when the internal pointer points to a character.
        TokenStream ts = new TokenStream("dummy");
        StringBuffer buf = new StringBuffer("pre");
        // Simulate a situation where the pointer is not at the end.
        // The next character in the pattern after "dummy" is not relevant;
        // we force the internal pointer forward by calling a public method
        // that will move it (e.g., tokenize a short pattern) and then call
        // optionEscape directly.
        try {
            ts.tokenize(); // advances the internal pointer to the end
        } catch (Exception ignored) {
        }
        // Now call optionEscape – it should simply return without modifying the buffer
        // because the pointer is already at the end of the pattern.
        ts.optionEscape("%()", buf);
        assertEquals("pre", buf.toString());
    }

    /*** ----------------------------------------------------------------------
     *  4.  Combined scenario – mixed tokens
     * ---------------------------------------------------------------------- ***/

    @Test
    public void testMixedPatternProducesCorrectTokenSequence() throws Exception {
        // pattern mixes literals, escaped chars, format modifiers, keywords and right parenthesis
        // Example: "Start%date{HH:mm:ss} - %msg\\%end)"
        String pattern = "Start%date{HH:mm:ss} - %msg\\%end)";
        TokenStream ts = new TokenStream(pattern);
        List<Token> tokens = ts.tokenize();

        // Expected sequence:
        // 1. LITERAL "Start"
        // 2. PERCENT_TOKEN
        // 3. SIMPLE_KEYWORD "date"
        // 4. OPTION token (produced by OptionTokenizer – we only check that a token exists after "date")
        // 5. LITERAL " - "
        // 6. PERCENT_TOKEN
        // 7. SIMPLE_KEYWORD "msg%end"
        // 8. RIGHT_PARENTHESIS_TOKEN
        // Because the option handling is internal, we verify the known parts.

        // Verify first literal
        assertEquals(Token.LITERAL, tokens.get(0).getType());
        assertEquals("Start", tokens.get(0).getValue());

        // Verify percent before date
        assertEquals(Token.PERCENT_TOKEN, tokens.get(1).getType());

        // Verify keyword "date"
        assertEquals(Token.SIMPLE_KEYWORD, tokens.get(2).getType());
        assertEquals("date", tokens.get(2).getValue());

        // Token 3 should be the option token (type is not part of the public API we rely on,
        // but we can assert that it is not a literal or known keyword token)
        Token optionToken = tokens.get(3);
        assertNotEquals(Token.LITERAL, optionToken.getType());
        assertNotEquals(Token.SIMPLE_KEYWORD, optionToken.getType());

        // Verify the literal " - "
        assertEquals(Token.LITERAL, tokens.get(4).getType());
        assertEquals(" - ", tokens.get(4).getValue());

        // Verify second percent
        assertEquals(Token.PERCENT_TOKEN, tokens.get(5).getType());

        // Verify the escaped percent inside the keyword ("msg%end")
        assertEquals(Token.SIMPLE_KEYWORD, tokens.get(6).getType());
        assertEquals("msg%end", tokens.get(6).getValue());

        // Verify right parenthesis token
        assertEquals(Token.RIGHT_PARENTHESIS_TOKEN, tokens.get(7).getType());

        // Total token count should be 8
        assertEquals(8, tokens.size());
    }
}
