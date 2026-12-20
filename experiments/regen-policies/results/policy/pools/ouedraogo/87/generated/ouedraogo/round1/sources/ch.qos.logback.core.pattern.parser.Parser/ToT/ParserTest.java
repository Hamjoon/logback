package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.pattern.IdentityCompositeConverter;
import ch.qos.logback.core.pattern.ReplacingCompositeConverter;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class ParserTest {

    /**
     * Helper method to create a Parser with a given pattern.
     */
    private Parser<Object> parser(String pattern) throws ScanException {
        // Use the constructor that accepts a pattern string and the default escape util.
        return new Parser<>(pattern, new RegularEscapeUtil());
    }

    /**
     * Test that a plain literal pattern is parsed into a literal Node.
     */
    @Test
    public void testParseLiteral() throws Exception {
        Parser<Object> p = parser("hello world");
        Node result = p.parse();

        // The parser should return a Node of type LITERAL with the exact value.
        assertEquals(Node.LITERAL, result.getType());
        assertEquals("hello world", result.getValue());

        // No next node should be present.
        assertNull(result.getNext());
    }

    /**
     * Test that a simple conversion keyword ("%msg") is parsed into a FormattingNode
     * whose value equals the keyword and that no formatInfo is attached.
     */
    @Test
    public void testParseSimpleKeyword() throws Exception {
        Parser<Object> p = parser("%msg");
        Node result = p.parse();

        // The node should be a FormattingNode (SimpleKeywordNode extends FormattingNode)
        assertTrue(result instanceof FormattingNode);
        assertEquals("msg", result.getValue());

        // No format info should be set for a plain keyword.
        FormattingNode fn = (FormattingNode) result;
        assertNull(fn.getFormatInfo());

        // No further nodes.
        assertNull(result.getNext());
    }

    /**
     * Test parsing of a keyword with a format modifier ("%5msg").
     * The resulting FormattingNode must contain a FormatInfo reflecting the modifier.
     */
    @Test
    public void testParseKeywordWithFormatModifier() throws Exception {
        Parser<Object> p = parser("%5msg");
        Node result = p.parse();

        assertTrue(result instanceof FormattingNode);
        assertEquals("msg", result.getValue());

        FormattingNode fn = (FormattingNode) result;
        FormatInfo fi = fn.getFormatInfo();
        assertNotNull(fi);
        // The modifier "5" means min = 5, max = Integer.MAX_VALUE (default)
        assertEquals(5, fi.getMin());
        // max is not set by a single number modifier; it stays at Integer.MAX_VALUE
        assertEquals(Integer.MAX_VALUE, fi.getMax());
    }

    /**
     * Test parsing of a composite converter ("%replace(%msg){'foo','bar'}").
     * The returned node must be a CompositeNode (subclass of FormattingNode) with a child node,
     * and the options list must contain the two replacement strings.
     */
    @Test
    public void testParseCompositeConverter() throws Exception {
        Parser<Object> p = parser("%replace(%msg){'foo','bar'}");
        Node result = p.parse();

        // The top node should be a CompositeNode (which extends FormattingNode)
        assertTrue(result instanceof FormattingNode);
        assertEquals("replace", result.getValue());

        // The composite node must have a child node representing the inner %msg
        Node child = ((CompositeNode) result).getChildNode();
        assertNotNull(child);
        assertEquals("msg", child.getValue());

        // Verify that the options list contains the two strings
        FormattingNode fn = (FormattingNode) result;
        assertNotNull(fn.getOptions());
        assertEquals(2, fn.getOptions().size());
        assertEquals("foo", fn.getOptions().get(0));
        assertEquals("bar", fn.getOptions().get(1));
    }

    /**
     * Test that a missing right parenthesis in a composite expression triggers a ScanException.
     */
    @Test(expected = ScanException.class)
    public void testCompositeMissingRightParenthesis() throws Exception {
        Parser<Object> p = parser("%replace(%msg{'foo','bar'}"); // missing ')'
        p.parse(); // should throw ScanException
    }

    /**
     * Test the private helper expectNotNull via direct package access.
     * When the current token is null, it must throw IllegalStateException.
     */
    @Test(expected = IllegalStateException.class)
    public void testExpectNotNullThrowsWhenTokenMissing() throws Exception {
        Parser<Object> p = parser(""); // empty pattern => no tokens
        // Directly invoke the helper that should fail inside E()
        p.E(); // inside E() -> T() -> expectNotNull will be called with null
    }

    /**
     * Test that advanceTokenPointer correctly moves the internal pointer.
     */
    @Test
    public void testAdvanceTokenPointer() throws Exception {
        Parser<Object> p = parser("abc");
        // At start, current token should be the literal token for "abc"
        Token first = p.getCurentToken();
        assertNotNull(first);
        assertEquals(Token.LITERAL, first.getType());

        // Advance the pointer
        p.advanceTokenPointer();

        // After advancing, there should be no more tokens
        assertNull(p.getCurentToken());
        assertNull(p.getNextToken());
    }

    /**
     * Test compile() creates a concrete Converter for a simple literal pattern.
     */
    @Test
    public void testCompileLiteralProducesConverter() throws Exception {
        Parser<Object> p = parser("plain");
        Node top = p.parse();

        // Use the default composite converter map supplied by the Parser class.
        Map<String, String> map = Parser.DEFAULT_COMPOSITE_CONVERTER_MAP;

        Converter<Object> converter = p.compile(top, map);
        assertNotNull(converter);
        // The converter returned for a literal should be an IdentityCompositeConverter.
        assertTrue(converter instanceof IdentityCompositeConverter);
    }

    /**
     * Test that parsing a pattern containing multiple consecutive converters builds a linked list of nodes.
     */
    @Test
    public void testParseMultipleConvertersLinkedList() throws Exception {
        Parser<Object> p = parser("%msg%level");
        Node first = p.parse();

        // First node should be the %msg node
        assertEquals("msg", first.getValue());
        assertTrue(first instanceof FormattingNode);

        // The next node should be the %level node
        Node second = first.getNext();
        assertNotNull(second);
        assertEquals("level", second.getValue());
        assertTrue(second instanceof FormattingNode);
        assertNull(second.getNext());
    }

    /**
     * Test that Eopt correctly returns null when the end of token stream is reached.
     */
    @Test
    public void testEoptReturnsNullAtEnd() throws Exception {
        Parser<Object> p = parser("%msg");
        // After parsing the single conversion, the pointer is at the end.
        p.parse(); // consumes all tokens

        // Manually invoke Eopt – it should see no current token and return null.
        Node eopt = p.Eopt();
        assertNull(eopt);
    }
}
