/**
 * JUnit‑4 test suite for {@link OptionTokenizer}.
 *
 * The tests cover:
 * <ul>
 *   <li>raw option parsing (commas, whitespace trimming)</li>
 *   <li>quoted option parsing including escaped quote characters</li>
 *   <li>error handling for missing closing brace or quote</li>
 *   <li>the {@code emitOptionToken} side‑effects</li>
 *   <li>the {@code escape} helper method via a custom {@link IEscapeUtil}</li>
 * </ul>
 *
 * The real {@code TokenStream} class (part of Logback) contains package‑private
 * fields that the {@code OptionTokenizer} accesses directly (pattern,
 * patternLength, pointer, state).  In the test we instantiate a plain
 * {@code TokenStream} and use reflection to initialise those fields.
 */
package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.util.AsIsEscapeUtil;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static ch.qos.logback.core.CoreConstants.*;
import static ch.qos.logback.core.pattern.parser.TokenizerState.LITERAL_STATE;
import static org.junit.Assert.*;

public class OptionTokenizerTest {

    /** Helper that creates a {@link TokenStream} instance and injects the needed fields. */
    private TokenStream createTokenStream(String pattern, int pointerStart) throws Exception {
        TokenStream ts = new TokenStream(); // the real class has a public no‑arg ctor
        // The fields are package‑private in the real library; we set them via reflection.
        setField(ts, "pattern", pattern);
        setField(ts, "patternLength", pattern.length());
        setField(ts, "pointer", pointerStart);
        // Initialise a dummy state – the exact value does not matter for the tokenizer.
        setField(ts, "state", null);
        return ts;
    }

    /** Simple reflective field setter (used for the package‑private fields of TokenStream). */
    private void setField(Object target, String name, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    /** --------------------------------------------------------------------- **/
    /** 1. Raw, comma‑separated options – whitespace is trimmed. */
    @Test
    public void testRawOptionsParsing() throws Exception {
        String pattern = "option1 ,   option2,option3 }";
        // pointer must point to the character *after* the first one that we pass as firstChar
        TokenStream ts = createTokenStream(pattern, 1);
        OptionTokenizer tokenizer = new OptionTokenizer(ts);
        List<Token> tokens = new ArrayList<>();

        tokenizer.tokenize(pattern.charAt(0), tokens);

        assertEquals(1, tokens.size());
        Token optToken = tokens.get(0);
        assertEquals(Token.OPTION, optToken.getType());

        List<String> opts = optToken.getOptionsList();
        assertEquals(3, opts.size());
        assertEquals("option1", opts.get(0));
        assertEquals("option2", opts.get(1));
        assertEquals("option3", opts.get(2));

        // after successful tokenisation the token stream must be switched to LITERAL_STATE
        Field stateField = TokenStream.class.getDeclaredField("state");
        stateField.setAccessible(true);
        assertSame(LITERAL_STATE, stateField.get(ts));
    }

    /** --------------------------------------------------------------------- **/
    /** 2. Quoted options with escaped quote characters. */
    @Test
    public void testQuotedOptionWithEscapedQuote() throws Exception {
        // pattern: "opt\"ion",second}
        // The back‑slash is the escape character (CoreConstants.ESCAPE_CHAR)
        String pattern = "\"opt\\\"ion\",second}";
        TokenStream ts = createTokenStream(pattern, 1);
        OptionTokenizer tokenizer = new OptionTokenizer(ts);
        List<Token> tokens = new ArrayList<>();

        tokenizer.tokenize(pattern.charAt(0), tokens);

        assertEquals(1, tokens.size());
        Token optToken = tokens.get(0);
        List<String> opts = optToken.getOptionsList();
        assertEquals(2, opts.size());
        assertEquals("opt\"ion", opts.get(0));   // the escaped quote should be present
        assertEquals("second", opts.get(1));
    }

    /** --------------------------------------------------------------------- **/
    /** 3. Empty entries are ignored; whitespace before a real value is trimmed. */
    @Test
    public void testEmptyAndWhitespaceOptions() throws Exception {
        String pattern = "   ,   ,value1 , ,value2 }";
        TokenStream ts = createTokenStream(pattern, 1);
        OptionTokenizer tokenizer = new OptionTokenizer(ts);
        List<Token> tokens = new ArrayList<>();

        tokenizer.tokenize(pattern.charAt(0), tokens);

        assertEquals(1, tokens.size());
        List<String> opts = tokens.get(0).getOptionsList();
        // Only the non‑empty, trimmed values should appear
        assertEquals(2, opts.size());
        assertEquals("value1", opts.get(0));
        assertEquals("value2", opts.get(1));
    }

    /** --------------------------------------------------------------------- **/
    /** 4. Missing closing brace must raise a ScanException. */
    @Test(expected = ScanException.class)
    public void testMissingClosingBraceThrows() throws Exception {
        String pattern = "opt1,opt2"; // no '}'
        TokenStream ts = createTokenStream(pattern, 1);
        OptionTokenizer tokenizer = new OptionTokenizer(ts);
        List<Token> tokens = new ArrayList<>();

        // Expect ScanException because the pattern ends without a right curly brace.
        tokenizer.tokenize(pattern.charAt(0), tokens);
    }

    /** --------------------------------------------------------------------- **/
    /** 5. Unterminated quoted option also results in ScanException. */
    @Test(expected = ScanException.class)
    public void testUnterminatedQuoteThrows() throws Exception {
        String pattern = "\"unclosed,still";
        TokenStream ts = createTokenStream(pattern, 1);
        OptionTokenizer tokenizer = new OptionTokenizer(ts);
        List<Token> tokens = new ArrayList<>();

        tokenizer.tokenize(pattern.charAt(0), tokens);
    }

    /** --------------------------------------------------------------------- **/
    /** 6. Direct test of emitOptionToken – it must add a token and set state. */
    @Test
    public void testEmitOptionToken() throws Exception {
        TokenStream ts = createTokenStream("", 0);
        OptionTokenizer tokenizer = new OptionTokenizer(ts);
        List<Token> tokens = new ArrayList<>();
        List<String> opts = new ArrayList<>();
        opts.add("a");
        opts.add("b");

        tokenizer.emitOptionToken(tokens, opts);

        assertEquals(1, tokens.size());
        Token t = tokens.get(0);
        assertEquals(Token.OPTION, t.getType());
        assertEquals(opts, t.getOptionsList());

        // verify the state switch
        Field stateField = TokenStream.class.getDeclaredField("state");
        stateField.setAccessible(true);
        assertSame(LITERAL_STATE, stateField.get(ts));
    }

    /** --------------------------------------------------------------------- **/
    /** 7. Verify that the escape helper forwards the correct parameters
     *  to a custom {@link IEscapeUtil}. */
    @Test
    public void testEscapeHelperInvokesEscapeUtil() throws Exception {
        // pattern: "'a\\'b',c}"
        // The first option is quoted with single quotes and contains an escaped single quote.
        String pattern = "'a\\'b',c}";
        TokenStream ts = createTokenStream(pattern, 1);
        // custom escape util that records the arguments it receives
        RecordingEscapeUtil recordingUtil = new RecordingEscapeUtil();
        OptionTokenizer tokenizer = new OptionTokenizer(ts, recordingUtil);
        List<Token> tokens = new ArrayList<>();

        tokenizer.tokenize(pattern.charAt(0), tokens);

        // The recorded data should show that the escape util was called once,
        // with the quote character (') as the additional escape chars and the next
        // character being the quote itself.
        assertEquals(1, recordingUtil.calls.size());
        RecordingEscapeUtil.Call call = recordingUtil.calls.get(0);
        assertEquals(String.valueOf('\''), call.escapeChars);
        assertEquals('\'', call.nextChar);
        // The resulting option value must have the escaped quote interpreted literally.
        List<String> opts = tokens.get(0).getOptionsList();
        assertEquals(2, opts.size());
        assertEquals("a'b", opts.get(0)); // the escaped quote becomes a real quote
        assertEquals("c", opts.get(1));
    }

    /** --------------------------------------------------------------------- **/
    /** Helper {@link IEscapeUtil} implementation that records calls. */
    private static class RecordingEscapeUtil implements IEscapeUtil {
        static class Call {
            final String escapeChars;
            final StringBuffer buf;
            final char nextChar;
            final int pointer;

            Call(String escapeChars, StringBuffer buf, char nextChar, int pointer) {
                this.escapeChars = escapeChars;
                this.buf = new StringBuffer(buf); // snapshot
                this.nextChar = nextChar;
                this.pointer = pointer;
            }
        }

        final List<Call> calls = new ArrayList<>();

        @Override
        public void escape(String additionalEscapeChars, StringBuffer buf, char next, int pointer) {
            // Record the call parameters.
            calls.add(new Call(additionalEscapeChars, buf, next, pointer));
            // Mimic the default AsIsEscapeUtil behaviour: simply append the escaped char.
            buf.append(next);
        }
    }
}
