package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.util.AsIsEscapeUtil;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static ch.qos.logback.core.CoreConstants.*;
import static ch.qos.logback.core.pattern.parser.Token.OPTION;
import static org.junit.Assert.*;

public class OptionTokenizerTest {

    /** Helper to create a TokenStream with the required internal state set via reflection. */
    private TokenStream newTokenStream(String pattern, int pointer) throws Exception {
        TokenStream ts = new TokenStream();

        // pattern (String)
        Field fPattern = TokenStream.class.getDeclaredField("pattern");
        fPattern.setAccessible(true);
        fPattern.set(ts, pattern);

        // patternLength (int)
        Field fPatternLength = TokenStream.class.getDeclaredField("patternLength");
        fPatternLength.setAccessible(true);
        fPatternLength.setInt(ts, pattern.length());

        // pointer (int)
        Field fPointer = TokenStream.class.getDeclaredField("pointer");
        fPointer.setAccessible(true);
        fPointer.setInt(ts, pointer);

        // state (TokenizerState) – initialise with a dummy value, it will be overwritten by the tokenizer
        Field fState = TokenStream.class.getDeclaredField("state");
        fState.setAccessible(true);
        fState.set(ts, TokenizerState.OPTION_STATE);

        return ts;
    }

    /** Convenience to run the tokenizer and return the produced token. */
    private Token runTokenizer(String pattern, int startIndex) throws Exception {
        TokenStream ts = newTokenStream(pattern, startIndex + 1); // pointer points after the first char
        OptionTokenizer tokenizer = new OptionTokenizer(ts);
        List<Token> tokenList = new ArrayList<>();
        char firstChar = pattern.charAt(startIndex);
        tokenizer.tokenize(firstChar, tokenList);
        assertEquals(1, tokenList.size());
        return tokenList.get(0);
    }

    @Test
    public void testRawOptionsSeparatedByComma() throws Exception {
        // pattern: opt1,opt2}
        String pattern = "opt1,opt2}";
        Token token = runTokenizer(pattern, 0);
        assertEquals(OPTION, token.getType());
        List<String> opts = token.getOptionsList();
        assertEquals(2, opts.size());
        assertEquals("opt1", opts.get(0));
        assertEquals("opt2", opts.get(1));
    }

    @Test
    public void testRawOptionsWithWhitespaceTrimming() throws Exception {
        // pattern: "  opt1  ,   opt2   }"
        String pattern = "  opt1  ,   opt2   }";
        Token token = runTokenizer(pattern, 0);
        List<String> opts = token.getOptionsList();
        assertEquals(2, opts.size());
        assertEquals("opt1", opts.get(0));
        assertEquals("opt2", opts.get(1));
    }

    @Test
    public void testEmptyOptionListWhenImmediatelyClosed() throws Exception {
        // pattern: "}"
        String pattern = "}";
        Token token = runTokenizer(pattern, 0);
        List<String> opts = token.getOptionsList();
        assertTrue(opts.isEmpty());
    }

    @Test
    public void testSingleQuotedOptionWithEscapedQuote() throws Exception {
        // pattern: "'a\\'b'}"
        // Inside the single‑quoted string we escape the single quote with backslash.
        String pattern = "'a\\'b'}";
        Token token = runTokenizer(pattern, 0);
        List<String> opts = token.getOptionsList();
        assertEquals(1, opts.size());
        // The escaped quote should be part of the resulting option.
        assertEquals("a'b", opts.get(0));
    }

    @Test
    public void testDoubleQuotedOptionWithEscapedQuote() throws Exception {
        // pattern: "\"c\\\"d\"}"
        String pattern = "\"c\\\"d\"}";
        Token token = runTokenizer(pattern, 0);
        List<String> opts = token.getOptionsList();
        assertEquals(1, opts.size());
        assertEquals("c\"d", opts.get(0));
    }

    @Test
    public void testMixedQuotedAndRawOptions() throws Exception {
        // pattern: "raw,'quoted',\"double\"}"
        String pattern = "raw,'quoted',\"double\"}";
        Token token = runTokenizer(pattern, 0);
        List<String> opts = token.getOptionsList();
        assertEquals(3, opts.size());
        assertEquals("raw", opts.get(0));
        assertEquals("quoted", opts.get(1));
        assertEquals("double", opts.get(2));
    }

    @Test
    public void testUnexpectedEndWithoutClosingBrace() throws Exception {
        String pattern = "opt1,opt2";
        TokenStream ts = newTokenStream(pattern, 1); // start after first char 'o'
        OptionTokenizer tokenizer = new OptionTokenizer(ts);
        List<Token> tokenList = new ArrayList<>();
        try {
            tokenizer.tokenize(pattern.charAt(0), tokenList);
            fail("Expected ScanException because of missing closing brace");
        } catch (ScanException e) {
            assertEquals("Unexpected end of pattern string in OptionTokenizer", e.getMessage());
        }
    }

    @Test
    public void testUnexpectedEndInsideQuotedString() throws Exception {
        // pattern: "'unclosed"
        String pattern = "'unclosed";
        TokenStream ts = newTokenStream(pattern, 1); // pointer after first quote
        OptionTokenizer tokenizer = new OptionTokenizer(ts);
        List<Token> tokenList = new ArrayList<>();
        try {
            tokenizer.tokenize(pattern.charAt(0), tokenList);
            fail("Expected ScanException because quoted string is not closed");
        } catch (ScanException e) {
            assertEquals("Unexpected end of pattern string in OptionTokenizer", e.getMessage());
        }
    }

    @Test
    public void testEscapeMethodDirectly() throws Exception {
        // Validate that the escape method delegates correctly to AsIsEscapeUtil.
        String pattern = "a\\b}";
        TokenStream ts = newTokenStream(pattern, 2); // pointer positioned after the backslash
        OptionTokenizer tokenizer = new OptionTokenizer(ts, new AsIsEscapeUtil());

        // Prepare a buffer that already contains the character before the escape.
        StringBuffer buf = new StringBuffer("a");
        // The escape method should read the next character ('b') and append it.
        tokenizer.escape(String.valueOf('\'') /* dummy, not used by AsIsEscapeUtil */, buf);
        assertEquals("ab", buf.toString());
    }

    @Test
    public void testEmitOptionTokenSetsTokenizerState() throws Exception {
        String pattern = "opt}";
        TokenStream ts = newTokenStream(pattern, 1); // pointer after first character 'o'
        OptionTokenizer tokenizer = new OptionTokenizer(ts);
        List<Token> tokenList = new ArrayList<>();

        // Run tokenizer – it will eventually call emitOptionToken.
        tokenizer.tokenize(pattern.charAt(0), tokenList);

        // Verify that the token stream state has been set to LITERAL_STATE.
        Field fState = TokenStream.class.getDeclaredField("state");
        fState.setAccessible(true);
        Object state = fState.get(ts);
        assertEquals(TokenizerState.LITERAL_STATE, state);
    }
}
