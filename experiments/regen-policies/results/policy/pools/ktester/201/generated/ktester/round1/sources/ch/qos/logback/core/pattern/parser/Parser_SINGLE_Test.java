package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.spi.ScanException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.*;

@ExtendWith(MockitoExtension.class)
class Parser_SINGLE_Test {

    /**
     * The integer value that represents a keyword token in the current Logback version.
     */
    private static final int KEYWORD = getTokenConstant("KEYWORD");

    /**
     * Creates a spy of {@link Parser} whose token‑reading methods are backed by the
     * supplied {@code tokenSequence}. The spy uses an {@link AtomicInteger}
     * to emulate the internal pointer behaviour expected by {@code SINGLE()}.
     *
     * @param tokenSequence the ordered list of tokens the parser should see
     * @return a {@link Parser} spy ready for testing
     */
//     private Parser<Object> createParserSpy(List<Token> tokenSequence) {
//         // a real Parser instance – we use an empty pattern because the constructor
//         // requires a non‑null argument
//         Parser<Object> realParser = new Parser<Object>("");
//         // spy so we can stub the token‑navigation methods
//         Parser<Object> parser = Mockito.spy(realParser);
//         // shared mutable index that mimics the parser's pointer
//         AtomicInteger idx = new AtomicInteger(0);
//         // stub getNextToken(): return current token and advance the index
//         doAnswer(invocation -> {
//             int i = idx.getAndIncrement();
//             return (i < tokenSequence.size()) ? tokenSequence.get(i) : null;
//         }).when(parser).getNextToken();
//         // stub advanceTokenPointer(): simply move the index one step forward
//         doAnswer(invocation -> {
//             idx.incrementAndGet();
//             return null;
//         }).when(parser).advanceTokenPointer();
//         return parser;
//     }

    /**
     * Creates a mock {@link Token} with the given characteristics.
     *
     * @param type   token type (e.g. {@link Token#OPTION})
     * @param value  token textual value (may be {@code null})
     * @param options list returned by {@code getOptionsList()} (may be {@code null})
     * @return a Mockito mock of {@link Token}
     */
    private Token mockToken(int type, String value, List<String> options) {
        Token token = mock(Token.class);
        when(token.getType()).thenReturn(type);
        when(token.getValue()).thenReturn(value);
        // only OPTION tokens are asked for an options list
        when(token.getOptionsList()).thenReturn(options);
        return token;
    }

    private static Stream<Arguments> branchingProvider() {
        Token kwAlpha = mock(Token.class);
        when(kwAlpha.getType()).thenReturn(KEYWORD);
        when(kwAlpha.getValue()).thenReturn("alpha");
        when(kwAlpha.getOptionsList()).thenReturn(null);
        Token kwBeta = mock(Token.class);
        when(kwBeta.getType()).thenReturn(KEYWORD);
        when(kwBeta.getValue()).thenReturn("beta");
        when(kwBeta.getOptionsList()).thenReturn(null);
        Token opt = mock(Token.class);
        when(opt.getType()).thenReturn(Token.OPTION);
        when(opt.getValue()).thenReturn("opt");
        when(opt.getOptionsList()).thenReturn(Arrays.asList("a", "b"));
        Token lit = mock(Token.class);
        when(lit.getType()).thenReturn(Token.LITERAL);
        when(lit.getValue()).thenReturn("literal");
        when(lit.getOptionsList()).thenReturn(null);
        return Stream.of(// case 1 – no following token
        Arguments.of(Collections.singletonList(kwAlpha), "alpha", null), // case 2 – following token not OPTION
        Arguments.of(Arrays.asList(kwBeta, lit), "beta", null), // case 3 – following token is OPTION
        Arguments.of(Arrays.asList(kwAlpha, opt), "alpha", Arrays.asList("a", "b")));
    }

    /**
     * Reflectively obtain the integer value of a static field in {@link Token}.
     */
    private static int getTokenConstant(String fieldName) {
        try {
            java.lang.reflect.Field f = Token.class.getField(fieldName);
            return f.getInt(null);
        } catch (Exception e) {
            // If the field is not present we return a sentinel that will not match
            // any real token type.  The tests that rely on the constant will then
            // fail, making the missing constant obvious.
            return -1;
        }
    }

    /**
     * Verify that {@code SINGLE()} correctly creates a {@link SimpleKeywordNode}
     * when the token stream contains only a simple keyword token.
     */
    @Test
    void singleKeywordWithoutOption() throws ScanException {
        // pattern "%xyz" → a single SIMPLE_KEYWORD token with value "xyz"
        Parser<Object> parser = new Parser<Object>("%xyz");
        // Directly invoke the package‑private method
        FormattingNode node = parser.SINGLE();
        assertTrue(node instanceof SimpleKeywordNode, "Returned node should be a SimpleKeywordNode");
        SimpleKeywordNode keywordNode = (SimpleKeywordNode) node;
        assertEquals("xyz", keywordNode.getValue(), "Keyword value should match the token value");
        assertNull(keywordNode.getOptions(), "Options list should be null when no OPTION token is present");
        assertNull(keywordNode.getNext(), "Next node should be null for a solitary keyword");
    }

    /**
     * Verify that {@code SINGLE()} correctly attaches an option list when the
     * token stream contains a SIMPLE_KEYWORD token followed by an OPTION token.
     */
    @Test
    void singleKeywordWithOption() throws ScanException {
        // pattern "%xyz{x}" → SIMPLE_KEYWORD token "xyz" followed by OPTION token with list ["x"]
        Parser<Object> parser = new Parser<Object>("%xyz{x}");
        FormattingNode node = parser.SINGLE();
        assertTrue(node instanceof SimpleKeywordNode, "Returned node should be a SimpleKeywordNode");
        SimpleKeywordNode keywordNode = (SimpleKeywordNode) node;
        assertEquals("xyz", keywordNode.getValue(), "Keyword value should match the token value");
        List<String> options = keywordNode.getOptions();
        assertNotNull(options, "Options list should not be null when an OPTION token is present");
        assertEquals(1, options.size(), "Exactly one option should be present");
        assertEquals("x", options.get(0), "Option value should match the token option");
        assertNull(keywordNode.getNext(), "Next node should be null for a solitary keyword");
    }

    @Test
    @DisplayName("SINGLE – keyword followed by non‑OPTION token")
    void singleKeywordFollowedByNonOption() throws ScanException {
        Token kw = mockToken(KEYWORD, "beta", null);
        Token lit = mockToken(Token.LITERAL, "someLiteral", null);
        Parser<Object> parser = createParserSpy(Arrays.asList(kw, lit));
        FormattingNode node = parser.SINGLE();
        assertTrue(node instanceof SimpleKeywordNode);
        SimpleKeywordNode skn = (SimpleKeywordNode) node;
        assertEquals("beta", skn.getValue());
        assertNull(skn.getOptions(), "Non‑OPTION token must not be treated as options");
    }

    @Test
    @DisplayName("SINGLE – keyword followed by OPTION token with values")
    void singleKeywordWithOptionList() throws ScanException {
        Token kw = mockToken(KEYWORD, "gamma", null);
        Token opt = mockToken(Token.OPTION, "opt", Arrays.asList("opt1", "opt2"));
        Parser<Object> parser = createParserSpy(Arrays.asList(kw, opt));
        FormattingNode node = parser.SINGLE();
        assertTrue(node instanceof SimpleKeywordNode);
        SimpleKeywordNode skn = (SimpleKeywordNode) node;
        assertEquals("gamma", skn.getValue());
        assertNotNull(skn.getOptions(), "Options list must be attached");
        assertEquals(Arrays.asList("opt1", "opt2"), skn.getOptions());
    }

    @Test
    @DisplayName("SINGLE – empty token list → NullPointerException")
    void singleEmptyTokenList() {
        Parser<Object> parser = createParserSpy(Collections.emptyList());
        assertThrows(NullPointerException.class, parser::SINGLE, "Calling SINGLE on an empty token stream should NPE (or ScanException)");
    }

    @Test
    @DisplayName("SINGLE – keyword token with empty string value")
    void singleKeywordEmptyValue() throws ScanException {
        Token kw = mockToken(KEYWORD, "", null);
        Parser<Object> parser = createParserSpy(Collections.singletonList(kw));
        FormattingNode node = parser.SINGLE();
        assertTrue(node instanceof SimpleKeywordNode);
        SimpleKeywordNode skn = (SimpleKeywordNode) node;
        assertEquals("", skn.getValue(), "Keyword value may be the empty string");
        assertNull(skn.getOptions());
    }

    @Test
    @DisplayName("SINGLE – OPTION token with empty options list")
    void singleOptionWithEmptyList() throws ScanException {
        Token kw = mockToken(KEYWORD, "alpha", null);
        Token opt = mockToken(Token.OPTION, "opt", Collections.emptyList());
        Parser<Object> parser = createParserSpy(Arrays.asList(kw, opt));
        FormattingNode node = parser.SINGLE();
        assertTrue(node instanceof SimpleKeywordNode);
        SimpleKeywordNode skn = (SimpleKeywordNode) node;
        assertEquals("alpha", skn.getValue());
        assertNotNull(skn.getOptions(), "Options list should be non‑null (empty)");
        assertTrue(skn.getOptions().isEmpty(), "Options list must be empty");
    }

    @Test
    @DisplayName("SINGLE – OPTION token with null options list")
    void singleOptionWithNullList() throws ScanException {
        Token kw = mockToken(KEYWORD, "beta", null);
        Token opt = mockToken(Token.OPTION, "opt", null);
        Parser<Object> parser = createParserSpy(Arrays.asList(kw, opt));
        FormattingNode node = parser.SINGLE();
        assertTrue(node instanceof SimpleKeywordNode);
        SimpleKeywordNode skn = (SimpleKeywordNode) node;
        assertEquals("beta", skn.getValue());
        assertNull(skn.getOptions(), "Options list should be null when OPTION token returns null");
    }

    @Test
    @DisplayName("SINGLE – multiple successive calls advance the pointer correctly")
    void singleMultipleCalls() throws ScanException {
        Token first = mockToken(KEYWORD, "first", null);
        Token opt = mockToken(Token.OPTION, "opt", Arrays.asList("x", "y"));
        Token second = mockToken(KEYWORD, "second", null);
        Parser<Object> parser = createParserSpy(Arrays.asList(first, opt, second));
        // first call – consumes keyword + option
        FormattingNode n1 = parser.SINGLE();
        assertTrue(n1 instanceof SimpleKeywordNode);
        SimpleKeywordNode skn1 = (SimpleKeywordNode) n1;
        assertEquals("first", skn1.getValue());
        assertEquals(Arrays.asList("x", "y"), skn1.getOptions());
        // second call – should see the remaining keyword token only
        FormattingNode n2 = parser.SINGLE();
        assertTrue(n2 instanceof SimpleKeywordNode);
        SimpleKeywordNode skn2 = (SimpleKeywordNode) n2;
        assertEquals("second", skn2.getValue());
        assertNull(skn2.getOptions());
    }

    @Test
    @DisplayName("SINGLE – getNextToken throws ScanException")
    void singleGetNextTokenThrows() throws ScanException {
        // use an empty pattern for the constructor
        Parser<Object> parser = Mockito.spy(new Parser<Object>(""));
        // make getNextToken throw the checked exception
        doThrow(new ScanException("synthetic")).when(parser).getNextToken();
        ScanException thrown = assertThrows(ScanException.class, parser::SINGLE, "ScanException from getNextToken must propagate");
        assertEquals("synthetic", thrown.getMessage());
    }

    @Test
    @DisplayName("SINGLE – keyword token with null value leads to NPE")
    void singleKeywordNullValue() {
        Token kw = mockToken(KEYWORD, null, null);
        Parser<Object> parser = createParserSpy(Collections.singletonList(kw));
        assertThrows(NullPointerException.class, parser::SINGLE, "Passing a null token value to SimpleKeywordNode should NPE");
    }

    @Test
    @DisplayName("SINGLE – OPTION token's getOptionsList throws RuntimeException")
    void singleOptionListThrows() {
        Token kw = mockToken(KEYWORD, "alpha", null);
        Token opt = mock(Token.class);
        when(opt.getType()).thenReturn(Token.OPTION);
        when(opt.getValue()).thenReturn("opt");
        // simulate exception when retrieving the options list
        when(opt.getOptionsList()).thenThrow(new RuntimeException("options broken"));
        Parser<Object> parser = createParserSpy(Arrays.asList(kw, opt));
        RuntimeException thrown = assertThrows(RuntimeException.class, parser::SINGLE, "RuntimeException from getOptionsList must propagate");
        assertEquals("options broken", thrown.getMessage());
    }

    @ParameterizedTest(name = "Branching case {index}")
    @MethodSource("branchingProvider")
    @DisplayName("SINGLE – parameterised branching scenarios")
    void singleBranchingParameterized(List<Token> tokens, String expectedValue, List<String> expectedOptions) throws ScanException {
        Parser<Object> parser = createParserSpy(tokens);
        FormattingNode node = parser.SINGLE();
        assertTrue(node instanceof SimpleKeywordNode);
        SimpleKeywordNode skn = (SimpleKeywordNode) node;
        assertEquals(expectedValue, skn.getValue());
        if (expectedOptions == null) {
            assertNull(skn.getOptions());
        } else {
            assertEquals(expectedOptions, skn.getOptions());
        }
    }
}