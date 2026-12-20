package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.util.AsIsEscapeUtil;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class OptionTokenizerTest {

    /** -----------------------------------------------------------------
     *  Helper to create a TokenStream with the required package‑private fields
     *  ----------------------------------------------------------------- */
    private TokenStream createTokenStream(String pattern) throws Exception {
        TokenStream ts = new TokenStream();

        // pattern (String)
        Field fPattern = TokenStream.class.getDeclaredField("pattern");
        fPattern.setAccessible(true);
        fPattern.set(ts, pattern);

        // patternLength (int)
        Field fLength = TokenStream.class.getDeclaredField("patternLength");
        fLength.setAccessible(true);
        fLength.setInt(ts, pattern.length());

        // pointer (int) – start at 0, the caller can change it later
        Field fPointer = TokenStream.class.getDeclaredField("pointer");
        fPointer.setAccessible(true);
        fPointer.setInt(ts, 0);

        // state (TokenizerState) – initialise with OPTION_STATE (any non‑null value)
        Field fState = TokenStream.class.getDeclaredField("state");
        fState.setAccessible(true);
        fState.set(ts, TokenizerState.OPTION_STATE);

        return ts;
    }

    /** -----------------------------------------------------------------
     *  Public methods of OptionTokenizer (package‑private visibility)
     *
     *  void tokenize(char firstChar, List<Token> tokenList) throws ScanException
     *  void emitOptionToken(List<Token> tokenList, List<String> optionList)
     *  void escape(String escapeChars, StringBuffer buf)
     *  ----------------------------------------------------------------- */

    /** -------------------------- BASIC TESTS -------------------------- */

    @Test
    public void testTokenizeSimpleRawOptions() throws Exception {
        String pattern = "option1,option2}";
        TokenStream ts = createTokenStream(pattern);
        // firstChar is the very first character of the pattern
        char firstChar = pattern.charAt(0);
        // move pointer to the second character (as the caller would have done)
        Field pointerField = TokenStream.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        pointerField.setInt(ts, 1);

        OptionTokenizer tokenizer = new OptionTokenizer(ts);
        List<Token> tokens = new ArrayList<>();

        tokenizer.tokenize(firstChar, tokens);

        assertThat(tokens, hasSize(1));
        Token optToken = tokens.get(0);
        assertEquals(Token.OPTION, optToken.getType());
        assertThat(optToken.getOptionsList(), contains("option1", "option2"));
        // state must be set to LITERAL_STATE by emitOptionToken
        Field stateField = TokenStream.class.getDeclaredField("state");
        stateField.setAccessible(true);
        assertEquals(TokenizerState.LITERAL_STATE, stateField.get(ts));
    }

    @Test
    public void testTokenizeQuotedOptionsWithDifferentQuotes() throws Exception {
        // mixture of double‑quoted and single‑quoted options
        String pattern = "\"opt 1\",'opt,2'}";
        TokenStream ts = createTokenStream(pattern);
        char firstChar = pattern.charAt(0);
        Field pointerField = TokenStream.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        pointerField.setInt(ts, 1);

        OptionTokenizer tokenizer = new OptionTokenizer(ts);
        List<Token> tokens = new ArrayList<>();

        tokenizer.tokenize(firstChar, tokens);

        assertThat(tokens, hasSize(1));
        Token optToken = tokens.get(0);
        assertEquals(Token.OPTION, optToken.getType());
        // quoted strings are not trimmed
        assertThat(optToken.getOptionsList(), contains("opt 1", "opt,2"));
    }

    @Test
    public void testEmitOptionTokenAddsTokenAndChangesState() throws Exception {
        TokenStream ts = createTokenStream("}");
        List<Token> tokenList = new ArrayList<>();
        List<String> opts = new ArrayList<>();
        opts.add("a");
        opts.add("b");

        OptionTokenizer tokenizer = new OptionTokenizer(ts);
        tokenizer.emitOptionToken(tokenList, opts);

        assertThat(tokenList, hasSize(1));
        Token token = tokenList.get(0);
        assertEquals(Token.OPTION, token.getType());
        assertThat(token.getOptionsList(), contains("a", "b"));

        // verify state transition
        Field stateField = TokenStream.class.getDeclaredField("state");
        stateField.setAccessible(true);
        assertEquals(TokenizerState.LITERAL_STATE, stateField.get(ts));
    }

    @Test
    public void testEscapeInvokesEscapeUtilWhenPointerIsInsidePattern() throws Exception {
        // pattern = "X" – one character after the escape char
        String pattern = "X";
        TokenStream ts = createTokenStream(pattern);
        // set pointer to 0 so that escape() will read the first (and only) char
        Field pointerField = TokenStream.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        pointerField.setInt(ts, 0);

        // custom EscapeUtil that records the call
        class RecordingEscapeUtil implements IEscapeUtil {
            String capturedEscapeChars;
            StringBuffer capturedBuf;
            char capturedNext;
            int capturedPointer;

            @Override
            public void escape(String additionalEscapeChars, StringBuffer buf, char next, int pointer) {
                this.capturedEscapeChars = additionalEscapeChars;
                this.capturedBuf = buf;
                this.capturedNext = next;
                this.capturedPointer = pointer;
                // simple behaviour: just append the next char
                buf.append(next);
            }
        }
        RecordingEscapeUtil recUtil = new RecordingEscapeUtil();

        OptionTokenizer tokenizer = new OptionTokenizer(ts, recUtil);
        StringBuffer sb = new StringBuffer("pre");
        tokenizer.escape("'", sb);

        // after escape, pointer should have been advanced by one (now 1)
        assertEquals(1, pointerField.getInt(ts));

        // Verify that the escape util received the correct parameters
        assertEquals("'", recUtil.capturedEscapeChars);
        assertEquals(sb, recUtil.capturedBuf);
        assertEquals('X', recUtil.capturedNext);
        assertEquals(1, recUtil.capturedPointer);
        // Buffer should now contain "preX"
        assertEquals("preX", sb.toString());
    }

    /** -------------------------- EDGE CASES -------------------------- */

    @Test
    public void testTokenizeEmptyOptionList() throws Exception {
        String pattern = "}";
        TokenStream ts = createTokenStream(pattern);
        // No first character (nothing before '}'), we still need to pass a dummy char.
        char firstChar = '}';
        // pointer already points after the dummy char (still 0 because we never consumed anything)
        OptionTokenizer tokenizer = new OptionTokenizer(ts);
        List<Token> tokens = new ArrayList<>();

        tokenizer.tokenize(firstChar, tokens);

        assertThat(tokens, hasSize(1));
        Token token = tokens.get(0);
        assertEquals(Token.OPTION, token.getType());
        // empty list
        assertTrue(token.getOptionsList().isEmpty());
    }

    @Test(expected = ScanException.class)
    public void testTokenizeMissingClosingBraceThrowsException() throws Exception {
        String pattern = "option1,option2";
        TokenStream ts = createTokenStream(pattern);
        char firstChar = pattern.charAt(0);
        Field pointerField = TokenStream.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        pointerField.setInt(ts, 1);

        OptionTokenizer tokenizer = new OptionTokenizer(ts);
        tokenizer.tokenize(firstChar, new ArrayList<>());
        // Expect ScanException because pattern ends without '}'
    }

    @Test(expected = ScanException.class)
    public void testTokenizeUnterminatedQuotedStringThrowsException() throws Exception {
        // Missing the closing quote before the right curly brace
        String pattern = "\"unterminated}";
        TokenStream ts = createTokenStream(pattern);
        char firstChar = pattern.charAt(0);
        Field pointerField = TokenStream.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        pointerField.setInt(ts, 1);

        OptionTokenizer tokenizer = new OptionTokenizer(ts);
        tokenizer.tokenize(firstChar, new ArrayList<>());
        // Expect ScanException due to unexpected end while in QUOTED_COLLECTING_STATE
    }

    @Test(expected = ScanException.class)
    public void testEscapeAtEndOfPatternThrowsExceptionLater() throws Exception {
        // Pattern ends right after an escape character inside a quoted string
        String pattern = "\"abc\\}";
        TokenStream ts = createTokenStream(pattern);
        char firstChar = pattern.charAt(0);
        Field pointerField = TokenStream.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        // after consuming first quote we are at index 1
        pointerField.setInt(ts, 1);

        OptionTokenizer tokenizer = new OptionTokenizer(ts);
        tokenizer.tokenize(firstChar, new ArrayList<>());
        // The tokenizer will reach the end while still in QUOTED_COLLECTING_STATE
        // resulting in a ScanException.
    }

    /** -------------------------- ADDITIONAL INTERNAL TESTS -------------------------- */

    @Test
    public void testEscapeDoesNothingWhenPointerAtEnd() throws Exception {
        String pattern = ""; // empty pattern – pointer == length
        TokenStream ts = createTokenStream(pattern);
        Field pointerField = TokenStream.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        pointerField.setInt(ts, 0); // pointer == patternLength

        // Use a spy‑like EscapeUtil that would fail the test if called
        class FailEscapeUtil implements IEscapeUtil {
            @Override
            public void escape(String additionalEscapeChars, StringBuffer buf, char next, int pointer) {
                fail("EscapeUtil should not be invoked when pointer == patternLength");
            }
        }

        OptionTokenizer tokenizer = new OptionTokenizer(ts, new FailEscapeUtil());
        StringBuffer sb = new StringBuffer("test");
        tokenizer.escape("'", sb);
        // No exception, buffer unchanged
        assertEquals("test", sb.toString());
    }
}
