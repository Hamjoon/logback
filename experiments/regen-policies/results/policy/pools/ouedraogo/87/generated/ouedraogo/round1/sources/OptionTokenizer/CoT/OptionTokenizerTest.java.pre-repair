package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.util.AsIsEscapeUtil;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class OptionTokenizerTest {

    /** Simple {@link IEscapeUtil} that treats the escaped character as a literal. */
    private static class LiteralEscapeUtil implements IEscapeUtil {
        @Override
        public void escape(String escapeChars, StringBuffer buf, char next, int pointer) {
            // just append the escaped character – no special handling
            buf.append(next);
        }
    }

    /** Helper that creates a {@link TokenStream} and an {@link OptionTokenizer}
     *  for the given pattern. The stream is prepared so that the first character
     *  of the pattern is supplied as the {@code firstChar} argument to
     *  {@code tokenize}. */
    private OptionTokenizer createTokenizer(String pattern, IEscapeUtil escapeUtil) {
        TokenStream ts = new TokenStream();

        // The real TokenStream class contains these fields (package‑private);
        // they are set directly because the test resides in the same package.
        ts.pattern = pattern;
        ts.patternLength = pattern.length();
        ts.pointer = 1;                     // we will pass pattern.charAt(0) as firstChar
        ts.state = TokenizerState.OPTION_STATE; // initial state is not important for the test

        return new OptionTokenizer(ts, escapeUtil);
    }

    /** Extract and list of all public (package‑private) methods of OptionTokenizer */
    // 1. void tokenize(char firstChar, List<Token> tokenList) throws ScanException
    // 2. void emitOptionToken(List<Token> tokenList, List<String> optionList)
    // 3. void escape(String escapeChars, StringBuffer buf)

    /* --------------------------------------------------------------------- */
    /* Basic functionality tests                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testTokenizeSimpleCommaSeparatedOptions() throws Exception {
        String pattern = "abc,def}";
        OptionTokenizer tokenizer = createTokenizer(pattern, new AsIsEscapeUtil());

        List<Token> tokenList = new ArrayList<>();
        tokenizer.tokenize(pattern.charAt(0), tokenList);

        assertThat(tokenList, hasSize(1));
        Token token = tokenList.get(0);
        assertEquals(Token.OPTION, token.getType());
        assertThat(token.getOptionsList(), contains("abc", "def"));
    }

    @Test
    public void testTokenizeQuotedOptionRetainsComma() throws Exception {
        String pattern = "'a,b',c}";
        OptionTokenizer tokenizer = createTokenizer(pattern, new AsIsEscapeUtil());

        List<Token> tokenList = new ArrayList<>();
        tokenizer.tokenize(pattern.charAt(0), tokenList);

        assertThat(tokenList, hasSize(1));
        Token token = tokenList.get(0);
        assertEquals(Token.OPTION, token.getType());
        assertThat(token.getOptionsList(), contains("a,b", "c"));
    }

    @Test
    public void testTokenizeDoubleQuotedOptionRetainsComma() throws Exception {
        String pattern = "\"x,y\",z}";
        OptionTokenizer tokenizer = createTokenizer(pattern, new AsIsEscapeUtil());

        List<Token> tokenList = new ArrayList<>();
        tokenizer.tokenize(pattern.charAt(0), tokenList);

        assertThat(tokenList, hasSize(1));
        Token token = tokenList.get(0);
        assertEquals(Token.OPTION, token.getType());
        assertThat(token.getOptionsList(), contains("x,y", "z"));
    }

    @Test
    public void testTokenizeEscapedQuoteInsideSingleQuotes() throws Exception {
        // pattern: 'a\'b',c}
        // The backslash should escape the single quote, resulting in option "a'b"
        String pattern = "'a\\'b',c}";
        OptionTokenizer tokenizer = createTokenizer(pattern, new LiteralEscapeUtil());

        List<Token> tokenList = new ArrayList<>();
        tokenizer.tokenize(pattern.charAt(0), tokenList);

        assertThat(tokenList, hasSize(1));
        Token token = tokenList.get(0);
        assertEquals(Token.OPTION, token.getType());
        assertThat(token.getOptionsList(), contains("a'b", "c"));
    }

    @Test
    public void testTokenizeEmptyOptionList() throws Exception {
        String pattern = "}";
        OptionTokenizer tokenizer = createTokenizer(pattern, new AsIsEscapeUtil());

        List<Token> tokenList = new ArrayList<>();
        tokenizer.tokenize(pattern.charAt(0), tokenList);

        assertThat(tokenList, hasSize(1));
        Token token = tokenList.get(0);
        assertEquals(Token.OPTION, token.getType());
        assertTrue(token.getOptionsList().isEmpty());
    }

    @Test
    public void testTokenizeTrimsWhitespaceAroundOptions() throws Exception {
        String pattern = "  abc  ,  def   }";
        OptionTokenizer tokenizer = createTokenizer(pattern, new AsIsEscapeUtil());

        List<Token> tokenList = new ArrayList<>();
        tokenizer.tokenize(pattern.charAt(0), tokenList);

        assertThat(tokenList, hasSize(1));
        Token token = tokenList.get(0);
        assertEquals(Token.OPTION, token.getType());
        assertThat(token.getOptionsList(), contains("abc", "def"));
    }

    /* --------------------------------------------------------------------- */
    /* Edge‑case and exception handling tests                               */
    /* --------------------------------------------------------------------- */

    @Test(expected = ScanException.class)
    public void testTokenizeMissingClosingBraceThrowsException() throws Exception {
        // No closing '}'
        String pattern = "abc,def";
        OptionTokenizer tokenizer = createTokenizer(pattern, new AsIsEscapeUtil());

        List<Token> tokenList = new ArrayList<>();
        tokenizer.tokenize(pattern.charAt(0), tokenList);
        // Expect ScanException
    }

    @Test(expected = ScanException.class)
    public void testTokenizeUnclosedQuoteThrowsException() throws Exception {
        // Opening quote without matching closing quote and no '}'
        String pattern = "'unclosed";
        OptionTokenizer tokenizer = createTokenizer(pattern, new AsIsEscapeUtil());

        List<Token> tokenList = new ArrayList<>();
        tokenizer.tokenize(pattern.charAt(0), tokenList);
        // Expect ScanException because EOF is reached while in QUOTED_COLLECTING_STATE
    }

    @Test
    public void testEscapeMethodDoesNothingWhenAtEndOfPattern() throws Exception {
        // The escape method is internal; we invoke it indirectly by feeding a pattern
        // that ends with an escape character just before the closing brace.
        // The implementation checks pointer < patternLength before reading the next char,
        // therefore no exception should be thrown.
        String pattern = "'a\\'}";
        // The escape char '\' appears right before the closing quote; the next character
        // is the quote itself, which will be processed normally.
        OptionTokenizer tokenizer = createTokenizer(pattern, new LiteralEscapeUtil());

        List<Token> tokenList = new ArrayList<>();
        tokenizer.tokenize(pattern.charAt(0), tokenList);

        // The escaped quote should become a literal quote inside the option.
        Token token = tokenList.get(0);
        assertEquals(Token.OPTION, token.getType());
        assertThat(token.getOptionsList(), contains("a'", "")); // second option is empty after the comma (none)
    }

    /* --------------------------------------------------------------------- */
    /* Direct tests of the helper methods (emitOptionToken & escape)         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEmitOptionTokenAddsOptionTokenAndChangesState() {
        TokenStream ts = new TokenStream();
        ts.pattern = "";
        ts.patternLength = 0;
        ts.pointer = 0;
        ts.state = TokenizerState.OPTION_STATE;

        OptionTokenizer tokenizer = new OptionTokenizer(ts, new AsIsEscapeUtil());

        List<Token> tokenList = new ArrayList<>();
        List<String> options = new ArrayList<>();
        options.add("one");
        options.add("two");

        tokenizer.emitOptionToken(tokenList, options);

        assertThat(tokenList, hasSize(1));
        Token token = tokenList.get(0);
        assertEquals(Token.OPTION, token.getType());
        assertThat(token.getOptionsList(), contains("one", "two"));
        assertEquals(TokenizerState.LITERAL_STATE, ts.state);
    }

    @Test
    public void testEscapeAppendsEscapedCharacter() {
        String pattern = "X}";
        TokenStream ts = new TokenStream();
        ts.pattern = pattern;
        ts.patternLength = pattern.length();
        ts.pointer = 0; // pointer points to the character after the ESCAPE_CHAR we will feed
        // we will invoke escape directly, simulating that the ESCAPE_CHAR has been read
        OptionTokenizer tokenizer = new OptionTokenizer(ts, new LiteralEscapeUtil());

        StringBuffer buf = new StringBuffer("a");
        // Simulate that the next character to be escaped is 'X'
        tokenizer.escape("'", buf);
        // After escape, buffer should contain "aX"
        assertEquals("aX", buf.toString());
    }
}
