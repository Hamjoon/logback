package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.util.AsIsEscapeUtil;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class OptionTokenizerTest {

    /** -----------------------------------------------------------------
     *  Helper class – a minimal concrete TokenStream that mimics the fields
     *  used by OptionTokenizer.  The real Logback TokenStream contains the
     *  same fields; we only need them for the tests.
     *  ----------------------------------------------------------------- */
    private static class TestTokenStream extends TokenStream {
        String pattern;
        int patternLength;
        int pointer = 0;
        TokenizerState state;
    }

    /** -----------------------------------------------------------------
     *  1.  Public methods of OptionTokenizer (extracted from the source)
     *
     *  - OptionTokenizer(TokenStream tokenStream)
     *  - OptionTokenizer(TokenStream tokenStream, IEscapeUtil escapeUtil)
     *  - void tokenize(char firstChar, List<Token> tokenList) throws ScanException
     *  - void emitOptionToken(List<Token> tokenList, List<String> optionList)
     *  - void escape(String escapeChars, StringBuffer buf)
     *
     *  ----------------------------------------------------------------- */

    /** -----------------------------------------------------------------
     *  2.  Basic test for the constructor that uses the default AsIsEscapeUtil.
     *  ----------------------------------------------------------------- */
    @Test
    public void testConstructorWithDefaultEscapeUtil() {
        TestTokenStream ts = new TestTokenStream();
        ts.pattern = "";
        ts.patternLength = 0;
        OptionTokenizer tokenizer = new OptionTokenizer(ts);
        // The default escape util should be an instance of AsIsEscapeUtil
        assertTrue(tokenizer.escapeUtil instanceof AsIsEscapeUtil);
    }

    /** -----------------------------------------------------------------
     *  3.  Basic test for the constructor that receives a custom IEscapeUtil.
     *  ----------------------------------------------------------------- */
    @Test
    public void testConstructorWithCustomEscapeUtil() {
        TestTokenStream ts = new TestTokenStream();
        ts.pattern = "";
        ts.patternLength = 0;
        IEscapeUtil custom = new IEscapeUtil() {
            @Override
            public void escape(String additionalEscapeChars, StringBuffer buf, char next, int pointer) {
                // simple implementation: just append the next char
                buf.append(next);
            }
        };
        OptionTokenizer tokenizer = new OptionTokenizer(ts, custom);
        assertSame(custom, tokenizer.escapeUtil);
    }

    /** -----------------------------------------------------------------
     *  4.  Basic successful tokenisation of a simple, raw (unquoted) option list.
     *
     *  Input pattern:  "opt1,opt2}"
     *  Expected token:  Token of type Token.OPTION with options ["opt1","opt2"]
     *  ----------------------------------------------------------------- */
    @Test
    public void testTokenizeSimpleRawOptions() throws ScanException {
        TestTokenStream ts = new TestTokenStream();
        ts.pattern = "opt1,opt2}";
        ts.patternLength = ts.pattern.length();
        // pointer is positioned after the first character (which we pass as firstChar)
        ts.pointer = 1;

        OptionTokenizer tokenizer = new OptionTokenizer(ts);
        List<Token> tokenList = new ArrayList<>();

        char firstChar = ts.pattern.charAt(0); // 'o'
        tokenizer.tokenize(firstChar, tokenList);

        assertEquals(1, tokenList.size());
        Token token = tokenList.get(0);
        assertEquals(Token.OPTION, token.getType());
        List<String> options = token.getOptionsList();
        assertEquals(2, options.size());
        assertEquals("opt1", options.get(0));
        assertEquals("opt2", options.get(1));
        // the TokenStream state must be switched to LITERAL_STATE
        assertSame(TokenizerState.LITERAL_STATE, ts.state);
    }

    /** -----------------------------------------------------------------
     *  5.  Tokenise quoted options (single quotes) and verify that quotes are
     *  stripped and inner commas are preserved.
     *
     *  Input pattern:  "'a,b',c'}"
     *  Expected options: ["a,b", "c"]
     *  ----------------------------------------------------------------- */
    @Test
    public void testTokenizeSingleQuotedOptionWithCommaInside() throws ScanException {
        TestTokenStream ts = new TestTokenStream();
        ts.pattern = "'a,b',c}";
        ts.patternLength = ts.pattern.length();
        ts.pointer = 1; // after the opening quote

        OptionTokenizer tokenizer = new OptionTokenizer(ts);
        List<Token> tokenList = new ArrayList<>();

        char firstChar = ts.pattern.charAt(0); // opening quote
        tokenizer.tokenize(firstChar, tokenList);

        assertEquals(1, tokenList.size());
        Token token = tokenList.get(0);
        List<String> opts = token.getOptionsList();
        assertEquals(2, opts.size());
        assertEquals("a,b", opts.get(0)); // quotes removed
        assertEquals("c",   opts.get(1));
    }

    /** -----------------------------------------------------------------
     *  6.  Tokenise double‑quoted options and test escape handling using a
     *  custom escape util that records the escaped character.
     *  ----------------------------------------------------------------- */
    @Test
    public void testTokenizeDoubleQuotedOptionWithEscape() throws ScanException {
        TestTokenStream ts = new TestTokenStream();
        // pattern:  "\"a\\\"b\"}"
        ts.pattern = "\"a\\\"b\"}";
        ts.patternLength = ts.pattern.length();
        ts.pointer = 1; // after the opening double quote

        // custom escape util that just appends the escaped character
        final StringBuilder escapedLog = new StringBuilder();
        IEscapeUtil escUtil = new IEscapeUtil() {
            @Override
            public void escape(String escapeChars, StringBuffer buf, char next, int pointer) {
                // mimic the behaviour of AsIsEscapeUtil for the test: just add the char
                buf.append(next);
                escapedLog.append("escaped:").append(next);
            }
        };

        OptionTokenizer tokenizer = new OptionTokenizer(ts, escUtil);
        List<Token> tokenList = new ArrayList<>();

        char firstChar = ts.pattern.charAt(0); // opening double quote
        tokenizer.tokenize(firstChar, tokenList);

        assertEquals(1, tokenList.size());
        Token token = tokenList.get(0);
        List<String> opts = token.getOptionsList();
        assertEquals(1, opts.size());
        // the escaped quote should be part of the resulting string
        assertEquals("a\"b", opts.get(0));
        // verify that our escape util was actually invoked
        assertTrue(escapedLog.toString().contains("escaped:\""));
    }

    /** -----------------------------------------------------------------
     *  7.  Edge case – empty option list (pattern only contains the closing '}').
     *  ----------------------------------------------------------------- */
    @Test
    public void testTokenizeEmptyOptionList() throws ScanException {
        TestTokenStream ts = new TestTokenStream();
        ts.pattern = "}";
        ts.patternLength = ts.pattern.length();
        ts.pointer = 0; // there is no firstChar before '}'

        OptionTokenizer tokenizer = new OptionTokenizer(ts);
        List<Token> tokenList = new ArrayList<>();

        // we pass a dummy firstChar that will be ignored because the loop will
        // immediately see the closing brace.
        tokenizer.tokenize('}', tokenList);

        assertEquals(1, tokenList.size());
        Token token = tokenList.get(0);
        assertEquals(Token.OPTION, token.getType());
        assertTrue(token.getOptionsList().isEmpty());
    }

    /** -----------------------------------------------------------------
     *  8.  Error scenario – pattern ends without a closing curly brace.
     *  Expected: ScanException.
     *  ----------------------------------------------------------------- */
    @Test(expected = ScanException.class)
    public void testTokenizeMissingClosingBrace() throws ScanException {
        TestTokenStream ts = new TestTokenStream();
        ts.pattern = "opt1,opt2";          // no '}'
        ts.patternLength = ts.pattern.length();
        ts.pointer = 1; // after first character

        OptionTokenizer tokenizer = new OptionTokenizer(ts);
        List<Token> tokenList = new ArrayList<>();

        char firstChar = ts.pattern.charAt(0);
        tokenizer.tokenize(firstChar, tokenList);
        // exception expected, test will fail if we get here
    }

    /** -----------------------------------------------------------------
     *  9.  Error scenario – unterminated quoted option.
     *  Expected: ScanException.
     *  ----------------------------------------------------------------- */
    @Test(expected = ScanException.class)
    public void testTokenizeUnterminatedQuote() throws ScanException {
        TestTokenStream ts = new TestTokenStream();
        ts.pattern = "'unterminated";
        ts.patternLength = ts.pattern.length();
        ts.pointer = 1; // after opening quote

        OptionTokenizer tokenizer = new OptionTokenizer(ts);
        List<Token> tokenList = new ArrayList<>();

        char firstChar = ts.pattern.charAt(0); // opening quote
        tokenizer.tokenize(firstChar, tokenList);
    }

    /** -----------------------------------------------------------------
     * 10.  Direct test of emitOptionToken – verifies that the token is added
     *     and that the TokenStream state is set to LITERAL_STATE.
     * ----------------------------------------------------------------- */
    @Test
    public void testEmitOptionToken() {
        TestTokenStream ts = new TestTokenStream();
        ts.state = TokenizerState.OPTION_STATE; // arbitrary initial state
        OptionTokenizer tokenizer = new OptionTokenizer(ts);

        List<Token> tokenList = new ArrayList<>();
        List<String> opts = new ArrayList<>();
        opts.add("x");
        opts.add("y");

        tokenizer.emitOptionToken(tokenList, opts);

        assertEquals(1, tokenList.size());
        Token t = tokenList.get(0);
        assertEquals(Token.OPTION, t.getType());
        assertEquals(opts, t.getOptionsList());
        assertSame(TokenizerState.LITERAL_STATE, ts.state);
    }

    /** -----------------------------------------------------------------
     * 11.  Direct test of escape() – ensures that the escape util is invoked
     *     with the correct parameters and that the pointer is advanced.
     * ----------------------------------------------------------------- */
    @Test
    public void testEscapeMethodInvokesEscapeUtil() {
        TestTokenStream ts = new TestTokenStream();
        // pattern:  "ab" – we will escape the second character ('b')
        ts.pattern = "ab";
        ts.patternLength = ts.pattern.length();
        ts.pointer = 1; // point to 'b'

        final StringBuilder log = new StringBuilder();
        IEscapeUtil mockEscape = new IEscapeUtil() {
            @Override
            public void escape(String escapeChars, StringBuffer buf, char next, int pointer) {
                buf.append('X'); // replace escaped char with 'X'
                log.append("escapeChars=").append(escapeChars)
                   .append(",next=").append(next)
                   .append(",pointer=").append(pointer);
            }
        };

        OptionTokenizer tokenizer = new OptionTokenizer(ts, mockEscape);
        StringBuffer buf = new StringBuffer("prefix");

        // invoke escape as if we had seen an ESCAPE_CHAR
        tokenizer.escape("'", buf);

        // buffer should contain the replacement character
        assertEquals("prefixX", buf.toString());
        // pointer must have been advanced by one (from 1 to 2)
        assertEquals(2, ts.pointer);
        // verify that the escape util received the correct arguments
        assertTrue(log.toString().contains("escapeChars='"));
        assertTrue(log.toString().contains("next=b"));
        assertTrue(log.toString().contains("pointer=2"));
    }
}
