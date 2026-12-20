package ch.qos.logback.core.pattern.parser;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.ScanException;
import static org.mockito.Mockito.*;
import java.util.Arrays;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;

@ExtendWith(MockitoExtension.class)
class Parser_COMPOSITE_Test {

    /**
     * The parser instance used by the tests.
     */
    private Parser<Object> parser;

    /**
     * The bare composite keyword token value – used in several assertions.
     */
    private static final String BARE = Token.BARE_COMPOSITE_KEYWORD_TOKEN.getValue().toString();

    @BeforeEach
    void setupBeforeEach() {
        // a dummy pattern – the real pattern string is irrelevant for the
        // tests that stub out token handling.
//         Parser<Object> realParser = new Parser<>("dummy");
        // give the parser a non‑null context so that addError() works
        Context ctx = new ContextBase();
        realParser.setContext(ctx);
        // spy so that we can stub selected methods while keeping the real
        // COMPOSITE implementation.
        parser = spy(realParser);
    }

    @AfterEach
    void teardownAfterEach() {
        parser = null;
    }

    /**
     * Helper that walks the node tree (linked via {@code next}) and returns the
     * first {@link CompositeNode} it encounters, or {@code null} if none is
     * present.
     */
    private CompositeNode findComposite(Node root) {
        Node cur = root;
        while (cur != null) {
            if (cur instanceof CompositeNode) {
                return (CompositeNode) cur;
            }
            cur = cur.next;
        }
        return null;
    }

    void assertContainsMatch(String s) {
        /* no‑op */
    }

    /**
     * Retrieves the {@code keyword} field from a node via reflection.
     *
     * @param node the node (CompositeNode or SimpleKeywordNode)
     * @return the keyword string stored inside the node
     */
    private static String getKeywordReflectively(Object node) {
        Class<?> cls = node.getClass();
        while (cls != null) {
            try {
                Field f = cls.getDeclaredField("keyword");
                f.setAccessible(true);
                return (String) f.get(node);
            } catch (NoSuchFieldException ignored) {
                // try the superclass
                cls = cls.getSuperclass();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        throw new RuntimeException("Field 'keyword' not found in class hierarchy of " + node.getClass());
    }

    /**
     * Verify that a simple composite without options is parsed correctly.
     *
     * Pattern: {@code "hello%(%child)"} – the composite keyword is the bare
     * composite keyword (represented by {@code BARE}) and the child is the
     * simple keyword {@code child}.
     */
    @Test
    void testSimpleComposite() throws Exception {
        parser = new Parser<>("hello%(%child)");
        Node root = parser.parse();
        // The first node must be a literal "hello"
        assertEquals(Node.LITERAL, root.getType());
        assertEquals("hello", root.getValue());
        // The next node must be the composite node we are interested in
        CompositeNode composite = findComposite(root);
        assertNotNull(composite, "Composite node should be present");
        assertEquals(BARE, getKeywordReflectively(composite));
        // Child of the composite must be a simple keyword node "child"
        Node child = composite.getChildNode();
        assertNotNull(child, "Composite should have a child node");
        assertTrue(child instanceof SimpleKeywordNode, "Child should be a SimpleKeywordNode");
        assertEquals("child", getKeywordReflectively(child));
        // No options expected
        assertTrue(composite.getOptions().isEmpty(), "Composite options should be empty");
    }

    /**
     * Verify that a composite with options after the closing parenthesis is
     * parsed correctly.
     *
     * Pattern: {@code "hello%replace(%msg){foo,bar}"} – the composite keyword
     * is {@code replace}, the child is the simple keyword {@code msg} and the
     * options list must contain {@code "foo"} and {@code "bar"}.
     */
    @Test
    void testCompositeWithOptions() throws Exception {
        parser = new Parser<>("hello%replace(%msg){foo,bar}");
        Node root = parser.parse();
        // Locate the composite node
        CompositeNode composite = findComposite(root);
        assertNotNull(composite, "Composite node should be present");
        assertEquals("replace", getKeywordReflectively(composite));
        // Verify child node
        Node child = composite.getChildNode();
        assertNotNull(child, "Composite should have a child node");
        assertTrue(child instanceof SimpleKeywordNode, "Child should be a SimpleKeywordNode");
        assertEquals("msg", getKeywordReflectively(child));
        // Verify options
        List<String> options = composite.getOptions();
        assertNotNull(options, "Options list should not be null");
        assertEquals(2, options.size(), "There should be exactly two options");
        assertEquals("foo", options.get(0));
        assertEquals("bar", options.get(1));
    }

    /**
     * Verify that a missing right parenthesis triggers the expected
     * {@link ScanException} with the proper message.
     *
     * Pattern: {@code "hello%(%child"} – the parser should complain about the
     * missing {@code RIGHT_PARENTHESIS} token.
     */
    @Test
    void testCompositeMissingRightParenthesis() {
        ScanException thrown = assertThrows(ScanException.class, () -> {
            parser = new Parser<>("hello%(%child");
            parser.parse();
        });
        assertEquals("Expecting RIGHT_PARENTHESIS token but got null", thrown.getMessage());
        // Verify that at least two error messages were logged (the parser itself
        // adds one, the test helper adds another). The context is guaranteed to
        // be non‑null because we set it up in @BeforeEach.
        int errorCount = parser.getContext().getStatusManager().getCount();
        assertTrue(errorCount >= 2, "At least two error messages should have been logged");
    }

    /**
     * Normal flow without options.
     *
     * The token stream is:  RIGHT_PARENTHESIS  followed by null.
     * The child node returned by {@code E()} is a mocked {@link Node}.
     */
    @Test
    void testCompositeNormalFlowWithoutOptions() throws Exception {
        // --- arrange -------------------------------------------------
        Node childNode = mock(Node.class);
        Token rightParen = mock(Token.class);
        when(rightParen.getType()).thenReturn(Token.RIGHT_PARENTHESIS);
        when(rightParen.toString()).thenReturn("RIGHT_PARENTHESIS");
        // stub the collaborators
        doReturn(childNode).when(parser).E();
        doReturn(rightParen).when(parser).getNextToken();
        doReturn(null).when(parser).getCurentToken();
        // --- act ----------------------------------------------------
        FormattingNode result = parser.COMPOSITE("testKeyword");
        // --- assert -------------------------------------------------
        assertTrue(result instanceof CompositeNode, "Result must be a CompositeNode");
        CompositeNode cn = (CompositeNode) result;
        assertEquals("testKeyword", getKeywordReflectively(cn), "Keyword must match the argument");
        assertSame(childNode, cn.getChildNode(), "Child node must be the one returned by E()");
        assertTrue(cn.getOptions().isEmpty(), "Options list must be empty");
        // No option handling => advanceTokenPointer must NOT be called
        verify(parser, never()).advanceTokenPointer();
    }

    /**
     * Normal flow with options.
     *
     * After the closing parenthesis the parser sees an {@code OPTION} token
     * containing two options.
     */
    @Test
    void testCompositeNormalFlowWithOptions() throws Exception {
        // --- arrange -------------------------------------------------
        Node childNode = mock(Node.class);
        Token rightParen = mock(Token.class);
        Token optionToken = mock(Token.class);
        List<String> optionList = Arrays.asList("opt1", "opt2");
        when(rightParen.getType()).thenReturn(Token.RIGHT_PARENTHESIS);
        when(optionToken.getType()).thenReturn(Token.OPTION);
        when(optionToken.getOptionsList()).thenReturn(optionList);
        doReturn(childNode).when(parser).E();
        doReturn(rightParen).when(parser).getNextToken();
        doReturn(optionToken).when(parser).getCurentToken();
        // --- act ----------------------------------------------------
        FormattingNode result = parser.COMPOSITE("optKeyword");
        // --- assert -------------------------------------------------
        assertTrue(result instanceof CompositeNode);
        CompositeNode cn = (CompositeNode) result;
        assertEquals("optKeyword", getKeywordReflectively(cn));
        assertSame(childNode, cn.getChildNode());
        assertEquals(optionList, cn.getOptions(), "Options must be attached to the composite node");
        // verify that the parser advanced past the OPTION token
        verify(parser, times(1)).advanceTokenPointer();
    }

    /**
     * Error handling – missing right parenthesis (null token).
     *
     * The method should log two errors and throw a {@link ScanException}.
     */
    @Test
    void testCompositeMissingRightParenthesis_NullToken() throws Exception {
        // --- arrange -------------------------------------------------
        Node childNode = mock(Node.class);
        // E() is called before the error is detected
        doReturn(childNode).when(parser).E();
        doReturn(null).when(parser).getNextToken();
        // spy on addError (protected in ContextAwareBase) to verify calls
        doNothing().when(parser).addError(anyString());
        // --- act & assert --------------------------------------------
        ScanException ex = assertThrows(ScanException.class, () -> parser.COMPOSITE("nullTokenKeyword"));
        assertTrue(ex.getMessage().contains("Expecting RIGHT_PARENTHESIS token but got null"));
        // two error messages must have been added
        verify(parser, times(2)).addError(anyString());
    }

    /**
     * Error handling – missing right parenthesis (wrong token type).
     *
     * The token returned by {@code getNextToken()} is not a
     * {@code RIGHT_PARENTHESIS}.
     */
    @Test
    void testCompositeMissingRightParenthesis_WrongToken() throws Exception {
        // --- arrange -------------------------------------------------
        Node childNode = mock(Node.class);
        Token wrongToken = mock(Token.class);
        // any non‑RIGHT token – use an arbitrary integer value
        when(wrongToken.getType()).thenReturn(999);
        when(wrongToken.toString()).thenReturn("LEFT_PARENTHESIS");
        doReturn(childNode).when(parser).E();
        doReturn(wrongToken).when(parser).getNextToken();
        doNothing().when(parser).addError(anyString());
        // --- act & assert --------------------------------------------
        ScanException ex = assertThrows(ScanException.class, () -> parser.COMPOSITE("wrongTokenKeyword"));
        assertTrue(ex.getMessage().contains("Expecting RIGHT_PARENTHESIS token but got LEFT_PARENTHESIS"));
        verify(parser, times(2)).addError(anyString());
    }

    /**
     * Non‑option token after the closing parenthesis.
     *
     * The parser should ignore the token and **not** call
     * {@code advanceTokenPointer()}.
     */
    @Test
    void testCompositeNonOptionTokenAfterClosingParen() throws Exception {
        // --- arrange -------------------------------------------------
        Node childNode = mock(Node.class);
        Token rightParen = mock(Token.class);
        Token literalToken = mock(Token.class);
        when(rightParen.getType()).thenReturn(Token.RIGHT_PARENTHESIS);
        // any non‑OPTION type
        when(literalToken.getType()).thenReturn(1234);
        doReturn(childNode).when(parser).E();
        doReturn(rightParen).when(parser).getNextToken();
        doReturn(literalToken).when(parser).getCurentToken();
        // --- act ----------------------------------------------------
        FormattingNode result = parser.COMPOSITE("nonOptionKeyword");
        // --- assert -------------------------------------------------
        assertTrue(result instanceof CompositeNode);
        CompositeNode cn = (CompositeNode) result;
        assertEquals("nonOptionKeyword", getKeywordReflectively(cn));
        assertSame(childNode, cn.getChildNode());
        assertTrue(cn.getOptions().isEmpty(), "Options list must be empty");
        // No advance because token was not an OPTION
        verify(parser, never()).advanceTokenPointer();
    }

    /**
     * Error handling – child node parsing exception.
     *
     * If {@code E()} throws a {@link ScanException}, the method must let it
     * propagate without touching the token stream.
     */
    @Test
    void testCompositeChildParsingExceptionPropagates() throws Exception {
        // --- arrange -------------------------------------------------
        ScanException inner = new ScanException("inner error");
        doThrow(inner).when(parser).E();
        // --- act & assert --------------------------------------------
        ScanException ex = assertThrows(ScanException.class, () -> parser.COMPOSITE("childExceptionKeyword"));
        assertSame(inner, ex, "The original ScanException must be re‑thrown");
        // verify that we never queried tokens after the failure
        verify(parser, never()).getNextToken();
        verify(parser, never()).getCurentToken();
    }
}