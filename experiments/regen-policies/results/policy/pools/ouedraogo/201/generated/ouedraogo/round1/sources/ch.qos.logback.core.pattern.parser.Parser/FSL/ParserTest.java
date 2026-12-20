package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.IdentityCompositeConverter;
import ch.qos.logback.core.pattern.ReplacingCompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.pattern.parser.TokenStream;
import ch.qos.logback.core.pattern.FormattingConverter;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.pattern.parser.Token;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.FormattingNode;
import ch.qos.logback.core.pattern.CompositeConverter;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ParserTest {

    /** Helper TokenStream that returns a predefined token list. */
    private static class DummyTokenStream extends TokenStream {
        private final List<Token> tokens;

        DummyTokenStream(List<Token> tokens) {
            this.tokens = tokens;
        }

        /** The real TokenStream class in Logback has a public List<Token> tokenize() method. */
        public List<Token> tokenize() {
            return tokens;
        }
    }

    /** Utility to create a Parser from a list of tokens. */
    private Parser<Object> parserFromTokens(List<Token> tokens) throws ScanException {
        return new Parser<>(new DummyTokenStream(tokens));
    }

    @Test
    public void testParseLiteralNode() throws Exception {
        List<Token> tokens = Collections.singletonList(
                new Token(Token.LITERAL, "hello"));
        Parser<Object> parser = parserFromTokens(tokens);
        Node node = parser.parse();

        assertNotNull("Node should not be null", node);
        assertEquals("Node type should be LITERAL", Node.LITERAL, node.getType());
        assertEquals("Node value should be the literal string", "hello", node.getValue());
        assertNull("Literal node must not have a next node", node.getNext());
    }

    @Test
    public void testParsePercentSimpleKeyword() throws Exception {
        List<Token> tokens = Arrays.asList(
                new Token(Token.PERCENT, null),                     // '%'
                new Token(Token.SIMPLE_KEYWORD, "msg")             // keyword
        );
        Parser<Object> parser = parserFromTokens(tokens);
        Node node = parser.parse();

        assertNotNull(node);
        // SimpleKeywordNode extends FormattingNode – we check the class name.
        assertTrue("Node should be a FormattingNode",
                node instanceof FormattingNode);
        assertEquals("Keyword value must be 'msg'",
                "msg", node.getValue());
        assertNull(node.getNext());
    }

    @Test
    public void testParsePercentWithFormatModifier() throws Exception {
        List<Token> tokens = Arrays.asList(
                new Token(Token.PERCENT, null),                     // '%'
                new Token(Token.FORMAT_MODIFIER, "-5.10"),         // format modifier
                new Token(Token.SIMPLE_KEYWORD, "msg")             // keyword
        );
        Parser<Object> parser = parserFromTokens(tokens);
        Node node = parser.parse();

        assertNotNull(node);
        assertTrue(node instanceof FormattingNode);
        FormattingNode fNode = (FormattingNode) node;
        FormatInfo fi = fNode.getFormatInfo();

        // The format string "-5.10" means min = -5, max = 10 (logback's parsing rules)
        // We just verify that a FormatInfo instance was created (exact values are not the focus here).
        assertNotNull("FormatInfo should be set", fi);
        assertEquals("Keyword value must be 'msg'", "msg", node.getValue());
    }

    @Test
    public void testParseCompositeKeywordWithChildAndOption() throws Exception {
        List<Token> tokens = Arrays.asList(
                new Token(Token.PERCENT, null),                     // '%'
                new Token(Token.COMPOSITE_KEYWORD, "replace"),      // composite keyword
                // child expression: literal "a"
                new Token(Token.LITERAL, "a"),
                // closing right parenthesis
                new Token(Token.RIGHT_PARENTHESIS, null),
                // option token after composite
                new Token(Token.OPTION, null, Arrays.asList("opt1", "opt2"))
        );
        Parser<Object> parser = parserFromTokens(tokens);
        Node node = parser.parse();

        assertNotNull(node);
        assertTrue("Top node must be a CompositeNode (subclass of FormattingNode)",
                node instanceof FormattingNode);
        // Verify that the child node of the composite is the literal "a"
        FormattingNode compNode = (FormattingNode) node;
        Node child = ((CompositeNode) compNode).getChildNode();
        assertNotNull("Composite must have a child node", child);
        assertEquals(Node.LITERAL, child.getType());
        assertEquals("a", child.getValue());

        // Verify that options were attached to the composite node
        List<String> opts = ((CompositeNode) compNode).getOptions();
        assertEquals(Arrays.asList("opt1", "opt2"), opts);
    }

    @Test(expected = ScanException.class)
    public void testCompositeMissingRightParenthesisThrows() throws Exception {
        List<Token> tokens = Arrays.asList(
                new Token(Token.PERCENT, null),                     // '%'
                new Token(Token.COMPOSITE_KEYWORD, "replace"),      // composite keyword
                new Token(Token.LITERAL, "a")                      // child expression but NO right parenthesis
                // end of token list -> parser should raise ScanException
        );
        Parser<Object> parser = parserFromTokens(tokens);
        parser.parse(); // should throw ScanException
    }

    @Test
    public void testOptionAfterSimpleKeyword() throws Exception {
        List<Token> tokens = Arrays.asList(
                new Token(Token.PERCENT, null),                     // '%'
                new Token(Token.SIMPLE_KEYWORD, "msg"),            // keyword
                new Token(Token.OPTION, null, Arrays.asList("optA", "optB"))
        );
        Parser<Object> parser = parserFromTokens(tokens);
        Node node = parser.parse();

        assertNotNull(node);
        assertTrue(node instanceof FormattingNode);
        // The node created for the simple keyword is a SimpleKeywordNode.
        // Its options list can be retrieved via reflection because the concrete class is not public.
        FormattingNode fmtNode = (FormattingNode) node;
        List<String> opts = null;
        try {
            java.lang.reflect.Method m = fmtNode.getClass().getMethod("getOptions");
            opts = (List<String>) m.invoke(fmtNode);
        } catch (Exception e) {
            fail("Unable to retrieve options via reflection: " + e);
        }
        assertEquals(Arrays.asList("optA", "optB"), opts);
    }

    @Test
    public void testParseEmptyPatternReturnsNull() throws Exception {
        List<Token> tokens = Collections.emptyList();
        Parser<Object> parser = parserFromTokens(tokens);
        Node node = parser.parse();
        assertNull("Parsing an empty token list should return null", node);
    }

    @Test
    public void testExpectNotNullThrowsIllegalStateException() throws Exception {
        List<Token> tokens = Collections.emptyList();
        Parser<Object> parser = parserFromTokens(tokens);
        // Use reflection to invoke the package‑private method expectNotNull
        java.lang.reflect.Method method = Parser.class.getDeclaredMethod("expectNotNull", Token.class, String.class);
        method.setAccessible(true);
        try {
            method.invoke(parser, null, "something");
            fail("Expected IllegalStateException to be thrown");
        } catch (java.lang.reflect.InvocationTargetException ite) {
            assertTrue(ite.getCause() instanceof IllegalStateException);
            assertEquals("All tokens consumed but was expecting something",
                    ite.getCause().getMessage());
        }
    }

    @Test
    public void testGetCurrentAndNextTokenBehaviour() throws Exception {
        List<Token> tokens = Arrays.asList(
                new Token(Token.LITERAL, "first"),
                new Token(Token.LITERAL, "second")
        );
        Parser<Object> parser = parserFromTokens(tokens);

        // getCurentToken should return first token without advancing
        Token cur = parser.getCurentToken();
        assertNotNull(cur);
        assertEquals("first", cur.getValue());

        // getNextToken should return first token and advance the pointer
        Token next = parser.getNextToken();
        assertNotNull(next);
        assertEquals("first", next.getValue());

        // Now current token should be the second one
        Token cur2 = parser.getCurentToken();
        assertNotNull(cur2);
        assertEquals("second", cur2.getValue());

        // advanceTokenPointer should skip the second token
        parser.advanceTokenPointer();
        assertNull("No more tokens should remain", parser.getCurentToken());
    }

    @Test
    public void testCompileCreatesConverterChain() throws Exception {
        // Build a very simple pattern: literal "hello"
        List<Token> tokens = Collections.singletonList(
                new Token(Token.LITERAL, "hello"));
        Parser<Object> parser = parserFromTokens(tokens);
        Node top = parser.parse();

        // Use the default composite converter map supplied by Parser
        Map<String, java.util.function.Supplier<DynamicConverter>> map = Parser.DEFAULT_COMPOSITE_CONVERTER_MAP;

        Converter<Object> converter = parser.compile(top, map);
        assertNotNull("compile should return a non‑null Converter", converter);

        // The converter chain should ultimately produce the literal string when invoked.
        // We call the protected convert method via the public write method.
        StringBuilder sb = new StringBuilder();
        converter.write(sb, new Object()); // event is irrelevant for a literal
        assertEquals("hello", sb.toString());
    }
}
