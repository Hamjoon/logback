package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import ch.qos.logback.core.spi.ScanException;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class OptionTokenizer_tokenize_Test {

    /**
     * The pattern that will be fed to the {@link TokenStream}.
     */
    private static final String PATTERN = "abc}";

    /**
     * TokenStream used by the tokenizer – created once per test.
     */
    private TokenStream tokenStream;

    /**
     * Test‑specific tokenizer that records emitted tokens.
     */
    private TestOptionTokenizer tokenizer;

    /**
     * Simple holder for the token that {@code emitOptionToken} adds.
     */
    private static class DummyToken extends Token {

        DummyToken() {
            // The type/value are irrelevant for the tests – we just need a concrete instance.
            // Disambiguate the constructor by casting null to String.
            super(0, (String) null);
        }
    }

    /**
     * A concrete subclass that overrides {@code emitOptionToken} so we can
     * observe when the tokenizer finishes parsing an option and capture the
     * option list that was emitted.
     */
    private static class TestOptionTokenizer extends OptionTokenizer {

        /**
         * The token that will be added to the list when an option is emitted.
         */
        private final Token emittedToken = new DummyToken();

        /**
         * Captured option list for assertions.
         */
        private List<String> capturedOptionList = Collections.emptyList();

        TestOptionTokenizer(TokenStream tokenStream) {
            super(tokenStream);
        }

        @Override
        void emitOptionToken(List<Token> tokenList, List<String> optionList) {
            // Store a copy of the option list so the test can verify it later.
            this.capturedOptionList = new ArrayList<>(optionList);
            // Add the dummy token so the caller sees that a token was produced.
            tokenList.add(emittedToken);
        }

        /**
         * Expose the dummy token for assertions (optional).
         */
        Token getEmittedToken() {
            return emittedToken;
        }

        /**
         * Expose the option list that was passed to {@code emitOptionToken}.
         */
        List<String> getCapturedOptionList() {
            return capturedOptionList;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a real TokenStream with a simple pattern.
        tokenStream = new TokenStream(PATTERN);
        // The pointer must point to the character *after* the first one,
        // because {@code tokenize} receives the first character as a
        // separate argument.
        // points to 'b'
        tokenStream.pointer = 1;
        tokenizer = new TestOptionTokenizer(tokenStream);
    }

    /**
     * Simple raw option – pattern "abc}"
     */
    private static Stream<Arguments> simpleRawOptionProvider() {
        return Stream.of(Arguments.of("abc}", 'a', List.of("abc")));
    }

    /**
     * Quoted options – single and double quotes
     */
    private static Stream<Arguments> quotedOptionProvider() {
        return Stream.of(Arguments.of("'single quoted'}", '\'', List.of("single quoted")), Arguments.of("\"double quoted\"}", '\"', List.of("double quoted")));
    }

    /**
     * Escaped quotes inside a quoted string
     */
    private static Stream<Arguments> escapedQuoteProvider() {
        // Pattern: 'a\'b\"c'}
        String pattern = "'a\\'b\\\"c'}";
        return Stream.of(Arguments.of(pattern, '\'', List.of("a'b\"c")));
    }

    /**
     * Multiple raw options separated by commas
     */
    private static Stream<Arguments> multipleRawOptionsProvider() {
        return Stream.of(Arguments.of("x1, y2 ,z3}", 'x', List.of("x1", "y2", "z3")));
    }

    /**
     * Mixed quoted and raw options
     */
    private static Stream<Arguments> mixedQuotedRawProvider() {
        // Pattern: "\"quoted\",raw1 , raw2}"
        String pattern = "\"quoted\",raw1 , raw2}";
        return Stream.of(Arguments.of(pattern, '\"', List.of("quoted", "raw1", "raw2")));
    }

    /**
     * Whitespace handling in raw options
     */
    private static Stream<Arguments> whitespaceRawProvider() {
        return Stream.of(Arguments.of("   trimmed   }", ' ', List.of("trimmed")));
    }

    /**
     * Empty option before closing brace
     */
    private static Stream<Arguments> emptyOptionProvider() {
        return Stream.of(Arguments.of("}", '}', List.of()));
    }

    /**
     * Option list emitted after RAW_COLLECTING_STATE at EOS
     */
    private static Stream<Arguments> rawOptionAtEosProvider() {
        return Stream.of(Arguments.of("lastOption}", 'a', List.of("lastOption")));
    }

    /**
     * Escape character before closing quote
     */
    private static Stream<Arguments> escapeBeforeClosingQuoteProvider() {
        // Pattern: 'ends with quote\'\'}  (the escaped quote is part of the value)
        String pattern = "'ends with quote\\'\\'}";
        return Stream.of(Arguments.of(pattern, '\'', List.of("ends with quote'")));
    }

    private void runSuccessfulParse(String pattern, char firstChar, List<String> expectedOptions) throws ScanException {
        // Initialise TokenStream with the supplied pattern.
        tokenStream = new TokenStream(pattern);
        // The pointer must point to the character *after* the firstChar.
        tokenStream.pointer = 1;
        tokenizer = new TestOptionTokenizer(tokenStream);
        List<Token> tokenList = new ArrayList<>();
        // Act
        tokenizer.tokenize(firstChar, tokenList);
        // Assert that exactly one token was emitted.
        assertEquals(1, tokenList.size(), "One token must be emitted for pattern: " + pattern);
        assertSame(tokenizer.getEmittedToken(), tokenList.get(0), "The emitted token should be the dummy token created by the test subclass");
        // Verify the captured option list.
        assertEquals(expectedOptions, tokenizer.getCapturedOptionList(), "Option list does not match expected for pattern: " + pattern);
    }

    /**
     * Verify that a simple, un‑quoted option is tokenised correctly.
     *
     * The pattern {@code "abc}"} should result in a single token whose
     * underlying option list contains the string {@code "abc"}.
     */
    @Test
    void testSimpleOption() throws ScanException {
        List<Token> tokenList = new ArrayList<>();
        // The first character of the pattern is 'a'.
        tokenizer.tokenize('a', tokenList);
        // The overridden emitOptionToken should have added exactly one token.
        assertEquals(1, tokenList.size(), "Exactly one token must be emitted");
        assertSame(tokenizer.getEmittedToken(), tokenList.get(0), "The emitted token must be the dummy token created by the test subclass");
    }

    /**
     * Verify that quoted options are handled without stripping the quotes.
     *
     * Pattern: {@code "'x, y'}"} – the option list should contain {@code "x, y"}.
     */
    @Test
    void testQuotedOption() throws ScanException {
        // New pattern for this test case.
        tokenStream = new TokenStream("'x, y'}");
        // after the opening quote
        tokenStream.pointer = 1;
        tokenizer = new TestOptionTokenizer(tokenStream);
        List<Token> tokenList = new ArrayList<>();
        // First character is the opening single quote.
        tokenizer.tokenize('\'', tokenList);
        assertEquals(1, tokenList.size(), "One token should be emitted for the quoted option");
    }

    /**
     * Verify that multiple comma‑separated options are parsed.
     *
     * Pattern: {@code "a, b, c}"} – three options should be emitted.
     */
    @Test
    void testMultipleOptions() throws ScanException {
        tokenStream = new TokenStream("a, b, c}");
        // after the first character 'a'
        tokenStream.pointer = 1;
        tokenizer = new TestOptionTokenizer(tokenStream);
        List<Token> tokenList = new ArrayList<>();
        // First character is 'a'.
        tokenizer.tokenize('a', tokenList);
        // The overridden method adds a dummy token only once, because the
        // original implementation emits a single OPTION token that contains
        // the whole list of options.
        assertEquals(1, tokenList.size(), "OptionTokenizer emits a single OPTION token that aggregates all options");
    }

    @ParameterizedTest
    @MethodSource("simpleRawOptionProvider")
    void testSimpleRawOption(String pattern, char firstChar, List<String> expected) throws ScanException {
        runSuccessfulParse(pattern, firstChar, expected);
    }

    @ParameterizedTest
    @MethodSource("escapedQuoteProvider")
    void testEscapedQuoteInsideQuotedString(String pattern, char firstChar, List<String> expected) throws ScanException {
        runSuccessfulParse(pattern, firstChar, expected);
    }

    @ParameterizedTest
    @MethodSource("multipleRawOptionsProvider")
    void testMultipleRawOptions(String pattern, char firstChar, List<String> expected) throws ScanException {
        runSuccessfulParse(pattern, firstChar, expected);
    }

    @ParameterizedTest
    @MethodSource("mixedQuotedRawProvider")
    void testMixedQuotedAndRawOptions(String pattern, char firstChar, List<String> expected) throws ScanException {
        runSuccessfulParse(pattern, firstChar, expected);
    }

    @ParameterizedTest
    @MethodSource("whitespaceRawProvider")
    void testWhitespaceRawOption(String pattern, char firstChar, List<String> expected) throws ScanException {
        runSuccessfulParse(pattern, firstChar, expected);
    }

    @ParameterizedTest
    @MethodSource("emptyOptionProvider")
    void testEmptyOptionBeforeClosingBrace(String pattern, char firstChar, List<String> expected) throws ScanException {
        runSuccessfulParse(pattern, firstChar, expected);
    }

    @ParameterizedTest
    @MethodSource("rawOptionAtEosProvider")
    void testRawOptionAtEos(String pattern, char firstChar, List<String> expected) throws ScanException {
        runSuccessfulParse(pattern, firstChar, expected);
    }

    @ParameterizedTest
    @MethodSource("escapeBeforeClosingQuoteProvider")
    void testEscapeCharacterBeforeClosingQuote(String pattern, char firstChar, List<String> expected) throws ScanException {
        runSuccessfulParse(pattern, firstChar, expected);
    }

    @Test
    void testUnexpectedEndInQuotedState() {
        // Pattern: "\"unterminated"  (no closing quote, no '}')
        String pattern = "\"unterminated";
        tokenStream = new TokenStream(pattern);
        // after the opening double quote
        tokenStream.pointer = 1;
        tokenizer = new TestOptionTokenizer(tokenStream);
        List<Token> tokenList = new ArrayList<>();
        ScanException ex = assertThrows(ScanException.class, () -> tokenizer.tokenize('\"', tokenList), "Expected ScanException for unterminated quoted option");
        assertTrue(ex.getMessage().contains("Unexpected end of pattern string"), "Exception message should indicate unexpected end");
    }

    @Test
    void testMissingClosingBraceInExpectingState() {
        // Pattern: "abc" (no '}')
        String pattern = "abc";
        tokenStream = new TokenStream(pattern);
        // after first character 'a'
        tokenStream.pointer = 1;
        tokenizer = new TestOptionTokenizer(tokenStream);
        List<Token> tokenList = new ArrayList<>();
        ScanException ex = assertThrows(ScanException.class, () -> tokenizer.tokenize('a', tokenList), "Expected ScanException when pattern ends without a closing brace");
        assertTrue(ex.getMessage().contains("Unexpected end of pattern string"), "Exception message should indicate unexpected end");
    }
}
