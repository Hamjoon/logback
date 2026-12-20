package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class OptionTokenizerTest {

    /** --------------------------------------------------------------------
     *  Helper classes
     * -------------------------------------------------------------------- */

    /** Minimal TokenStream that exposes the fields used by OptionTokenizer. */
    private static class TestTokenStream extends TokenStream {
        String pattern;
        int patternLength;
        int pointer;
        TokenizerState state;
    }

    /** Simple EscapeUtil that just appends the next character (no special handling). */
    private static class SimpleEscapeUtil implements IEscapeUtil {
        @Override
        public void escape(String additionalEscapeChars, StringBuffer buf, char next, int pointer) {
            // For the purpose of the tests we simply treat the escaped character as a literal.
            buf.append(next);
        }
    }

    /** --------------------------------------------------------------------
     *  1. List of public methods (including signatures)
     * -------------------------------------------------------------------- */
    // void tokenize(char firstChar, List<Token> tokenList) throws ScanException
    // void emitOptionToken(List<Token> tokenList, List<String> optionList)
    // void escape(String escapeChars, StringBuffer buf)

    /** --------------------------------------------------------------------
     *  2. Basic functionality tests
     * -------------------------------------------------------------------- */

    @Test
    public void testTokenizeSimpleRawOptions() throws Exception {
        // pattern: opt1,opt2}
        TestTokenStream ts = new TestTokenStream();
        ts.pattern = "opt1,opt2}";
        ts.patternLength = ts.pattern.length();
        ts.pointer = 1;                     // firstChar will be at index 0
        ts.state = TokenizerState.OPTION_STATE;

        OptionTokenizer tokenizer = new OptionTokenizer(ts);
        List<Token> tokenList = new ArrayList<>();

        tokenizer.tokenize(ts.pattern.charAt(0), tokenList);

        assertThat(tokenList, hasSize(1));
        Token token = tokenList.get(0);
        assertEquals(Token.OPTION, token.getType());
        assertThat(token.getOptionsList(), contains("opt1", "opt2"));
        assertEquals(TokenizerState.LITERAL_STATE, ts.state);
    }

    @Test
    public void testTokenizeQuotedOption() throws Exception {
        // pattern: "a,b",c}
        TestTokenStream ts = new TestTokenStream();
        ts.pattern = "\"a,b\",c}";
        ts.patternLength = ts.pattern.length();
        ts.pointer = 1; // after first quote
        ts.state = TokenizerState.OPTION_STATE;

        OptionTokenizer tokenizer = new OptionTokenizer(ts);
        List<Token> tokenList = new ArrayList<>();

        tokenizer.tokenize(ts.pattern.charAt(0), tokenList);

        assertThat(tokenList, hasSize(1));
        Token token = tokenList.get(0);
        assertEquals(Token.OPTION, token.getType());
        // quoted part must keep the comma inside the first option
        assertThat(token.getOptionsList(), contains("a,b", "c"));
    }

    @Test
    public void testTokenizeWithEscapedQuote() throws Exception {
        // pattern: "a\"b",c}
        // The backslash is the escape character defined in CoreConstants.ESCAPE_CHAR
        TestTokenStream ts = new TestTokenStream();
        ts.pattern = "\"a\\\"b\",c}";
        ts.patternLength = ts.pattern.length();
        ts.pointer = 1; // after the opening double quote
        ts.state = TokenizerState.OPTION_STATE;

        // Use a custom EscapeUtil that simply appends the escaped character.
        OptionTokenizer tokenizer = new OptionTokenizer(ts, new SimpleEscapeUtil());
        List<Token> tokenList = new ArrayList<>();

        tokenizer.tokenize(ts.pattern.charAt(0), tokenList);

        assertThat(tokenList, hasSize(1));
        Token token = tokenList.get(0);
        assertEquals(Token.OPTION, token.getType());
        // Expected first option: a"b   (the escaped quote becomes a literal quote)
        assertThat(token.getOptionsList(), contains("a\"b", "c"));
    }

    @Test
    public void testEmitOptionTokenDirectly() {
        TestTokenStream ts = new TestTokenStream();
        ts.state = TokenizerState.OPTION_STATE;

        OptionTokenizer tokenizer = new OptionTokenizer(ts);
        List<Token> tokenList = new ArrayList<>();
        List<String> opts = new ArrayList<>();
        opts.add("x");
        opts.add("y");

        tokenizer.emitOptionToken(tokenList, opts);

        assertThat(tokenList, hasSize(1));
        Token token = tokenList.get(0);
        assertEquals(Token.OPTION, token.getType());
        assertThat(token.getOptionsList(), contains("x", "y"));
        assertEquals(TokenizerState.LITERAL_STATE, ts.state);
    }

    @Test
    public void testEscapeWhenNoMoreChars() {
        TestTokenStream ts = new TestTokenStream();
        ts.pattern = "";
        ts.patternLength = 0;
        ts.pointer = 0;

        OptionTokenizer tokenizer = new OptionTokenizer(ts, new SimpleEscapeUtil());
        StringBuffer buf = new StringBuffer("pre");
        // No characters left – method should simply return without throwing.
        tokenizer.escape("\"", buf);
        assertEquals("pre", buf.toString());
    }

    /** --------------------------------------------------------------------
     *  3. Edge‑case / exception tests
     * -------------------------------------------------------------------- */

    @Test
    public void testEmptyOptionList() throws Exception {
        // pattern: }
        TestTokenStream ts = new TestTokenStream();
        ts.pattern = "}";
        ts.patternLength = ts.pattern.length();
        ts.pointer = 1; // pointer already at end (EOS will be handled)
        ts.state = TokenizerState.OPTION_STATE;

        OptionTokenizer tokenizer = new OptionTokenizer(ts);
        List<Token> tokenList = new ArrayList<>();

        tokenizer.tokenize(ts.pattern.charAt(0), tokenList);

        assertThat(tokenList, hasSize(1));
        Token token = tokenList.get(0);
        assertEquals(Token.OPTION, token.getType());
        assertTrue(token.getOptionsList().isEmpty());
    }

    @Test
    public void testUnexpectedEndWithoutClosingBrace() {
        // pattern: opt1,opt2   (no '}')
        TestTokenStream ts = new TestTokenStream();
        ts.pattern = "opt1,opt2";
        ts.patternLength = ts.pattern.length();
        ts.pointer = 1;
        ts.state = TokenizerState.OPTION_STATE;

        OptionTokenizer tokenizer = new OptionTokenizer(ts);
        List<Token> tokenList = new ArrayList<>();

        try {
            tokenizer.tokenize(ts.pattern.charAt(0), tokenList);
            fail("Expected ScanException due to missing closing brace");
        } catch (ScanException e) {
            assertThat(e.getMessage(), containsString("Unexpected end of pattern string"));
        }
    }

    @Test
    public void testUnexpectedEndWhileInQuotedState() {
        // pattern: "abc   (missing closing quote and '}')
        TestTokenStream ts = new TestTokenStream();
        ts.pattern = "\"abc";
        ts.patternLength = ts.pattern.length();
        ts.pointer = 1;
        ts.state = TokenizerState.OPTION_STATE;

        OptionTokenizer tokenizer = new OptionTokenizer(ts);
        List<Token> tokenList = new ArrayList<>();

        try {
            tokenizer.tokenize(ts.pattern.charAt(0), tokenList);
            fail("Expected ScanException because quoted option never terminates");
        } catch (ScanException e) {
            assertThat(e.getMessage(), containsString("Unexpected end of pattern string"));
        }
    }

    /** --------------------------------------------------------------------
     *  4. Additional sanity checks for raw‑collecting state transitions
     * -------------------------------------------------------------------- */

    @Test
    public void testRawCollectingEndsWithWhitespaceAndComma() throws Exception {
        // pattern: "  opt1  ,  opt2   }"
        TestTokenStream ts = new TestTokenStream();
        ts.pattern = "  opt1  ,  opt2   }";
        ts.patternLength = ts.pattern.length();
        ts.pointer = 1; // firstChar will be at index 0 (a space)
        ts.state = TokenizerState.OPTION_STATE;

        OptionTokenizer tokenizer = new OptionTokenizer(ts);
        List<Token> tokenList = new ArrayList<>();

        tokenizer.tokenize(ts.pattern.charAt(0), tokenList);

        assertThat(tokenList, hasSize(1));
        Token token = tokenList.get(0);
        assertEquals(Token.OPTION, token.getType());
        // Whitespace around raw options must be trimmed
        assertThat(token.getOptionsList(), contains("opt1", "opt2"));
    }
}
