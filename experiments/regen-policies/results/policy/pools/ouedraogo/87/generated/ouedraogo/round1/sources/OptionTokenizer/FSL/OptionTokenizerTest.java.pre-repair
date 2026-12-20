package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.util.AsIsEscapeUtil;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static ch.qos.logback.core.CoreConstants.*;
import static ch.qos.logback.core.pattern.parser.Token.OPTION;
import static org.junit.Assert.*;

public class OptionTokenizerTest {

    /**
     * Helper to create a TokenStream that is fully initialised for the tests.
     */
    private TokenStream createTokenStream(String pattern) {
        TokenStream ts = new TokenStream();
        // TokenStream lives in the same package, therefore we can set package‑private fields directly.
        ts.pattern = pattern;
        ts.patternLength = pattern.length();
        ts.pointer = 0;               // will be moved by the test before calling {@code tokenize}
        ts.state = TokenizerState.OPTION_STATE;
        return ts;
    }

    /**
     * Simple unquoted options separated by commas and terminated by a right curly brace.
     */
    @Test
    public void testTokenize_UnquotedOptions() throws ScanException {
        String pattern = "foo,bar}";
        TokenStream ts = createTokenStream(pattern);
        // first character to feed into {@code tokenize}
        char first = pattern.charAt(0);
        // move pointer past the first character – this mimics the way the parser uses the method
        ts.pointer = 1;

        OptionTokenizer tokenizer = new OptionTokenizer(ts);
        List<Token> tokens = new ArrayList<>();

        tokenizer.tokenize(first, tokens);

        assertEquals(1, tokens.size());
        Token token = tokens.get(0);
        assertEquals(OPTION, token.getType());
        List<String> opts = token.getOptionsList();
        assertEquals(2, opts.size());
        assertEquals("foo", opts.get(0));
        assertEquals("bar", opts.get(1));
        // after emitting the token the TokenStream must be in LITERAL_STATE
        assertSame(TokenizerState.LITERAL_STATE, ts.state);
    }

    /**
     * Quoted option that contains a comma – the comma must be treated as part of the option,
     * not as a separator.
     */
    @Test
    public void testTokenize_QuotedOptionWithComma() throws ScanException {
        String pattern = "\"a,b\",c}";
        TokenStream ts = createTokenStream(pattern);
        char first = pattern.charAt(0);
        ts.pointer = 1;

        OptionTokenizer tokenizer = new OptionTokenizer(ts);
        List<Token> tokens = new ArrayList<>();

        tokenizer.tokenize(first, tokens);

        assertEquals(1, tokens.size());
        Token token = tokens.get(0);
        List<String> opts = token.getOptionsList();
        assertEquals(2, opts.size());
        assertEquals("a,b", opts.get(0)); // quote characters are stripped by the tokenizer
        assertEquals("c", opts.get(1));
    }

    /**
     * Quoted option that contains an escaped quote character.
     * The escape character is defined by {@code CoreConstants.ESCAPE_CHAR}
     * (normally a backslash). The escaped quote must appear in the resulting option.
     */
    @Test
    public void testTokenize_EscapedQuoteInsideQuotedOption() throws ScanException {
        // pattern: "a\"b",d}
        String pattern = "\"a\\\"b\",d}";
        TokenStream ts = createTokenStream(pattern);
        char first = pattern.charAt(0);
        ts.pointer = 1;

        OptionTokenizer tokenizer = new OptionTokenizer(ts);
        List<Token> tokens = new ArrayList<>();

        tokenizer.tokenize(first, tokens);

        assertEquals(1, tokens.size());
        Token token = tokens.get(0);
        List<String> opts = token.getOptionsList();
        assertEquals(2, opts.size());
        assertEquals("a\"b", opts.get(0)); // the escaped quote becomes a literal quote
        assertEquals("d", opts.get(1));
    }

    /**
     * Raw (unquoted) options are trimmed of surrounding whitespace.
     */
    @Test
    public void testTokenize_TrimWhitespace() throws ScanException {
        String pattern = "  foo  ,  bar   }";
        TokenStream ts = createTokenStream(pattern);
        char first = pattern.charAt(0);
        ts.pointer = 1;

        OptionTokenizer tokenizer = new OptionTokenizer(ts);
        List<Token> tokens = new ArrayList<>();

        tokenizer.tokenize(first, tokens);

        assertEquals(1, tokens.size());
        Token token = tokens.get(0);
        List<String> opts = token.getOptionsList();
        assertEquals(2, opts.size());
        assertEquals("foo", opts.get(0));
        assertEquals("bar", opts.get(1));
    }

    /**
     * When the pattern ends while the tokenizer is still inside a quoted section,
     * a {@link ScanException} must be thrown.
     */
    @Test(expected = ScanException.class)
    public void testTokenize_UnclosedQuoteThrowsException() throws ScanException {
        String pattern = "\"unclosed";
        TokenStream ts = createTokenStream(pattern);
        char first = pattern.charAt(0);
        ts.pointer = 1; // after the opening quote

        OptionTokenizer tokenizer = new OptionTokenizer(ts);
        List<Token> tokens = new ArrayList<>();

        // The call is expected to raise ScanException because there is no closing quote
        // and no terminating right‑curly brace.
        tokenizer.tokenize(first, tokens);
    }

    /**
     * Direct test of {@code emitOptionToken}. The method must add a token of type
     * {@code Token.OPTION} to the supplied list and set the {@code TokenStream} state
     * to {@code TokenizerState.LITERAL_STATE}.
     */
    @Test
    public void testEmitOptionToken() {
        TokenStream ts = createTokenStream("");
        OptionTokenizer tokenizer = new OptionTokenizer(ts);
        List<Token> tokenList = new ArrayList<>();
        List<String> options = new ArrayList<>();
        options.add("one");
        options.add("two");

        tokenizer.emitOptionToken(tokenList, options);

        assertEquals(1, tokenList.size());
        Token token = tokenList.get(0);
        assertEquals(OPTION, token.getType());
        assertEquals(options, token.getOptionsList());
        assertSame(TokenizerState.LITERAL_STATE, ts.state);
    }

    /**
     * Verify that the {@code escape} helper forwards the call to the supplied
     * {@link IEscapeUtil} implementation and correctly advances the pointer.
     */
    @Test
    public void testEscape_DelegatesToEscapeUtil() {
        // pattern contains an escaped character after the ESCAPE_CHAR
        String pattern = "x}";
        TokenStream ts = createTokenStream(pattern);
        // set the pointer to the position *after* the escape character – this mimics the state
        // inside {@code QUOTED_COLLECTING_STATE} when an ESCAPE_CHAR has been read.
        ts.pointer = 0; // ESCAPE_CHAR will be at index 0, next char ('x') at index 1

        // custom escape util that records the parameters it receives
        class RecordingEscapeUtil implements IEscapeUtil {
            String receivedChars = null;
            StringBuffer receivedBuf = null;
            char receivedNext;
            int receivedPointer;

            @Override
            public void escape(String additionalEscapeChars, StringBuffer buf, char next, int pointer) {
                this.receivedChars = additionalEscapeChars;
                this.receivedBuf = buf;
                this.receivedNext = next;
                this.receivedPointer = pointer;
                // simple behaviour: just append the escaped character
                buf.append(next);
            }
        }

        RecordingEscapeUtil recUtil = new RecordingEscapeUtil();

        // we need a tokenizer that uses our custom escape util
        OptionTokenizer tokenizer = new OptionTokenizer(ts, recUtil);
        StringBuffer buf = new StringBuffer("pre-");

        // invoke the private method via reflection (it is package‑private, so we can call it directly)
        tokenizer.escape("'", buf);

        // after the call the buffer must contain the escaped character
        assertEquals("pre-x", buf.toString());

        // the escape util must have been called with the expected arguments
        assertEquals("'", recUtil.receivedChars);
        assertSame(buf, recUtil.receivedBuf);
        assertEquals('x', recUtil.receivedNext);
        // pointer should now point *after* the escaped character (i.e., index 2)
        assertEquals(2, ts.pointer);
    }
}
