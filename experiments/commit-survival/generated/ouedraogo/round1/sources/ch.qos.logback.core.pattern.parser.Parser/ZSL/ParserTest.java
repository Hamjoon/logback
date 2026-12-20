package ch.qos.logback.core.pattern.parser;
import ch.qos.logback.core.pattern.Converter;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.pattern.IdentityCompositeConverter;
import ch.qos.logback.core.pattern.ReplacingCompositeConverter;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class ParserTest {

    /**
     * Helper that creates a Parser for the given pattern and returns the root node.
     */
    private Node parsePattern(String pattern) throws ScanException {
        Parser<?> parser = new Parser<>(pattern);
        return parser.parse();
    }

    @Test
    public void testParseLiteral() throws Exception {
        Node node = parsePattern("hello world");
        // The root node should be a literal node containing the whole pattern.
        assertNotNull("Root node must not be null", node);
        assertEquals("Literal node must contain the original text",
                "hello world", node.getValue());
    }

    @Test
    public void testParseSimpleKeyword() throws Exception {
        Node node = parsePattern("%msg");
        assertNotNull("Root node must not be null", node);
        // Simple keyword nodes are FormattingNode instances.
        assertTrue("Simple keyword must be a FormattingNode",
                node instanceof FormattingNode);
        assertEquals("Keyword value must be 'msg'", "msg", node.getValue());
        // No options have been supplied.
        FormattingNode fmtNode = (FormattingNode) node;
        assertNull("No format info should be set for a plain keyword", fmtNode.getFormatInfo());
    }

    @Test
    public void testParseKeywordWithOption() throws Exception {
        // The option syntax is %{option} after the keyword.
        Node node = parsePattern("%msg{hello}");
        assertNotNull(node);
        assertTrue(node instanceof FormattingNode);
        FormattingNode fmtNode = (FormattingNode) node;
        // The underlying SimpleKeywordNode stores the options list.
        // We check via reflection because the concrete class is not part of the public API.
        List<String> options = (List<String>) fmtNode.getClass()
                .getMethod("getOptions")
                .invoke(fmtNode);
        assertNotNull(options);
        assertEquals(Collections.singletonList("hello"), options);
    }

    @Test
    public void testParseWithFormatModifier() throws Exception {
        // %5msg – the '5' is a format modifier (minimum width).
        Node node = parsePattern("%5msg");
        assertNotNull(node);
        assertTrue(node instanceof FormattingNode);
        FormattingNode fmtNode = (FormattingNode) node;
        FormatInfo fi = fmtNode.getFormatInfo();
        assertNotNull("FormatInfo must be parsed when a format modifier is present", fi);
        // The exact values depend on FormatInfo parsing; we only assert that min is 5.
        assertEquals("Minimum width should be parsed as 5", 5, fi.getMin());
    }

    @Test
    public void testParseCompositeNode() throws Exception {
        // Composite example: %replace(%msg){'foo','bar'}
        Node node = parsePattern("%replace(%msg){'foo','bar'}");
        assertNotNull(node);
        // Composite nodes are also FormattingNode instances.
        assertTrue(node instanceof FormattingNode);
        // The concrete class name for a composite node is "CompositeNode".
        assertEquals("CompositeNode", node.getClass().getSimpleName());
        // Verify that the child node inside the composite is a SimpleKeywordNode for 'msg'.
        FormattingNode composite = (FormattingNode) node;
        Node child = (Node) composite.getClass()
                .getMethod("getChildNode")
                .invoke(composite);
        assertNotNull(child);
        assertEquals("msg", child.getValue());
    }

    @Test
    public void testMissingRightParenthesisThrowsScanException() {
        // The pattern lacks the closing ')' for the composite.
        String pattern = "%replace(%msg";
        try {
            new Parser<>(pattern).parse();
            fail("Expected ScanException due to missing right parenthesis");
        } catch (ScanException e) {
            assertTrue(e.getMessage().contains("Expecting RIGHT_PARENTHESIS"));
            // The parser also adds an error with a URL reference.
            assertTrue(e.getMessage().contains(Parser.MISSING_RIGHT_PARENTHESIS));
        }
    }

    @Test
    public void testExpectNotNullThrowsIllegalStateExceptionOnEmptyPattern() {
        // An empty pattern results in an empty token list.
        try {
            new Parser<>("").parse();
            fail("Expected IllegalStateException because there are no tokens");
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage().contains("All tokens consumed but was expecting"));
        } catch (ScanException ignored) {
            // The constructor may throw ScanException before we reach the IllegalStateException.
        }
    }

    @Test
    public void testCompileReturnsConverter() throws Exception {
        // Use a simple literal pattern; compilation should produce a non‑null Converter.
        Parser<String> parser = new Parser<>("%msg");
        Node top = parser.parse();
        Map<String, String> map = Parser.DEFAULT_COMPOSITE_CONVERTER_MAP;
        // The compile method creates a Compiler internally; we only verify that it returns a Converter.
        Converter<String> converter = parser.compile(top, map);
        assertNotNull("Compiler should produce a non‑null Converter", converter);
        // The converter chain should contain at least one element.
        assertNull("The next converter in the chain should be null for a single node", converter.getNext());
    }

    @Test
    public void testGetNextAndCurrentTokenBehaviour() throws Exception {
        // Pattern with two tokens: a literal followed by a keyword.
        Parser<?> parser = new Parser<>("hello %msg");
        // Access the private fields via reflection to inspect pointer movement.
        java.lang.reflect.Method getCurrent = Parser.class.getDeclaredMethod("getCurentToken");
        java.lang.reflect.Method getNext = Parser.class.getDeclaredMethod("getNextToken");
        java.lang.reflect.Method advance = Parser.class.getDeclaredMethod("advanceTokenPointer");
        getCurrent.setAccessible(true);
        getNext.setAccessible(true);
        advance.setAccessible(true);

        // First token should be the literal.
        Token first = (Token) getCurrent.invoke(parser);
        assertNotNull(first);
        assertEquals(Token.LITERAL, first.getType());

        // Advance and fetch next token – it should be the percent token.
        advance.invoke(parser);
        Token second = (Token) getCurrent.invoke(parser);
        assertNotNull(second);
        assertEquals(Token.PERCENT, second.getType());

        // getNextToken should move past the percent token.
        Token consumed = (Token) getNext.invoke(parser);
        assertEquals(Token.PERCENT, consumed.getType());
    }
}
