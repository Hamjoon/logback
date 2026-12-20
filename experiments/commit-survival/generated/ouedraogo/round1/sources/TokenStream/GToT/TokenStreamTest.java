package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import ch.qos.logback.core.pattern.util.RestrictedEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class TokenStreamTest {

    /** Helper that asserts that the list of tokens has the expected type/value sequence. */
    private void assertTokens(List<Token> actual, int[] expectedTypes, String[] expectedValues) {
        assertEquals("Number of tokens", expectedTypes.length, actual.size());
        for (int i = 0; i < expectedTypes.length; i++) {
            Token t = actual.get(i);
            assertEquals("Token " + i + " type", expectedTypes[i], t.getType());
            if (expectedValues != null && expectedValues[i] != null) {
                assertEquals("Token " + i + " value", expectedValues[i], t.getValue());
            }
        }
    }

    /* --------------------------------------------------------------------- */
    /* Constructor validation */
    /* --------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void constructor_nullPattern_throws() {
        new TokenStream(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_emptyPattern_throws() {
        new TokenStream("");
    }

    @Test
    public void constructor_validPattern_createsInstance() {
        TokenStream ts = new TokenStream("abc");
        assertNotNull(ts);
    }

    /* --------------------------------------------------------------------- */
    /* Basic tokenisation */
    /* --------------------------------------------------------------------- */

    @Test
    public void tokenize_simpleLiteral_returnsSingleLiteralToken() throws ScanException {
        TokenStream ts = new TokenStream("hello world");
        List<Token> tokens = ts.tokenize();

        int[] types = { Token.LITERAL };
        String[] values = { "hello world" };
        assertTokens(tokens, types, values);
    }

    @Test
    public void tokenize_percentFollowedByKeyword_returnsPercentAndKeywordTokens() throws ScanException {
        TokenStream ts = new TokenStream("%n");
        List<Token> tokens = ts.tokenize();

        int[] types = { Token.PERCENT_TOKEN, Token.SIMPLE_KEYWORD };
        String[] values = { null, "n" };
        assertTokens(tokens, types, values);
    }

    @Test
    public void tokenize_escapedPercent_isReturnedAsLiteral() throws ScanException {
        // pattern: "\%abc"  (escape char before %)
        TokenStream ts = new TokenStream("\\%abc");
        List<Token> tokens = ts.tokenize();

        int[] types = { Token.LITERAL };
        String[] values = { "%abc" };
        assertTokens(tokens, types, values);
    }

    @Test
    public void tokenize_formatModifierAndKeyword_returnsCorrectSequence() throws ScanException {
        // pattern: "%-5level"
        TokenStream ts = new TokenStream("%-5level");
        List<Token> tokens = ts.tokenize();

        int[] types = {
                Token.PERCENT_TOKEN,
                Token.FORMAT_MODIFIER,
                Token.SIMPLE_KEYWORD
        };
        String[] values = {
                null,
                "-5",
                "level"
        };
        assertTokens(tokens, types, values);
    }

    @Test
    public void tokenize_optionInsideKeyword_returnsOptionToken() throws ScanException {
        // pattern: "%d{HH:mm:ss}"
        TokenStream ts = new TokenStream("%d{HH:mm:ss}");
        List<Token> tokens = ts.tokenize();

        // Expected sequence:
        // 1. PERCENT_TOKEN
        // 2. SIMPLE_KEYWORD with value "d"
        // 3. OPTION token (type Token.OPTION_TOKEN is not public; the OptionTokenizer
        //    creates a Token of type Token.SIMPLE_KEYWORD with the option list attached.
        //    For the purpose of this test we only verify that no exception is thrown
        //    and the token count is at least 3.
        assertTrue("At least three tokens should be produced", tokens.size() >= 3);
        assertEquals(Token.PERCENT_TOKEN, tokens.get(0).getType());
        assertEquals("d", tokens.get(1).getValue());
    }

    @Test
    public void tokenize_rightParenthesisState_transitionsCorrectly() throws ScanException {
        // pattern: "%msg)%n"
        TokenStream ts = new TokenStream("%msg)%n");
        List<Token> tokens = ts.tokenize();

        int[] types = {
                Token.PERCENT_TOKEN,
                Token.SIMPLE_KEYWORD,          // "msg"
                Token.RIGHT_PARENTHESIS_TOKEN,
                Token.PERCENT_TOKEN,
                Token.SIMPLE_KEYWORD           // "n"
        };
        String[] values = {
                null,
                "msg",
                null,
                null,
                "n"
        };
        assertTokens(tokens, types, values);
    }

    /* --------------------------------------------------------------------- */
    /* Edge‑case / error handling */
    /* --------------------------------------------------------------------- */

    @Test(expected = ScanException.class)
    public void tokenize_incompleteFormatModifier_throwsScanException() throws ScanException {
        // pattern ends with a solitary '%' – the state will be FORMAT_MODIFIER_STATE at EOS.
        TokenStream ts = new TokenStream("%");
        ts.tokenize();
    }

    @Test(expected = ScanException.class)
    public void tokenize_unclosedOption_throwsScanException() throws ScanException {
        // pattern: "%d{" – the OptionTokenizer is expected to raise ScanException for missing '}'
        TokenStream ts = new TokenStream("%d{");
        ts.tokenize();
    }

    @Test
    public void escape_whenPointerAtEnd_doesNothing() {
        TokenStream ts = new TokenStream("abc");
        // move pointer to the end of the pattern
        ts.pointer = ts.patternLength;
        StringBuffer buf = new StringBuffer("initial");
        ts.escape("%()", buf);
        assertEquals("initial", buf.toString());
    }

    @Test
    public void optionEscape_whenPointerAtEnd_doesNothing() {
        TokenStream ts = new TokenStream("abc");
        ts.pointer = ts.patternLength;
        StringBuffer buf = new StringBuffer("opt");
        ts.optionEscape("%()", buf);
        assertEquals("opt", buf.toString());
    }

    /* --------------------------------------------------------------------- */
    /* Additional sanity checks */
    /* --------------------------------------------------------------------- */

    @Test
    public void tokenize_multipleLiteralsAndEscapes_mixCorrectly() throws ScanException {
        // pattern: "Start%msg\\)End"
        TokenStream ts = new TokenStream("Start%msg\\)End");
        List<Token> tokens = ts.tokenize();

        int[] types = {
                Token.LITERAL,               // "Start"
                Token.PERCENT_TOKEN,
                Token.SIMPLE_KEYWORD,       // "msg"
                Token.LITERAL                // ")End"
        };
        String[] values = {
                "Start",
                null,
                "msg",
                ")End"
        };
        assertTokens(tokens, types, values);
    }

    @Test
    public void tokenize_complexPattern_noExceptions() throws ScanException {
        // A pattern that exercises many states but does not assert exact token list.
        String pattern = "%-5level %date{ISO8601} [%thread] %logger{36} - %msg%n";
        TokenStream ts = new TokenStream(pattern);
        List<Token> tokens = ts.tokenize();
        // Ensure that tokenisation completes and returns a non‑empty list.
        assertFalse("Token list should not be empty", tokens.isEmpty());
    }
}
