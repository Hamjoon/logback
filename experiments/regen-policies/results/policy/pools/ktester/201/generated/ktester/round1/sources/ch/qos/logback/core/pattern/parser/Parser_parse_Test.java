package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ScanException;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.pattern.FormatInfo;

@ExtendWith(MockitoExtension.class)
class Parser_parse_Test {

    private Context context;

    @BeforeEach
    void setupBeforeEach() {
        // a fresh Context for each test – useful for status checking in some cases
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // nothing specific to clean up after each test
        context = null;
    }

    /**
     * Creates a {@link Parser} instance whose internal {@code tokenList}
     * is replaced by the supplied list. The parser is constructed with an
     * empty pattern string – the pattern itself is irrelevant because we
     * overwrite the token list immediately.
     *
     * @param tokens the token list the parser should work with
     * @return a ready‑to‑use {@link Parser}
     */
    private Parser<Object> parserWithTokens(List<Token> tokens) {
        Parser<Object> parser = new Parser<>("");
        parser.setContext(context);
        try {
            Field f = Parser.class.getDeclaredField("tokenList");
            f.setAccessible(true);
            f.set(parser, tokens);
        } catch (ReflectiveOperationException e) {
            fail("Failed to inject token list via reflection", e);
        }
        return parser;
    }

    /**
     * Shortcut for creating a mocked {@link Token}.
     *
     * @param type  token type
     * @param value token textual value
     * @return a Mockito mock configured with the given type/value
     */
//     private Token mockToken(Token.Type type, String value) {
//         Token t = mock(Token.class);
//         when(t.getType()).thenReturn(type);
//         when(t.getValue()).thenReturn(value);
//         return t;
//     }

//     static Stream<Arguments> basicDelegationProvider() {
//         // 1) literal token %msg  -> should become a FormattingNode (message converter)
//         Token literalMsg = mock(Token.class);
//         when(literalMsg.getType()).thenReturn(Token.Type.LITERAL);
//         when(literalMsg.getValue()).thenReturn("%msg");
//         // 2) composite replace(foo,bar)
//         List<Token> replaceTokens = Arrays.asList(mockToken(Token.Type.WORD, "replace"), mockToken(Token.Type.LPAREN, "("), mockToken(Token.Type.STRING, "foo"), mockToken(Token.Type.COMMA, ","), mockToken(Token.Type.STRING, "bar"), mockToken(Token.Type.RPAREN, ")"));
//         // 3) missing right parenthesis: replace(foo
//         List<Token> missingRParen = Arrays.asList(mockToken(Token.Type.WORD, "replace"), mockToken(Token.Type.LPAREN, "("), mockToken(Token.Type.STRING, "foo"));
//         return Stream.of(Arguments.of("literal %msg", Collections.singletonList(literalMsg), FormattingNode.class, null), Arguments.of("composite replace(foo,bar)", replaceTokens, FormattingNode.class, null), Arguments.of("missing right parenthesis", missingRParen, null, ScanException.class));
//     }

    @Test
    void parseLiteralOnly() throws Exception {
        Parser<Object> parser = new Parser<>("hello");
        parser.setContext(context);
        Node result = parser.parse();
        assertEquals(Node.LITERAL, result.getType());
        assertEquals("hello", result.getValue());
        assertNull(result.next, "There should be no following node");
    }

    @Test
    void parseSimpleKeyword() throws Exception {
        Parser<Object> parser = new Parser<>("hello%msg");
        parser.setContext(context);
        Node result = parser.parse();
        // Expected structure: literal "hello" -> SimpleKeywordNode "msg"
        Node expected = new Node(Node.LITERAL, "hello");
        expected.next = new SimpleKeywordNode("msg");
        assertEquals(expected, result);
    }

    @Test
    void parseSimpleKeywordWithOption() throws Exception {
        Parser<Object> parser = new Parser<>("hello%msg{option}");
        parser.setContext(context);
        Node result = parser.parse();
        // Expected: literal "hello" -> SimpleKeywordNode "msg" with option list ["option"]
        Node expected = new Node(Node.LITERAL, "hello");
        SimpleKeywordNode skn = new SimpleKeywordNode("msg");
        List<String> opts = new ArrayList<>();
        opts.add("option");
        skn.setOptions(opts);
        expected.next = skn;
        assertEquals(expected, result);
    }

    @Test
    void parseComposite() throws Exception {
        // pattern with a composite node: %(%child)
        Parser<Object> parser = new Parser<>("hello%(%child)");
        parser.setContext(context);
        Node result = parser.parse();
        // Expected structure:
        // literal "hello" -> CompositeNode (bare keyword) -> child SimpleKeywordNode "child"
        Node expected = new Node(Node.LITERAL, "hello");
        CompositeNode composite = new CompositeNode(Token.BARE_COMPOSITE_KEYWORD_TOKEN.getValue().toString());
        Node child = new SimpleKeywordNode("child");
        composite.setChildNode(child);
        expected.next = composite;
        assertEquals(expected, result);
    }

    @Test
    void parseCompositeWithFormatting() throws Exception {
        // pattern with formatting info: %5(XYZ)
        Parser<Object> parser = new Parser<>("hello%5(XYZ)");
        parser.setContext(context);
        Node result = parser.parse();
        Node expected = new Node(Node.LITERAL, "hello");
        CompositeNode composite = new CompositeNode(Token.BARE_COMPOSITE_KEYWORD_TOKEN.getValue().toString());
        composite.setFormatInfo(new FormatInfo(5, Integer.MAX_VALUE));
        Node child = new Node(Node.LITERAL, "XYZ");
        composite.setChildNode(child);
        expected.next = composite;
        assertEquals(expected, result);
    }

    @Test
    void emptyPatternThrowsScanException() {
        assertThrows(ScanException.class, () -> {
            Parser<Object> parser = new Parser<>("");
            parser.setContext(context);
            parser.parse();
        });
    }

    @Test
    void missingRightParenthesisThrowsScanException() {
        Parser<Object> parser = new Parser<>("hello%(");
        parser.setContext(context);
        ScanException thrown = assertThrows(ScanException.class, parser::parse);
        assertEquals("Expecting RIGHT_PARENTHESIS token but got null", thrown.getMessage());
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("basicDelegationProvider")
    void parse_BasicDelegation(String description, List<Token> tokenList, Class<?> expectedNodeClass, Class<? extends Throwable> expectedException) throws Exception {
        Parser<Object> parser = parserWithTokens(tokenList);
        if (expectedException != null) {
            Throwable ex = assertThrows(expectedException, parser::parse, "Expected an exception for case: " + description);
            // Verify that the message mentions the constant for missing right parenthesis
            if (expectedException == ScanException.class && description.contains("right parenthesis")) {
                assertTrue(ex.getMessage().contains(Parser.MISSING_RIGHT_PARENTHESIS), "Exception message should contain MISSING_RIGHT_PARENTHESIS");
            }
        } else {
            Node node = parser.parse();
            assertNotNull(node, "Resulting node must not be null");
            assertTrue(expectedNodeClass.isInstance(node), "Node should be instance of " + expectedNodeClass.getSimpleName());
        }
    }

    @Test
    void parse_EmptyTokenList_ThrowsScanException() {
        Parser<Object> parser = parserWithTokens(Collections.emptyList());
        ScanException ex = assertThrows(ScanException.class, parser::parse, "Empty token list must cause ScanException");
        assertTrue(ex.getMessage().toLowerCase().contains("empty pattern"), "Exception message should mention empty pattern");
    }

//     @Test
//     void parse_SingleWordDateConverter() throws Exception {
//         Token dateToken = mockToken(Token.Type.WORD, "date");
//         Parser<Object> parser = parserWithTokens(Collections.singletonList(dateToken));
//         Node node = parser.parse();
//         assertNotNull(node);
//         assertTrue(node instanceof FormattingNode, "Date converter should be a FormattingNode");
//     }

//     @Test
//     void parse_EscapedPercentLiteral() throws Exception {
//         Token percentLiteral = mockToken(Token.Type.LITERAL, "%%");
//         Parser<Object> parser = parserWithTokens(Collections.singletonList(percentLiteral));
//         Node node = parser.parse();
//         assertNotNull(node);
//         assertTrue(node instanceof FormattingNode, "Escaped percent should be a FormattingNode");
//     }

//     @Test
//     void parse_NestedReplaceComposite() throws Exception {
//         // replace(foo, replace(bar,baz))
//         List<Token> tokens = Arrays.asList(mockToken(Token.Type.WORD, "replace"), mockToken(Token.Type.LPAREN, "("), mockToken(Token.Type.STRING, "foo"), mockToken(Token.Type.COMMA, ","), mockToken(Token.Type.WORD, "replace"), mockToken(Token.Type.LPAREN, "("), mockToken(Token.Type.STRING, "bar"), mockToken(Token.Type.COMMA, ","), mockToken(Token.Type.STRING, "baz"), mockToken(Token.Type.RPAREN, ")"), mockToken(Token.Type.RPAREN, ")"));
//         Parser<Object> parser = parserWithTokens(tokens);
//         Node node = parser.parse();
//         assertNotNull(node);
//         assertTrue(node instanceof FormattingNode, "Top‑level replace should be a FormattingNode");
//         FormattingNode top = (FormattingNode) node;
//         // Verify that the top node has a child (the inner replace)
//         Node child = top.getChildNode();
//         assertNotNull(child, "Inner replace node must be present");
//         assertTrue(child instanceof FormattingNode, "Inner node should also be a FormattingNode");
//     }

//     @Test
//     void parse_ExtraRightParenthesis_ThrowsScanException() {
//         // replace(foo,bar))  -> extra RPAREN after proper closing
//         List<Token> tokens = Arrays.asList(mockToken(Token.Type.WORD, "replace"), mockToken(Token.Type.LPAREN, "("), mockToken(Token.Type.STRING, "foo"), mockToken(Token.Type.COMMA, ","), mockToken(Token.Type.STRING, "bar"), mockToken(Token.Type.RPAREN, ")"), mockToken(Token.Type.RPAREN, ")"));
//         Parser<Object> parser = parserWithTokens(tokens);
//         ScanException ex = assertThrows(ScanException.class, parser::parse, "Extra right parenthesis must trigger ScanException");
//         assertTrue(ex.getMessage().toLowerCase().contains("unexpected token") || ex.getMessage().toLowerCase().contains("unbalanced"), "Exception message should indicate unexpected token or unbalanced parenthesis");
//     }

//     @Test
//     void parse_UnknownConversionWord_ThrowsScanException() {
//         Token unknown = mockToken(Token.Type.WORD, "unknown");
//         Parser<Object> parser = parserWithTokens(Collections.singletonList(unknown));
//         ScanException ex = assertThrows(ScanException.class, parser::parse, "Unknown conversion word must cause ScanException");
//         assertTrue(ex.getMessage().toLowerCase().contains("unrecognized conversion word"), "Exception message should mention unrecognized conversion word");
//     }

//     @Test
//     void parse_MissingLeftParenthesisAfterComposite_ThrowsScanException() {
//         // replace foo,bar)  -> missing '(' after 'replace'
//         List<Token> tokens = Arrays.asList(mockToken(Token.Type.WORD, "replace"), mockToken(Token.Type.STRING, "foo"), mockToken(Token.Type.COMMA, ","), mockToken(Token.Type.STRING, "bar"), mockToken(Token.Type.RPAREN, ")"));
//         Parser<Object> parser = parserWithTokens(tokens);
//         ScanException ex = assertThrows(ScanException.class, parser::parse, "Missing '(' after composite keyword must trigger ScanException");
//         assertTrue(ex.getMessage().contains("expected '(' after composite keyword"), "Exception should mention expected '(' after composite keyword");
//     }

//     @Test
//     void parse_MissingCommaBetweenArguments_ThrowsScanException() {
//         // replace(foo bar)  -> two STRING tokens without COMMA
//         List<Token> tokens = Arrays.asList(mockToken(Token.Type.WORD, "replace"), mockToken(Token.Type.LPAREN, "("), mockToken(Token.Type.STRING, "foo"), mockToken(Token.Type.STRING, "bar"), mockToken(Token.Type.RPAREN, ")"));
//         Parser<Object> parser = parserWithTokens(tokens);
//         ScanException ex = assertThrows(ScanException.class, parser::parse, "Missing comma between arguments must trigger ScanException");
//         assertTrue(ex.getMessage().toLowerCase().contains("expected ',' between arguments"), "Exception message should mention missing comma");
//     }

//     @Test
//     void parse_EmptyArgumentList_ThrowsScanException() {
//         // replace()
//         List<Token> tokens = Arrays.asList(mockToken(Token.Type.WORD, "replace"), mockToken(Token.Type.LPAREN, "("), mockToken(Token.Type.RPAREN, ")"));
//         Parser<Object> parser = parserWithTokens(tokens);
//         ScanException ex = assertThrows(ScanException.class, parser::parse, "Empty argument list must trigger ScanException");
//         assertTrue(ex.getMessage().toLowerCase().contains("no arguments provided for composite converter"), "Exception should mention missing arguments");
//     }

//     @Test
//     void parse_UnexpectedTokenAtStart_ThrowsScanException() {
//         // pattern starts with RPAREN
//         List<Token> tokens = Arrays.asList(mockToken(Token.Type.RPAREN, ")"), mockToken(Token.Type.WORD, "date"));
//         Parser<Object> parser = parserWithTokens(tokens);
//         ScanException ex = assertThrows(ScanException.class, parser::parse, "Unexpected starting token must cause ScanException");
//         assertTrue(ex.getMessage().toLowerCase().contains("unexpected token") || ex.getMessage().toLowerCase().contains("unbalanced"), "Exception should indicate unexpected or unbalanced token");
//     }

    @Test
    void parse_NullTokenList_ThrowsNullPointerException() throws Exception {
        Parser<Object> parser = new Parser<>("");
        parser.setContext(context);
        // Force the internal token list to null via reflection
        Field f = Parser.class.getDeclaredField("tokenList");
        f.setAccessible(true);
        f.set(parser, null);
        assertThrows(NullPointerException.class, parser::parse, "Null token list should result in NullPointerException");
    }
}