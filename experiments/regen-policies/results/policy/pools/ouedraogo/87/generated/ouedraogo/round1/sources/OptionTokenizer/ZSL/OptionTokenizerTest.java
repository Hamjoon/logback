package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class OptionTokenizerTest {

    /**
     * Helper that creates a {@link TokenStream} instance and injects the required
     * package‑private fields via reflection.
     */
    private TokenStream createTokenStream(String pattern) throws Exception {
        TokenStream ts = new TokenStream();

        // pattern
        Field fPattern = TokenStream.class.getDeclaredField("pattern");
        fPattern.setAccessible(true);
        fPattern.set(ts, pattern);

        // patternLength
        Field fLen = TokenStream.class.getDeclaredField("patternLength");
        fLen.setAccessible(true);
        fLen.setInt(ts, pattern.length());

        // pointer – start at the first character (will be advanced by the tokenizer)
        Field fPtr = TokenStream.class.getDeclaredField("pointer");
        fPtr.setAccessible(true);
        fPtr.setInt(ts, 0);

        // state – initialise to OPTION_STATE (any value works, but OPTION_STATE mirrors real usage)
        Field fState = TokenStream.class.getDeclaredField("state");
        fState.setAccessible(true);
        fState.set(ts, TokenizerState.OPTION_STATE);

        return ts;
    }

    /**
     * Custom {@link IEscapeUtil} that simply appends the escaped character to the buffer
     * and records the escaped character for verification.
     */
    private static class RecordingEscapeUtil implements IEscapeUtil {
        final List<Character> escapedChars = new ArrayList<>();

        @Override
        public void escape(String escapeChars, StringBuffer buf, char next, int pointer) {
            // mimic “as‑is” behaviour – just add the character after the escape
            buf.append(next);
            escapedChars.add(next);
        }
    }

    @Test
    public void testRawOptionsParsing() throws Exception {
        // pattern = a,b,  c }
        String pattern = "a,b,  c}";
        TokenStream ts = createTokenStream(pattern);
        OptionTokenizer tokenizer = new OptionTokenizer(ts);

        List<Token> tokens = new ArrayList<>();
        char firstChar = pattern.charAt(0); // 'a'
        tokenizer.tokenize(firstChar, tokens);

        assertThat(tokens, hasSize(1));
        Token optToken = tokens.get(0);
        assertEquals(Token.OPTION, optToken.getType());

        List<String> opts = optToken.getOptionsList();
        assertThat(opts, contains("a", "b", "c"));
    }

    @Test
    public void testQuotedOptionWithEscapedQuote() throws Exception {
        // pattern = "a,\"b\\\"c\",d}"
        // The quoted part contains an escaped double‑quote.
        String pattern = "\"a,\\\"b\\\\\\\"c\\\"\",d}";
        // Explanation:
        //   \"   -> opening double quote
        //   a,\"b\\\"c\" -> inside the quoted string we have: a,"b\"c"
        //   \"   -> closing double quote
        //   ,d} -> second option (raw) and closing brace
        TokenStream ts = createTokenStream(pattern);
        RecordingEscapeUtil escapeUtil = new RecordingEscapeUtil();
        OptionTokenizer tokenizer = new OptionTokenizer(ts, escapeUtil);

        List<Token> tokens = new ArrayList<>();
        char firstChar = pattern.charAt(0); // opening double quote
        tokenizer.tokenize(firstChar, tokens);

        assertThat(tokens, hasSize(1));
        Token optToken = tokens.get(0);
        assertEquals(Token.OPTION, optToken.getType());

        List<String> opts = optToken.getOptionsList();
        // The first option should be the raw content inside the quotes, with the escaped quote kept.
        assertThat(opts, contains("a,\"b\\\"c\"", "d"));

        // Verify that our custom escape util was invoked for the escaped double‑quote.
        // The escaped character should be the double‑quote itself.
        assertThat(escapeUtil.escapedChars, contains('"'));
    }

    @Test
    public void testUnclosedQuoteThrowsScanException() throws Exception {
        // pattern missing the closing quote before the brace
        String pattern = "\"unclosed";
        TokenStream ts = createTokenStream(pattern);
        OptionTokenizer tokenizer = new OptionTokenizer(ts);

        List<Token> tokens = new ArrayList<>();
        char firstChar = pattern.charAt(0); // opening quote

        try {
            tokenizer.tokenize(firstChar, tokens);
            fail("Expected ScanException due to unclosed quote");
        } catch (ScanException e) {
            assertThat(e.getMessage(), containsString("Unexpected end of pattern string"));
        }
    }

    @Test
    public void testEmitOptionTokenChangesTokenizerState() throws Exception {
        TokenStream ts = createTokenStream("}");
        // initialise state to something other than LITERAL_STATE
        Field fState = TokenStream.class.getDeclaredField("state");
        fState.setAccessible(true);
        fState.set(ts, TokenizerState.OPTION_STATE);

        OptionTokenizer tokenizer = new OptionTokenizer(ts);
        List<Token> tokens = new ArrayList<>();
        List<String> opts = new ArrayList<>();
        opts.add("x");
        opts.add("y");

        tokenizer.emitOptionToken(tokens, opts);

        assertThat(tokens, hasSize(1));
        Token t = tokens.get(0);
        assertEquals(Token.OPTION, t.getType());
        assertEquals(opts, t.getOptionsList());

        // after emission the token stream state must be LITERAL_STATE
        TokenizerState stateAfter = (TokenizerState) fState.get(ts);
        assertEquals(TokenizerState.LITERAL_STATE, stateAfter);
    }

    @Test
    public void testEscapeMethodInvokesEscapeUtil() throws Exception {
        // pattern = "\"\\\"}"   – a quoted string that contains an escaped quote followed by a closing brace
        String pattern = "\"\\\"}";
        TokenStream ts = createTokenStream(pattern);
        RecordingEscapeUtil escapeUtil = new RecordingEscapeUtil();
        OptionTokenizer tokenizer = new OptionTokenizer(ts, escapeUtil);

        // Manually advance the pointer to the position *after* the opening quote
        // so that the next character read by OptionTokenizer is the ESCAPE_CHAR.
        Field fPtr = TokenStream.class.getDeclaredField("pointer");
        fPtr.setAccessible(true);
        // pointer is currently 0 (pointing at first char '"'), we need it to point at the escape char.
        fPtr.setInt(ts, 1); // now tokenStream.pointer points at '\\'

        List<Token> tokens = new ArrayList<>();
        // invoke the private escape method via reflection
        java.lang.reflect.Method escapeMethod = OptionTokenizer.class.getDeclaredMethod("escape", String.class, StringBuffer.class);
        escapeMethod.setAccessible(true);
        StringBuffer buf = new StringBuffer();

        // The quoteChar we are escaping is a double‑quote
        escapeMethod.invoke(tokenizer, "\"", buf);

        // The escape util should have been called once with the next character being a double‑quote.
        assertThat(escapeUtil.escapedChars, contains('"'));
        // The buffer should now contain the escaped double‑quote.
        assertEquals("\"", buf.toString());
    }
}
