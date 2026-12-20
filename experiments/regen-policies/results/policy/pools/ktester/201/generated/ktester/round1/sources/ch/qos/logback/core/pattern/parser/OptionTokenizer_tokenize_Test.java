package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.pattern.util.IEscapeUtil;

@ExtendWith(MockitoExtension.class)
class OptionTokenizer_tokenize_Test {

    /**
     * default opening character used by most tests (the opening brace)
     */
    private static final char DEFAULT_FIRST_CHAR = '{';

    /* --------------------------------------------------------------------- *
     * Helper concrete tokenizer that records emitted option lists.
     * --------------------------------------------------------------------- */
    private static class RecordingOptionTokenizer extends OptionTokenizer {

        /**
         * Captured option lists – one entry per call to {@code emitOptionToken}.
         */
        final List<List<String>> capturedOptionLists = new ArrayList<>();

        RecordingOptionTokenizer(TokenStream tokenStream) {
            super(tokenStream);
        }

        RecordingOptionTokenizer(TokenStream tokenStream, IEscapeUtil escapeUtil) {
            super(tokenStream, escapeUtil);
        }

        @Override
        void emitOptionToken(List<Token> tokenList, List<String> optionList) {
            // Record a copy of the option list for later assertions.
            capturedOptionLists.add(new ArrayList<>(optionList));
        }

        /**
         * Simple escape implementation used by most tests.
         * <p>
         * The real implementation would interpret escape sequences. For the
         * majority of test scenarios we only need to handle the case where a
         * quote character is escaped (e.g. {@code \'} or {@code \"}). In that
         * situation we append the quote character itself to the buffer.
         * </p>
         */
        @Override
        void escape(String escapeChars, StringBuffer buf) {
            // Append the quote character (the first character of {@code escapeChars})
            // – this mimics the behaviour of the real implementation for escaped quotes.
            if (escapeChars != null && !escapeChars.isEmpty()) {
                buf.append(escapeChars.charAt(0));
            }
        }
    }

    /**
     * Variant that performs a *no‑op* escape. Used for the test that expects a
     * backslash to be simply removed (i.e. {@code "ab"} from {@code "'a\\b'"}).
     */
    private static class NoOpEscapeTokenizer extends OptionTokenizer {

        final List<List<String>> capturedOptionLists = new ArrayList<>();

        NoOpEscapeTokenizer(TokenStream tokenStream) {
            super(tokenStream);
        }

        @Override
        void emitOptionToken(List<Token> tokenList, List<String> optionList) {
            capturedOptionLists.add(new ArrayList<>(optionList));
        }

        @Override
        void escape(String escapeChars, StringBuffer buf) {
            // Intentionally do nothing – the backslash is discarded.
        }
    }

    /**
     * Helper that runs {@code tokenize} on the supplied pattern and returns the
     * captured option list(s).
     *
     * @param pattern the full pattern string (must contain a terminating '}')
     * @return the list OptionTokenizer_tokenize_Testoption lists recorded by the tokenizer
     * @throws ScanException if the tokenizer throws one
     */
//     private List<List<String>> runTokenizer(String pattern) throws ScanException {
//         TokenStream tokenStream = new TokenStream(pattern);
//         // Position the pointer just after the supplied firstChar.
//         int idx = pattern.indexOf(firstChar);
//         if (idx == -1) {
//             // fallback – behave like the single‑argument version
//             idx = 0;
//         }
//         // point to the character following firstChar
//         tokenStream.pointer = idx + 1;
//         RecordingOptionTokenizer tokenizer = new RecordingOptionTokenizer(tokenStream);
//         List<Token> tokenList = new ArrayList<>();
//         tokenizer.tokenize(firstChar, tokenList);
//         return tokenizer.capturedOptionLists;
//     }

    @Test
    void testEmptyOption() throws ScanException {
        // Pattern consists only the closing brace – this should yield a
        // single empty option list.
        List<List<String>> captured = runTokenizer("}");
        assertEquals(1, captured.size(), "One emitOptionToken call expected");
        assertTrue(captured.get(0).isEmpty(), "Option list should be empty");
    }

    @Test
    void testSimpleOption() throws ScanException {
        // A single unquoted option ending with '}'
        List<List<String>> captured = runTokenizer("abc}");
        assertEquals(1, captured.size());
        List<String> opt = captured.get(0);
        assertEquals(1, opt.size());
        assertEquals("abc", opt.get(0));
    }

    @Test
    void testQuotedSingleOption() throws ScanException {
        // Single‑quoted option; the quotes themselves are not part of the value.
        List<List<String>> captured = runTokenizer("' xyz'}");
        assertEquals(1, captured.size());
        List<String> opt = captured.get(0);
        assertEquals(1, opt.size());
        assertEquals(" xyz", opt.get(0));
    }

    @Test
    void testQuotedDoubleOption() throws ScanException {
        // Double‑quoted option.
        List<List<String>> captured = runTokenizer("\"foo bar\"}");
        assertEquals(1, captured.size());
        List<String> opt = captured.get(0);
        assertEquals(1, opt.size());
        assertEquals("foo bar", opt.get(0));
    }

    @Test
    void testMultipleOptions() throws ScanException {
        // Two options separated by a comma.
        List<List<String>> captured = runTokenizer("a, b}");
        assertEquals(1, captured.size());
        List<String> opt = captured.get(0);
        assertEquals(2, opt.size());
        assertEquals("a", opt.get(0));
        assertEquals("b", opt.get(1));
    }

    @Test
    void testMixedQuotedAndRawOptions() throws ScanException {
        // Mixed quoted and raw options.
        List<List<String>> captured = runTokenizer("'first', second}");
        assertEquals(1, captured.size());
        List<String> opt = captured.get(0);
        assertEquals(2, opt.size());
        assertEquals("first", opt.get(0));
        assertEquals("second", opt.get(1));
    }

    @Test
    void testEscapedQuoteInsideQuotedOption() throws ScanException {
        // Quote character escaped inside a quoted option.
        // The pattern "'a\\'b'" means: a, backslash, escaped single quote, b
        // Our simple escape implementation will turn the sequence \' into a
        // literal quote character.
        List<List<String>> captured = runTokenizer("'a\\'b'}");
        assertEquals(1, captured.size());
        List<String> opt = captured.get(0);
        assertEquals(1, opt.size());
        // Expected value: a'b
        assertEquals("a'b", opt.get(0));
    }

    /**
     * ExpectingState – leading whitespace should be ignored.
     */
    @Test
    void testExpectingState_WhitespaceAndRawToken() throws ScanException {
        // pattern: " a}" (space then 'a' then '}')
        List<List<String>> captured = runTokenizer(" a}");
        assertEquals(1, captured.size(), "One token should be emitted");
        List<String> options = captured.get(0);
        assertEquals(1, options.size(), "Exactly one option expected");
        assertEquals("a", options.get(0), "Whitespace must be ignored");
    }

    /**
     * ExpectingState – a comma in this state is ignored.
     */
//     @Test
//     void testExpectingState_CommaSkipsAndRawToken() throws ScanException {
//         // firstChar is ',' but the pattern starts with a space.
//         List<List<String>> captured = runTokenizer(" ,b}", ',');
//         assertEquals(1, captured.size(), "One token should be emitted");
//         List<String> options = captured.get(0);
//         assertEquals(1, options.size(), "Exactly one option expected");
//         assertEquals("b", options.get(0), "Comma should be skipped");
//     }

    /**
     * ExpectingState – single‑quoted token.
     */
    @Test
    void testExpectingState_SingleQuoteQuotedToken() throws ScanException {
        List<List<String>> captured = runTokenizer("'x'}");
        assertEquals(1, captured.size());
        List<String> options = captured.get(0);
        assertEquals(1, options.size());
        assertEquals("x", options.get(0));
    }

    /**
     * ExpectingState – double‑quoted token with an escaped quote inside.
     */
    @Test
    void testExpectingState_DoubleQuoteWithEscape() throws ScanException {
        // Pattern: "\"y\\\"z\"}" => double‑quoted string y"z
        List<List<String>> captured = runTokenizer("\"y\\\"z\"}");
        assertEquals(1, captured.size());
        List<String> options = captured.get(0);
        assertEquals(1, options.size());
        assertEquals("y\"z", options.get(0));
    }

    /**
     * RAW_COLLECTING_STATE – commas split raw options.
     */
    @Test
    void testRawCollectingState_CommaSplitsOptions() throws ScanException {
        List<List<String>> captured = runTokenizer("opt1,opt2}");
        assertEquals(1, captured.size());
        List<String> options = captured.get(0);
        assertEquals(2, options.size());
        assertEquals("opt1", options.get(0));
        assertEquals("opt2", options.get(1));
    }

    /**
     * RAW_COLLECTING_STATE – closing brace ends token.
     */
    @Test
    void testRawCollectingState_CurlyRightEndsToken() throws ScanException {
        List<List<String>> captured = runTokenizer("val}");
        assertEquals(1, captured.size());
        List<String> options = captured.get(0);
        assertEquals(1, options.size());
        assertEquals("val", options.get(0));
    }

    /**
     * QUOTED_COLLECTING_STATE – missing closing quote should throw.
     */
    @Test
    void testQuotedCollectingState_UnclosedQuoteThrows() {
        TokenStream tokenStream = new TokenStream("'unclosed'");
        // Position the pointer after the opening quote (the first char is the quote)
        tokenStream.pointer = 1;
        RecordingOptionTokenizer tokenizer = new RecordingOptionTokenizer(tokenStream);
        // opening quote
        char firstChar = '\'';
        List<Token> tokenList = new ArrayList<>();
        ScanException ex = assertThrows(ScanException.class, () -> tokenizer.tokenize(firstChar, tokenList), "Expected ScanException for unclosed quote");
        assertEquals("Unexpected end of pattern string in OptionTokenizer", ex.getMessage());
    }

    /**
     * End‑of‑pattern while in EXPECTING_STATE – empty option list.
     */
    @Test
    void testEndOfPattern_ExpectingState_EmptyOption() throws ScanException {
        List<List<String>> captured = runTokenizer("}");
        assertEquals(1, captured.size());
        assertTrue(captured.get(0).isEmpty(), "Option list should be empty");
    }

    /**
     * End‑of‑pattern while in RAW_COLLECTING_STATE – emit last option.
     */
    @Test
    void testEndOfPattern_RawCollectingState_EmitLastOption() throws ScanException {
        List<List<String>> captured = runTokenizer("abc}");
        assertEquals(1, captured.size());
        List<String> options = captured.get(0);
        assertEquals(1, options.size());
        assertEquals("abc", options.get(0));
    }

    /**
     * End‑of‑pattern without a closing brace – should throw.
     */
    @Test
    void testEndOfPattern_MissingClosingBraceThrows() {
        TokenStream tokenStream = new TokenStream("abc");
        // simulate having read first char 'a'
        tokenStream.pointer = 1;
        RecordingOptionTokenizer tokenizer = new RecordingOptionTokenizer(tokenStream);
        char firstChar = 'a';
        List<Token> tokenList = new ArrayList<>();
        ScanException ex = assertThrows(ScanException.class, () -> tokenizer.tokenize(firstChar, tokenList), "Expected ScanException when pattern lacks closing brace");
        assertEquals("Unexpected end of pattern string in OptionTokenizer", ex.getMessage());
    }

    /**
     * QUOTED_COLLECTING_STATE – escape method is invoked and backslash is removed.
     */
    @Test
    void testQuotedCollectingState_EscapeMethodInvocation() throws ScanException {
        // Pattern: "'a\\b'}" – we expect "ab" after the backslash is discarded.
        TokenStream tokenStream = new TokenStream("'a\\b'}");
        // after the opening quote
        tokenStream.pointer = 1;
        NoOpEscapeTokenizer tokenizer = new NoOpEscapeTokenizer(tokenStream);
        // opening quote
        char firstChar = '\'';
        List<Token> tokenList = new ArrayList<>();
        tokenizer.tokenize(firstChar, tokenList);
        assertEquals(1, tokenizer.capturedOptionLists.size());
        List<String> options = tokenizer.capturedOptionLists.get(0);
        assertEquals(1, options.size());
        assertEquals("ab", options.get(0));
    }

    /**
     * Null tokenStream should result in a NullPointerException.
     */
    @Test
    void testNullTokenStream_ThrowsNullPointerException() {
        RecordingOptionTokenizer tokenizer = new RecordingOptionTokenizer(null);
        char firstChar = 'a';
        List<Token> tokenList = new ArrayList<>();
        assertThrows(NullPointerException.class, () -> tokenizer.tokenize(firstChar, tokenList), "Expected NPE when tokenStream is null");
    }
}