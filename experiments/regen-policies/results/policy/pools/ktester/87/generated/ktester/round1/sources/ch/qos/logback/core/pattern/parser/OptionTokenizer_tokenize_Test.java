package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import ch.qos.logback.core.spi.ScanException;

@ExtendWith(MockitoExtension.class)
class OptionTokenizer_tokenize_Test {

    /**
     * Simple subclass that records the option strings passed to {@code emitOptionToken}.
     */
    private static class RecordingOptionTokenizer extends OptionTokenizer {

        /**
         * Captured option strings after a call to {@code tokenize}.
         */
        List<String> capturedOptions = new ArrayList<>();

        RecordingOptionTokenizer(TokenStream tokenStream) {
            super(tokenStream);
        }

        @Override
        void emitOptionToken(List<Token> tokenList, List<String> optionList) {
            // Record the options for later verification.
            capturedOptions = new ArrayList<>(optionList);
            // Add a dummy token so that callers see a token was produced.
            // The Token class does not have a no‑arg constructor; use the simplest
            // available constructor (int type). The actual type value is irrelevant
            // for the purpose of these tests.
            tokenList.add(new Token(0));
        }

        @Override
        void escape(String escapeChars, StringBuffer buf) {
            // The real implementation delegates to the injected escapeUtil.
            // For the purpose of these tests the default AsIsEscapeUtil works fine,
            // so we simply forward to the superclass implementation.
            super.escape(escapeChars, buf);
        }
    }

    /**
     * Helper that creates a {@link TokenStream} and positions its pointer correctly.
     */
    private TokenStream createTokenStream(String pattern, int pointer) throws Exception {
        TokenStream ts = new TokenStream(pattern);
        // TokenStream.pointer is package‑private; set it via reflection.
        Field pointerField = TokenStream.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        pointerField.setInt(ts, pointer);
        return ts;
    }

    /**
     * Executes {@code tokenize} and returns the captured option strings.
     */
    private List<String> tokenize(String pattern, char firstChar, int pointerAfterFirst) throws Exception {
        TokenStream ts = createTokenStream(pattern, pointerAfterFirst);
        RecordingOptionTokenizer tokenizer = new RecordingOptionTokenizer(ts);
        List<Token> tokenList = new ArrayList<>();
        tokenizer.tokenize(firstChar, tokenList);
        // Ensure a token was emitted (the dummy token added in the subclass).
        assertEquals(1, tokenList.size(), "Exactly one token should be emitted");
        return tokenizer.capturedOptions;
    }

    @Test
    void tokenize_emptyOption_beforeClosingBrace() throws Exception {
        // Pattern is just "}" – the first character supplied to tokenize is the closing brace.
        String pattern = "}";
        List<String> options = tokenize(pattern, '}', 0);
        assertTrue(options.isEmpty(), "Empty option list expected when pattern is just '}'");
    }

    @Test
    void tokenize_simpleRawOption() throws Exception {
        // Pattern "abc}" – firstChar is 'a', pointer positioned at the second character.
        String pattern = "abc}";
        List<String> options = tokenize(pattern, 'a', 1);
        assertEquals(List.of("abc"), options);
    }

    @Test
    void tokenize_singleQuotedOption() throws Exception {
        // Pattern "'x'}" – firstChar is the opening single quote.
        String pattern = "'x'}";
        List<String> options = tokenize(pattern, '\'', 1);
        assertEquals(List.of("x"), options);
    }

    @Test
    void tokenize_doubleQuotedOptionWithEscapedQuote() throws Exception {
        // Pattern "\"x\\\"\"}" – firstChar is the opening double quote.
        String pattern = "\"x\\\"\"}";
        List<String> options = tokenize(pattern, '\"', 1);
        assertEquals(List.of("x\\\""), options);
    }

    @Test
    void tokenize_multipleOptionsSeparatedByComma() throws Exception {
        // Pattern "a,b}" – firstChar is 'a', pointer after it.
        String pattern = "a,b}";
        List<String> options = tokenize(pattern, 'a', 1);
        assertEquals(List.of("a", "b"), options);
    }

    @Test
    void tokenize_mixedQuotedAndRawOptions() throws Exception {
        // Pattern "'a', b}" – firstChar is the opening single quote.
        String pattern = "'a', b}";
        List<String> options = tokenize(pattern, '\'', 1);
        assertEquals(List.of("a", "b"), options);
    }

    @Test
    void tokenize_optionWithEscapedQuoteInsideSingleQuotes() throws Exception {
        // Pattern "'x\\''}" – firstChar is the opening single quote.
        String pattern = "'x\\''}";
        List<String> options = tokenize(pattern, '\'', 1);
        // The escape util used by OptionTokenizer (AsIsEscapeUtil) leaves the backslash
        // in the resulting string, matching the behaviour of the original Logback tests.
        assertEquals(List.of("x\\'"), options);
    }

    @Test
    void tokenize_unexpectedEndThrowsScanException() {
        // Pattern "abc" without a closing brace – should raise ScanException.
        String pattern = "abc";
        Exception exception = assertThrows(ScanException.class, () -> {
            // pointer after first character 'a'
            TokenStream ts = new TokenStream(pattern);
            // set pointer to 1 (after 'a')
            Field pointerField = TokenStream.class.getDeclaredField("pointer");
            pointerField.setAccessible(true);
            pointerField.setInt(ts, 1);
            RecordingOptionTokenizer tokenizer = new RecordingOptionTokenizer(ts);
            tokenizer.tokenize('a', new ArrayList<>());
        });
        assertTrue(exception.getMessage().contains("Unexpected end OptionTokenizer_tokenize_Testpattern string"));
    }

    @Test
    void testSimpleRawOption() throws Exception {
        // Pattern = "option1}"
        String pattern = "option1}";
        List<String> options = tokenize(pattern, 'o', 1);
        assertEquals(List.of("option1"), options, "Single raw option should be trimmed and emitted");
    }

    @Test
    void testMultipleRawOptions() throws Exception {
        // Pattern = "opt1,opt2}"
        String pattern = "opt1,opt2}";
        List<String> options = tokenize(pattern, 'o', 1);
        assertEquals(List.of("opt1", "opt2"), options, "Two raw options separated by a comma");
    }

    @Test
    void testWhitespaceTrimming() throws Exception {
        // Pattern = "  opt1  ,  opt2   }"
        String pattern = "  opt1  ,  opt2   }";
        List<String> options = tokenize(pattern, ' ', 1);
        assertEquals(List.of("opt1", "opt2"), options, "Whitespace around each option must be trimmed");
    }

    @Test
    void testSingleQuotedOptionWithCommas() throws Exception {
        // Pattern = "'opt,with,commas'}"
        String pattern = "'opt,with,commas'}";
        List<String> options = tokenize(pattern, '\'', 1);
        assertEquals(List.of("opt,with,commas"), options, "Commas inside single quotes must not split the option");
    }

    @Test
    void testDoubleQuotedOptionWithCommas() throws Exception {
        // Pattern = "\"val,ue\"}"
        String pattern = "\"val,ue\"}";
        List<String> options = tokenize(pattern, '\"', 1);
        assertEquals(List.of("val,ue"), options, "Commas inside double quotes must not split the option");
    }

    @Test
    void testEscapedQuoteInsideSingleQuotedOption() throws Exception {
        // Pattern = "'opt\\'s'}"
        String pattern = "'opt\\'s'}";
        List<String> options = tokenize(pattern, '\'', 1);
        // AsIsEscapeUtil keeps the backslash, so we expect "opt\\'s"
        assertEquals(List.of("opt\\'s"), options, "Escaped single quote should be retained with backslash");
    }

    @Test
    void testEscapedQuoteInsideDoubleQuotedOption() throws Exception {
        // Pattern = "\"val\\\"ue\"}"
        String pattern = "\"val\\\"ue\"}";
        List<String> options = tokenize(pattern, '\"', 1);
        // Expect backslash to be retained before the escaped double‑quote
        assertEquals(List.of("val\\\"ue"), options, "Escaped double quote should be retained with backslash");
    }

    @Test
    void testMixedRawAndQuotedOptions() throws Exception {
        // Pattern = "raw1,'quoted,part',raw2}"
        String pattern = "raw1,'quoted,part',raw2}";
        List<String> options = tokenize(pattern, 'r', 1);
        assertEquals(List.of("raw1", "quoted,part", "raw2"), options, "Combination of raw and quoted options must be parsed correctly");
    }

    @Test
    void testEmptyOptionBeforeClosingBrace() throws Exception {
        // Pattern = "}"
        String pattern = "}";
        List<String> options = tokenize(pattern, '}', 0);
        assertTrue(options.isEmpty(), "Empty option list expected when pattern is just '}'");
    }

    @Test
    void testLeadingCommasAndWhitespaceAreIgnored() throws Exception {
        // Pattern = ", ,opt}"
        String pattern = ", ,opt}";
        List<String> options = tokenize(pattern, ',', 1);
        assertEquals(List.of("opt"), options, "Leading commas and whitespace should be ignored");
    }

    @Test
    void testUnexpectedEndWithoutClosingBrace() {
        // Pattern = "option1" (no closing brace)
        String pattern = "option1";
        Exception exception = assertThrows(ScanException.class, () -> {
            TokenStream ts = createTokenStream(pattern, 1);
            RecordingOptionTokenizer tokenizer = new RecordingOptionTokenizer(ts);
            tokenizer.tokenize('o', new ArrayList<>());
        });
        assertTrue(exception.getMessage().contains("Unexpected end of pattern string"));
    }

    @Test
    void testUnexpectedEndInsideQuotedState() {
        // Pattern = "'unclosed" (single quote never closed)
        String pattern = "'unclosed";
        Exception exception = assertThrows(ScanException.class, () -> {
            TokenStream ts = createTokenStream(pattern, 1);
            RecordingOptionTokenizer tokenizer = new RecordingOptionTokenizer(ts);
            tokenizer.tokenize('\'', new ArrayList<>());
        });
        assertTrue(exception.getMessage().contains("Unexpected end of pattern string"));
    }

    @Test
    void testBackslashInRawOptionIsLiteral() throws Exception {
        // Pattern = "path\\to\\file}"
        String pattern = "path\\to\\file}";
        List<String> options = tokenize(pattern, 'p', 1);
        assertEquals(List.of("path\\to\\file"), options, "Backslashes in RAW_COLLECTING_STATE should be treated as literal characters");
    }

    @Test
    void testNullTokenListThrowsNPE() throws Exception {
        // Pattern = "option1}"
        String pattern = "option1}";
        TokenStream ts = createTokenStream(pattern, 1);
        RecordingOptionTokenizer tokenizer = new RecordingOptionTokenizer(ts);
        assertThrows(NullPointerException.class, () -> tokenizer.tokenize('o', null), "Passing a null tokenList should cause NullPointerException");
    }

    @Test
    void testImmutableTokenListThrowsUnsupportedOperationException() throws Exception {
        // Pattern = "option1}"
        String pattern = "option1}";
        TokenStream ts = createTokenStream(pattern, 1);
        RecordingOptionTokenizer tokenizer = new RecordingOptionTokenizer(ts);
        List<Token> immutableList = Collections.emptyList();
        assertThrows(UnsupportedOperationException.class, () -> tokenizer.tokenize('o', immutableList), "Using an immutable token list should cause UnsupportedOperationException");
    }

    @Test
    void testNullTokenStreamThrowsNPE() {
        // Construct tokenizer with a null TokenStream.
        RecordingOptionTokenizer tokenizer = new RecordingOptionTokenizer(null);
        // Pattern is irrelevant because we expect NPE before it is used.
        assertThrows(NullPointerException.class, () -> tokenizer.tokenize('o', new ArrayList<>()), "Null TokenStream should cause NullPointerException when accessed");
    }
}
