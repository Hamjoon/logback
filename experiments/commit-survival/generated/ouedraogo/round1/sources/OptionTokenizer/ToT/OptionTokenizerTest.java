package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class OptionTokenizerTest {

    /**
     * Helper to build a TokenStream with the internal fields initialised.
     */
    private TokenStream createTokenStream(String pattern) throws Exception {
        TokenStream ts = new TokenStream();

        // pattern
        Field patternField = TokenStream.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        patternField.set(ts, pattern);

        // patternLength
        Field lenField = TokenStream.class.getDeclaredField("patternLength");
        lenField.setAccessible(true);
        lenField.setInt(ts, pattern.length());

        // pointer – start after the first character (the one we will pass as firstChar)
        Field pointerField = TokenStream.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        pointerField.setInt(ts, 1);

        // state – initialise with any value, it will be overwritten by emitOptionToken
        Field stateField = TokenStream.class.getDeclaredField("state");
        stateField.setAccessible(true);
        stateField.set(ts, TokenizerState.OPTION_STATE);

        return ts;
    }

    /**
     * Simple escape util that just appends the next character to the buffer.
     * This mimics the behaviour of {@link AsIsEscapeUtil} for the purpose of the tests.
     */
    private static class SimpleEscapeUtil implements IEscapeUtil {
        @Override
        public void escape(String escapeChars, StringBuffer buf, char next, int pointer) {
            // simply add the character that follows the escape character
            buf.append(next);
        }
    }

    @Test
    public void testTokenize_RawOptions() throws Exception {
        // pattern = "option1,option2}"
        String pattern = "option1,option2}";
        TokenStream ts = createTokenStream(pattern);
        OptionTokenizer tokenizer = new OptionTokenizer(ts, new SimpleEscapeUtil());

        List<Token> tokenList = new ArrayList<>();
        // firstChar is the first character of the pattern
        tokenizer.tokenize(pattern.charAt(0), tokenList);

        assertEquals(1, tokenList.size());
        Token token = tokenList.get(0);
        assertEquals(Token.OPTION, token.getType());

        List<String> opts = token.getOptionsList();
        assertEquals(2, opts.size());
        assertEquals("option1", opts.get(0));
        assertEquals("option2", opts.get(1));

        // after emitting, the TokenStream must be in LITERAL_STATE
        Field stateField = TokenStream.class.getDeclaredField("state");
        stateField.setAccessible(true);
        assertEquals(TokenizerState.LITERAL_STATE, stateField.get(ts));
    }

    @Test
    public void testTokenize_QuotedOption_WithEscape() throws Exception {
        // pattern = "\"opt\\\"ion\",second}"
        // The quoted option contains an escaped double‑quote.
        String pattern = "\"opt\\\"ion\",second}";
        TokenStream ts = createTokenStream(pattern);
        OptionTokenizer tokenizer = new OptionTokenizer(ts, new SimpleEscapeUtil());

        List<Token> tokenList = new ArrayList<>();
        tokenizer.tokenize(pattern.charAt(0), tokenList);

        assertEquals(1, tokenList.size());
        Token token = tokenList.get(0);
        assertEquals(Token.OPTION, token.getType());

        List<String> opts = token.getOptionsList();
        assertEquals(2, opts.size());
        // The escaped double‑quote should be preserved in the first option.
        assertEquals("opt\"ion", opts.get(0));
        assertEquals("second", opts.get(1));
    }

    @Test
    public void testTokenize_UnclosedQuote_ThrowsException() throws Exception {
        // pattern = "\"unclosed"
        String pattern = "\"unclosed";
        TokenStream ts = createTokenStream(pattern);
        OptionTokenizer tokenizer = new OptionTokenizer(ts, new SimpleEscapeUtil());

        List<Token> tokenList = new ArrayList<>();
        try {
            tokenizer.tokenize(pattern.charAt(0), tokenList);
            fail("Expected ScanException due to missing closing quote");
        } catch (ScanException e) {
            assertTrue(e.getMessage().contains("Unexpected end of pattern string"));
        }
    }

    @Test
    public void testTokenize_MissingClosingBrace_ThrowsException() throws Exception {
        // pattern = "onlyOneOption"
        String pattern = "onlyOneOption";
        TokenStream ts = createTokenStream(pattern);
        OptionTokenizer tokenizer = new OptionTokenizer(ts, new SimpleEscapeUtil());

        List<Token> tokenList = new ArrayList<>();
        try {
            tokenizer.tokenize(pattern.charAt(0), tokenList);
            fail("Expected ScanException because pattern does not end with '}'");
        } catch (ScanException e) {
            assertTrue(e.getMessage().contains("Unexpected end of pattern string"));
        }
    }

    @Test
    public void testEmitOptionToken_ChangesTokenizerState() throws Exception {
        TokenStream ts = new TokenStream();

        // Initialise the internal fields we need.
        Field stateField = TokenStream.class.getDeclaredField("state");
        stateField.setAccessible(true);
        stateField.set(ts, TokenizerState.OPTION_STATE);

        List<Token> tokenList = new ArrayList<>();
        List<String> options = new ArrayList<>();
        options.add("a");
        options.add("b");

        OptionTokenizer tokenizer = new OptionTokenizer(ts, new SimpleEscapeUtil());
        tokenizer.emitOptionToken(tokenList, options);

        assertEquals(1, tokenList.size());
        Token token = tokenList.get(0);
        assertEquals(Token.OPTION, token.getType());
        assertEquals(options, token.getOptionsList());

        // Verify the TokenStream state was switched to LITERAL_STATE
        assertEquals(TokenizerState.LITERAL_STATE, stateField.get(ts));
    }

    @Test
    public void testEscape_ConsumesNextCharacter() throws Exception {
        // pattern = "x\\y}"
        // we will invoke escape directly (state will be QUOTED_COLLECTING_STATE in real parsing)
        String pattern = "x\\y}";
        TokenStream ts = createTokenStream(pattern);
        // Move pointer to the character after the backslash (the escape char)
        Field pointerField = TokenStream.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        // tokenStream.pointer currently points to index 1 (character '\\')
        // after we call escape we expect it to read the next character ('y')
        OptionTokenizer tokenizer = new OptionTokenizer(ts, new SimpleEscapeUtil());

        StringBuffer buf = new StringBuffer("x");
        tokenizer.escape(String.valueOf('\"'), buf); // escape chars not used by SimpleEscapeUtil

        // After escape, the buffer should contain "xy"
        assertEquals("xy", buf.toString());

        // pointer must have advanced by one (from 1 to 2)
        assertEquals(2, pointerField.getInt(ts));
    }
}
