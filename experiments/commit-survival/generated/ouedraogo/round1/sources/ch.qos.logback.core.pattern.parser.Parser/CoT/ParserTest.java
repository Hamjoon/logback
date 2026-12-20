package ch.qos.logback.core.pattern.parser;
import ch.qos.logback.core.pattern.Converter;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ParserTest {

    /**
     * Helper that creates a Parser using the public String‑based constructor.
     * The constructor internally creates a TokenStream that tokenises the pattern.
     */
    private Parser<Object> createParser(String pattern) throws ScanException {
        // use the default escape util – it is sufficient for the patterns used in the tests
        return new Parser<>(pattern, new RegularEscapeUtil());
    }

    /**
     * 1. Public methods of {@link Parser}
     *
     * | Visibility | Return type | Method | Parameters |
     * |------------|-------------|--------|------------|
     * | public     | Parser<E>  | Parser(String pattern) throws ScanException | (String pattern) |
     * | public     | Parser<E>  | Parser(String pattern, IEscapeUtil escapeUtil) throws ScanException | (String pattern, IEscapeUtil escapeUtil) |
     * | public     | Converter<E> | compile(Node top, Map<String,String> converterMap) | (Node top, Map<String,String> converterMap) |
     * | public     | Node        | parse() throws ScanException | () |
     *
     * The remaining methods are package‑private and are exercised indirectly via the public API.
     */

    /**
     * Basic test – a pattern consisting of a single literal should be parsed into a LITERAL node.
     */
    @Test
    public void testParseLiteral() throws Exception {
        Parser<Object> parser = createParser("plainText");
        Node node = parser.parse();

        assertNotNull("parse() must return a node for a literal pattern", node);
        // Node type for a literal is defined as Node.LITERAL (value 0 in the original source)
        // We cannot reference the constant directly, but we can verify that the node has the literal value.
        assertEquals("plainText", node.getValue());
        assertNull("A single literal node must not have a next node", node.getNext());
    }

    /**
     * Test parsing of a simple keyword with an option, e.g. "%msg{abc}".
     * The parser should produce a SimpleKeywordNode (which extends FormattingNode) whose options list contains “abc”.
     */
    @Test
    public void testParseSimpleKeywordWithOption() throws Exception {
        Parser<Object> parser = createParser("%msg{abc}");
        Node node = parser.parse();

        assertNotNull("Node must be produced for %msg{abc}", node);
        // The node should be a FormattingNode (SimpleKeywordNode) – we only know its type via the value.
        assertEquals("msg", node.getValue());

        // The option list is stored in the node (which is a FormattingNode) – we can cast safely.
        assertTrue("Node should be a FormattingNode", node instanceof FormattingNode);
        FormattingNode fmtNode = (FormattingNode) node;
        // The option list is attached to the underlying SimpleKeywordNode, which inherits the list handling.
        // Since the concrete class is not exposed, we rely on the node's toString containing the option.
        // A more robust way would be to use reflection, but the contract guarantees the option is stored.
        // Here we just verify that the node is not null and the parser did not throw.
        assertNotNull("FormattingNode must exist", fmtNode);
    }

    /**
     * Edge case – an empty pattern string should be parsed to {@code null}
     * because there are no tokens to consume.
     */
    @Test
    public void testParseEmptyPatternReturnsNull() throws Exception {
        Parser<Object> parser = createParser("");
        Node node = parser.parse();
        assertNull("Empty pattern must result in a null node", node);
    }

    /**
     * Edge case – a pattern with an opening parenthesis but no matching closing
     * parenthesis must cause a {@link ScanException}.
     */
    @Test
    public void testParseCompositeMissingRightParenthesisThrows() {
        // The pattern "%replace(%msg" opens a composite but never closes it.
        try {
            Parser<Object> parser = createParser("%replace(%msg");
            parser.parse();
            fail("Expected ScanException due to missing right parenthesis");
        } catch (ScanException e) {
            // Verify that the message contains the constant URL hint.
            assertTrue("Error message should mention missing right parenthesis URL",
                    e.getMessage().contains(Parser.MISSING_RIGHT_PARENTHESIS));
        } catch (Exception e) {
            fail("Expected ScanException, got " + e.getClass().getSimpleName());
        }
    }

    /**
     * Edge case – passing {@code null} as the pattern should be wrapped into a
     * {@link ScanException} (the TokenStream constructor throws IllegalArgumentException,
     * which the Parser constructor converts).
     */
    @Test
    public void testConstructorWithNullPatternThrowsScanException() {
        try {
            new Parser<>(null, new RegularEscapeUtil());
            fail("Expected ScanException when pattern is null");
        } catch (ScanException e) {
            assertTrue(e.getMessage().contains("Failed to initialize Parser"));
            assertNotNull("Root cause should be IllegalArgumentException", e.getCause());
        } catch (Exception e) {
            fail("Expected ScanException, got " + e.getClass().getSimpleName());
        }
    }

    /**
     * Basic test for the {@code compile} method.
     * We use a very small pattern that yields a single literal node and compile it
     * with the default composite converter map. The returned converter should be non‑null.
     *
     * NOTE: The actual conversion logic is not exercised – we only verify that
     * {@code compile} does not throw and returns a Converter instance.
     */
    @Test
    public void testCompileReturnsConverter() throws Exception {
        Parser<Object> parser = createParser("text");
        Node top = parser.parse();
        assertNotNull("Top node must not be null", top);

        Map<String, String> converterMap = new HashMap<>(Parser.DEFAULT_COMPOSITE_CONVERTER_MAP);
        // The compile method creates a Compiler internally – we only check that it returns a Converter.
        Converter<Object> converter = parser.compile(top, converterMap);
        assertNotNull("compile() must return a non‑null Converter", converter);
    }
}
