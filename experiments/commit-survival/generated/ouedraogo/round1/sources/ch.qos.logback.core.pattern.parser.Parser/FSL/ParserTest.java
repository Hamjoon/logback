package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;

public class ParserTest {

    /**
     * Verify that a plain literal (no leading '%') is parsed into a simple {@link Node}
     * whose value equals the literal string.
     */
    @Test
    public void testParseLiteral() throws ScanException {
        String pattern = "plainLiteral";
        Parser<Object> parser = new Parser<>(pattern, new RegularEscapeUtil());
        Node result = parser.parse();

        assertNotNull("Resulting node must not be null", result);
        // the node type for a literal is Token.LITERAL
        assertEquals("Node type should be LITERAL", Token.LITERAL, result.getType());
        assertEquals("Literal value must be preserved", pattern, result.getValue());
        assertNull("Literal node must not have a next node", result.getNext());
    }

    /**
     * Verify that a simple conversion word (e.g. %msg) is parsed into a {@link FormattingNode}
     * whose value is the keyword and that no format information is attached.
     */
    @Test
    public void testParseSimpleKeyword() throws ScanException {
        String pattern = "%msg";
        Parser<Object> parser = new Parser<>(pattern, new RegularEscapeUtil());
        Node result = parser.parse();

        assertNotNull(result);
        // after the leading '%', the parser creates a FormattingNode (SimpleKeywordNode)
        assertTrue("Result should be a FormattingNode", result instanceof FormattingNode);
        assertEquals("Keyword must be 'msg'", "msg", result.getValue());
        assertNull("No format info should be present", ((FormattingNode) result).getFormatInfo());
        assertNull("No next node expected", result.getNext());
    }

    /**
     * Verify that a format modifier (e.g. %5.10msg) is correctly turned into a {@link FormatInfo}
     * object attached to the resulting {@link FormattingNode}.
     */
    @Test
    public void testParseFormatModifier() throws ScanException {
        String pattern = "%5.10msg";
        Parser<Object> parser = new Parser<>(pattern, new RegularEscapeUtil());
        Node result = parser.parse();

        assertNotNull(result);
        assertTrue(result instanceof FormattingNode);
        FormattingNode fmtNode = (FormattingNode) result;
        assertEquals("Keyword must be 'msg'", "msg", fmtNode.getValue());

        FormatInfo fi = fmtNode.getFormatInfo();
        assertNotNull("FormatInfo must be set", fi);
        assertEquals("Minimum width must be parsed as 5", 5, fi.getMin());
        assertEquals("Maximum width must be parsed as 10", 10, fi.getMax());
    }

    /**
     * Verify that a composite converter (e.g. %replace(%msg){'foo','bar'})
     * is parsed into a composite {@link FormattingNode} whose child node is the inner
     * conversion (%msg). The composite node should also expose the keyword "replace".
     */
    @Test
    public void testParseCompositeWithOption() throws ScanException {
        // The option part (inside {...}) is optional for the parser; we only need a closing ')'
        String pattern = "%replace(%msg){'foo','bar'}";
        Parser<Object> parser = new Parser<>(pattern, new RegularEscapeUtil());
        Node result = parser.parse();

        assertNotNull("Composite node must not be null", result);
        // Composite converters are also FormattingNode instances
        assertTrue("Result must be a FormattingNode (composite)", result instanceof FormattingNode);
        assertEquals("Composite keyword must be 'replace'", "replace", result.getValue());

        // The composite node should have a child node representing the inner %msg conversion
        try {
            java.lang.reflect.Method getChildNodeMethod = result.getClass().getMethod("getChildNode");
            Object child = getChildNodeMethod.invoke(result);
            assertNotNull("Composite must contain a child node", child);
            assertTrue("Child node must be a FormattingNode", child instanceof FormattingNode);
            assertEquals("Inner keyword must be 'msg'", "msg", ((Node) child).getValue());
        } catch (Exception e) {
            fail("Reflection failed while accessing child node: " + e);
        }
    }

    /**
     * Verify that the parser throws a {@link ScanException} when a composite converter
     * is missing its closing right parenthesis.
     */
    @Test
    public void testParseCompositeMissingRightParenthesis() {
        String pattern = "%replace(%msg"; // missing ')'
        try {
            Parser<Object> parser = new Parser<>(pattern, new RegularEscapeUtil());
            parser.parse();
            fail("Expected ScanException due to missing right parenthesis");
        } catch (ScanException e) {
            // Expected path – ensure the message mentions RIGHT_PARENTHESIS
            assertTrue("Exception message should contain 'RIGHT_PARENTHESIS'",
                    e.getMessage().contains("RIGHT_PARENTHESIS"));
            // also ensure the URL constant is part of the error chain (added by addError)
            assertTrue("Cause chain should contain missing parenthesis URL",
                    e.getMessage().contains(Parser.MISSING_RIGHT_PARENTHESIS));
        }
    }

    /**
     * Verify that the internal helper methods correctly advance the token pointer.
     * This test drives the parser manually using the protected methods via a subclass
     * (allowed because the subclass lives in the same package).
     */
    @Test
    public void testTokenPointerAdvancement() throws Exception {
        // Simple pattern with two literals separated by a percent conversion
        String pattern = "A%msgB";
        Parser<Object> parser = new Parser<>(pattern, new RegularEscapeUtil());

        // Use reflection to invoke the protected methods
        java.lang.reflect.Method getCurentToken = Parser.class.getDeclaredMethod("getCurentToken");
        java.lang.reflect.Method getNextToken = Parser.class.getDeclaredMethod("getNextToken");
        java.lang.reflect.Method advanceTokenPointer = Parser.class.getDeclaredMethod("advanceTokenPointer");
        getCurentToken.setAccessible(true);
        getNextToken.setAccessible(true);
        advanceTokenPointer.setAccessible(true);

        // First token should be a LITERAL ("A")
        Token first = (Token) getCurentToken.invoke(parser);
        assertEquals("First token type must be LITERAL", Token.LITERAL, first.getType());
        assertEquals("First token value", "A", first.getValue());

        // Advance and fetch next token – should be PERCENT
        advanceTokenPointer.invoke(parser);
        Token second = (Token) getCurentToken.invoke(parser);
        assertEquals("Second token type must be PERCENT", Token.PERCENT, second.getType());

        // Advance once more – the next token (via getNextToken) should be the SIMPLE_KEYWORD "msg"
        advanceTokenPointer.invoke(parser);
        Token third = (Token) getNextToken.invoke(parser);
        assertEquals("Third token type must be SIMPLE_KEYWORD", Token.SIMPLE_KEYWORD, third.getType());
        assertEquals("Keyword token value", "msg", third.getValue());

        // Finally, the following token should be the second literal "B"
        Token fourth = (Token) getCurentToken.invoke(parser);
        assertEquals("Fourth token type must be LITERAL", Token.LITERAL, fourth.getType());
        assertEquals("Fourth token value", "B", fourth.getValue());
    }
}
