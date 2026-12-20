package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.util.AsIsEscapeUtil;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static ch.qos.logback.core.CoreConstants.*;
import static ch.qos.logback.core.pattern.parser.TokenStream.TokenizerState;
import static org.junit.Assert.*;

public class OptionTokenizerTest {

    /**
     * Helper that creates a TokenStream instance with the supplied pattern.
     * The fields are package‑private, therefore they can be set directly from
     * this test class (which lives in the same package).
     */
    private TokenStream makeTokenStream(String pattern) {
        TokenStream ts = new TokenStream();
        ts.pattern = pattern;
        ts.patternLength = pattern.length();
        ts.pointer = 0;                 // will be advanced manually before tokenisation
        ts.state = TokenizerState.OPTION_STATE; // initial state – not important for the tests
        return ts;
    }

    /**
     * Utility that runs the tokenizer on a pattern and returns the first token
     * created (the method under test always creates exactly one token).
     */
    private Token runTokenizer(String pattern) throws ScanException {
        TokenStream ts = makeTokenStream(pattern);
        // The first character is supplied explicitly to {@code tokenize},
        // therefore we advance the pointer past it.
        char firstChar = pattern.charAt(0);
        ts.pointer = 1;

        OptionTokenizer tokenizer = new OptionTokenizer(ts);
        List<Token> tokens = new ArrayList<>();
        tokenizer.tokenize(firstChar, tokens);
        assertEquals(1, tokens.size());
        return tokens.get(0);
    }

    @Test
    public void testRawOptionsAreTrimmedAndSeparatedByComma() throws Exception {
        // pattern: foo,  bar }
        Token token = runTokenizer("foo,  bar}");
        List<String> options = token.getOptionsList();

        assertNotNull(options);
        assertEquals(2, options.size());
        assertEquals("foo", options.get(0));
        assertEquals("bar", options.get(1));
    }

    @Test
    public void testSingleQuotedOptionKeepsCommaInside() throws Exception {
        // pattern: 'a,b',c}
        Token token = runTokenizer("'a,b',c}");
        List<String> options = token.getOptionsList();

        assertEquals(2, options.size());
        assertEquals("a,b", options.get(0)); // comma is part of the quoted option
        assertEquals("c", options.get(1));
    }

    @Test
    public void testDoubleQuotedOptionWithEscapedQuote() throws Exception {
        // pattern: "a\"b",d}
        // In source code the backslash is the escape character (ESCAPE_CHAR)
        Token token = runTokenizer("\"a\\\"b\",d}");
        List<String> options = token.getOptionsList();

        assertEquals(2, options.size());
        // Expected value: a"b   (the escaped quote becomes a literal quote)
        assertEquals("a\"b", options.get(0));
        assertEquals("d", options.get(1));
    }

    @Test
    public void testWhitespaceIsIgnoredOutsideQuotes() throws Exception {
        // pattern:   foo   }
        Token token = runTokenizer("   foo   }");
        List<String> options = token.getOptionsList();

        assertEquals(1, options.size());
        assertEquals("foo", options.get(0));
    }

    @Test(expected = ScanException.class)
    public void testMissingRightBraceThrowsScanException() throws Exception {
        // pattern without the terminating '}'
        TokenStream ts = makeTokenStream("foo,bar");
        char firstChar = ts.pattern.charAt(0);
        ts.pointer = 1;
        OptionTokenizer tokenizer = new OptionTokenizer(ts);
        tokenizer.tokenize(firstChar, new ArrayList<>());
        // Expect ScanException
    }

    @Test(expected = ScanException.class)
    public void testUnterminatedQuoteThrowsScanException() throws Exception {
        // pattern: "abc   (no closing quote, no '}')
        TokenStream ts = makeTokenStream("\"abc");
        char firstChar = ts.pattern.charAt(0);
        ts.pointer = 1;
        OptionTokenizer tokenizer = new OptionTokenizer(ts);
        tokenizer.tokenize(firstChar, new ArrayList<>());
        // Expect ScanException because EOF is reached while still in QUOTED_COLLECTING_STATE
    }

    @Test
    public void testEmitOptionTokenAddsTokenAndChangesState() {
        TokenStream ts = makeTokenStream("ignored}");
        OptionTokenizer tokenizer = new OptionTokenizer(ts);
        List<Token> tokenList = new ArrayList<>();
        List<String> opts = new ArrayList<>();
        opts.add("one");
        opts.add("two");

        tokenizer.emitOptionToken(tokenList, opts);

        assertEquals(1, tokenList.size());
        Token token = tokenList.get(0);
        assertEquals(opts, token.getOptionsList());
        assertEquals(TokenizerState.LITERAL_STATE, ts.state);
    }

    @Test
    public void testEscapeAddsEscapedCharacterWhenInQuotedState() throws Exception {
        // pattern: "a\ b"}  (escape char before space)
        // Expected result: option "a b"
        Token token = runTokenizer("\"a\\ b\"}");
        List<String> options = token.getOptionsList();

        assertEquals(1, options.size());
        assertEquals("a b", options.get(0));
    }

    @Test
    public void testEscapeMethodWorksWithCustomEscapeUtil() throws Exception {
        // Build a custom EscapeUtil that records the parameters it receives.
        class RecordingEscapeUtil implements IEscapeUtil {
            String capturedEscapeChars;
            char capturedNext;
            int capturedPointer;

            @Override
            public void escape(String additionalEscapeChars, StringBuffer buf, char next, int pointer) {
                capturedEscapeChars = additionalEscapeChars;
                capturedNext = next;
                capturedPointer = pointer;
                // Mimic a simple escape: just append the character.
                buf.append(next);
            }
        }

        RecordingEscapeUtil recUtil = new RecordingEscapeUtil();

        // pattern: "x\y"} – we will invoke escape manually.
        TokenStream ts = makeTokenStream("\"x\\y\"}");
        char firstChar = ts.pattern.charAt(0); // opening quote
        ts.pointer = 1; // point to 'x'

        // Construct tokenizer with our custom util.
        OptionTokenizer tokenizer = new OptionTokenizer(ts, recUtil);
        List<Token> tokens = new ArrayList<>();

        // Run the tokenizer – it will hit the escape sequence.
        tokenizer.tokenize(firstChar, tokens);

        // Verify that the custom EscapeUtil was called with the correct arguments.
        assertEquals("\"", recUtil.capturedEscapeChars); // quoteChar is double quote
        assertEquals('y', recUtil.capturedNext);
        // pointer after reading the escaped character should be 4 (points after 'y')
        assertEquals(4, recUtil.capturedPointer);

        // The resulting token should contain the escaped value "xy".
        Token token = tokens.get(0);
        assertEquals(1, token.getOptionsList().size());
        assertEquals("xy", token.getOptionsList().get(0));
    }
}
