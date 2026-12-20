package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.pattern.IdentityCompositeConverter;
import ch.qos.logback.core.pattern.ReplacingCompositeConverter;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class ParserTest {

    /**
     * Helper that creates a Parser using a regular escape util.
     */
    private Parser<Object> newParser(String pattern) throws ScanException {
        IEscapeUtil escapeUtil = new RegularEscapeUtil();
        return new Parser<>(pattern, escapeUtil);
    }

    @Test
    public void testParseLiteralOnly() throws Exception {
        Parser<Object> parser = newParser("plainText");
        Node node = parser.parse();

        assertNotNull("Parser should return a node for a literal pattern", node);
        assertEquals("Literal node must have type Node.LITERAL", Node.LITERAL, node.getType());
        assertEquals("Literal value must be the original text", "plainText", node.getValue());
        assertNull("Literal node must not have a next node", node.getNext());
    }

    @Test
    public void testParseSimpleKeyword() throws Exception {
        Parser<Object> parser = newParser("%msg");
        Node node = parser.parse();

        assertNotNull(node);
        // The node for a simple keyword is a FormattingNode (actually SimpleKeywordNode)
        assertTrue("Node should be a FormattingNode", node instanceof FormattingNode);
        assertEquals("Keyword value must be 'msg'", "msg", node.getValue());
        // No options attached
        FormattingNode fnode = (FormattingNode) node;
        assertNull("No options expected, formatInfo should be null", fnode.getFormatInfo());
    }

    @Test
    public void testParseSimpleKeywordWithOption() throws Exception {
        // %msg{foo,bar}
        Parser<Object> parser = newParser("%msg{foo,bar}");
        Node node = parser.parse();

        assertNotNull(node);
        assertTrue(node instanceof FormattingNode);
        FormattingNode fnode = (FormattingNode) node;
        // the underlying SimpleKeywordNode stores the keyword as its value
        assertEquals("msg", node.getValue());

        // Options are stored inside the node (SimpleKeywordNode extends FormattingNode)
        List<String> options = ((SimpleKeywordNode) node).getOptions();
        assertNotNull(options);
        assertEquals(2, options.size());
        assertEquals("foo", options.get(0));
        assertEquals("bar", options.get(1));
    }

    @Test
    public void testParseWithFormatModifier() throws Exception {
        // %5msg   -> min width = 5
        Parser<Object> parser = newParser("%5msg");
        Node node = parser.parse();

        assertNotNull(node);
        assertTrue(node instanceof FormattingNode);
        FormattingNode fnode = (FormattingNode) node;
        FormatInfo fi = fnode.getFormatInfo();
        assertNotNull("FormatInfo must be set when a format modifier is present", fi);
        assertEquals("Minimum width should be parsed as 5", 5, fi.getMin());
        // max is left unspecified -> -1 according to FormatInfo implementation
        assertEquals("Maximum width should be default (-1)", -1, fi.getMax());
    }

    @Test
    public void testParseCompositeKeyword() throws Exception {
        // %replace(%msg){'a','b'}
        Parser<Object> parser = newParser("%replace(%msg){'a','b'}");
        Node node = parser.parse();

        assertNotNull("Composite node must be returned", node);
        assertTrue("Composite node must be a FormattingNode (CompositeNode extends FormattingNode)",
                node instanceof FormattingNode);
        assertEquals("Composite keyword must be 'replace'", "replace", node.getValue());

        // Verify child node
        CompositeNode compNode = (CompositeNode) node;
        Node child = compNode.getChildNode();
        assertNotNull("Composite must have a child node", child);
        assertTrue("Child node must be a SimpleKeywordNode for %msg", child instanceof SimpleKeywordNode);
        assertEquals("Child keyword must be 'msg'", "msg", child.getValue());

        // Verify options attached to the composite node
        List<String> options = compNode.getOptions();
        assertNotNull(options);
        assertEquals(2, options.size());
        assertEquals("'a'", options.get(0));
        assertEquals("'b'", options.get(1));
    }

    @Test
    public void testParseEmptyPatternReturnsNull() throws Exception {
        Parser<Object> parser = newParser("");
        Node node = parser.parse();
        assertNull("Empty pattern should yield a null node", node);
    }

    @Test
    public void testMissingRightParenthesisThrowsScanException() {
        // Pattern with an opening parenthesis but no closing one
        String badPattern = "%replace(%msg";
        try {
            Parser<Object> parser = newParser(badPattern);
            parser.parse();
            fail("Expected ScanException due to missing right parenthesis");
        } catch (ScanException e) {
            String msg = e.getMessage();
            assertTrue("Error message should mention RIGHT_PARENTHESIS",
                    msg.contains("RIGHT_PARENTHESIS"));
            // The parser also adds a link to the documentation URL
            assertTrue("Error message should contain the documentation URL",
                    msg.contains(Parser.MISSING_RIGHT_PARENTHESIS));
        } catch (Exception e) {
            fail("Expected ScanException, got: " + e);
        }
    }

    @Test
    public void testParserConstructorWrapsIllegalArgumentException() {
        // The TokenStream constructor throws IllegalArgumentException when pattern is null.
        // The Parser constructor must wrap it into a ScanException.
        try {
            new Parser<>(null, new RegularEscapeUtil());
            fail("Expected ScanException when pattern is null");
        } catch (ScanException e) {
            assertTrue(e.getMessage().contains("Failed to initialize Parser"));
            assertTrue(e.getCause() instanceof IllegalArgumentException);
        } catch (Exception e) {
            fail("Expected ScanException, got: " + e);
        }
    }

    @Test
    public void testAdvanceAndGetCurrentTokenBehaviour() throws Exception {
        // Pattern with two literals to exercise getNextToken / getCurentToken
        Parser<Object> parser = newParser("first second");
        // First token should be a LITERAL
        Token first = parser.getCurentToken();
        assertNotNull(first);
        assertEquals(Token.LITERAL, first.getType());
        assertEquals("first", first.getValue());

        // Advance pointer
        parser.advanceTokenPointer();

        // Now current token should be the second literal
        Token second = parser.getCurentToken();
        assertNotNull(second);
        assertEquals(Token.LITERAL, second.getType());
        assertEquals("second", second.getValue());

        // getNextToken should return the same token and move pointer forward
        Token next = parser.getNextToken();
        assertSame("getNextToken should return the same token as getCurentToken", second, next);
        // After consuming the second token, there should be no more tokens
        assertNull("No more tokens expected", parser.getCurentToken());
    }

    @Test
    public void testExpectNotNullThrowsIllegalStateException() throws Exception {
        // Directly invoke a private helper via reflection to ensure the defensive check works.
        Parser<Object> parser = newParser("%msg");
        java.lang.reflect.Method m = Parser.class.getDeclaredMethod("expectNotNull", Token.class, String.class);
        m.setAccessible(true);
        try {
            m.invoke(parser, new Object[]{null, "something"});
            fail("Expected IllegalStateException because token is null");
        } catch (java.lang.reflect.InvocationTargetException ite) {
            Throwable cause = ite.getCause();
            assertTrue(cause instanceof IllegalStateException);
            assertTrue(cause.getMessage().contains("All tokens consumed but was expecting"));
        }
    }
}
