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
import ch.qos.logback.core.pattern.parser.Token;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.FormattingNode;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ParserTest {

    /** --------------------------------------------------------------------
     *  1.  List of public methods (including constructors) of Parser<E>
     * -------------------------------------------------------------------- */
    // public Parser(String pattern) throws ScanException
    // public Parser(String pattern, IEscapeUtil escapeUtil) throws ScanException
    // public Converter<E> compile(final Node top,
    //                              Map<String, Supplier<DynamicConverter>> converterMap)
    // public Node parse() throws ScanException

    /** --------------------------------------------------------------------
     *  2.  Basic sanity tests for each public method
     * -------------------------------------------------------------------- */

    /** Test that a plain literal pattern is parsed into a LITERAL node. */
    @Test
    public void testParseLiteral() throws Exception {
        Parser<?> parser = new Parser<>("plainText");
        Node node = parser.parse();
        assertNotNull("parse() must not return null for a simple literal", node);
        // Node.LITERAL is a public constant defined in Node
        assertEquals("Node type must be LITERAL", Node.LITERAL, node.getType());
        assertEquals("Node value must match the literal text", "plainText", node.getValue());
    }

    /** Test that a simple percent‑keyword pattern is parsed into a FormattingNode. */
    @Test
    public void testParseSimpleKeyword() throws Exception {
        Parser<?> parser = new Parser<>("%msg");
        Node node = parser.parse();
        assertNotNull("parse() must not return null for %msg", node);
        // The node should be a FormattingNode (SimpleKeywordNode extends FormattingNode)
        assertTrue("Node should be a FormattingNode", node instanceof FormattingNode);
        assertEquals("Keyword value must be 'msg'", "msg", node.getValue());
    }

    /** Test that a composite keyword with an option list is parsed without error. */
    @Test
    public void testParseCompositeWithOption() throws Exception {
        // %replace(%msg){'a','b'}
        String pattern = "%replace(%msg){'a','b'}";
        Parser<?> parser = new Parser<>(pattern);
        Node node = parser.parse();
        assertNotNull("Composite pattern should be parsed", node);
        assertTrue("Root node must be a FormattingNode", node instanceof FormattingNode);
        assertEquals("Root keyword must be 'replace'", "replace", node.getValue());
    }

    /** Test that the constructor which receives a null pattern throws ScanException. */
    @Test(expected = ScanException.class)
    public void testConstructorNullPatternThrows() throws Exception {
        // The Parser constructor catches IllegalArgumentException and re‑throws ScanException
        new Parser<>(null);
    }

    /** Test that compile() returns a non‑null Converter when supplied with a proper map. */
    @Test
    public void testCompileWithDefaultMap() throws Exception {
        Parser<?> parser = new Parser<>("%msg");
        Node top = parser.parse();
        assertNotNull("Parsed node must not be null", top);

        // Use the static DEFAULT_COMPOSITE_CONVERTER_MAP provided by Parser
        Map<String, Supplier<DynamicConverter>> map = Parser.DEFAULT_COMPOSITE_CONVERTER_MAP;

        Converter<?> converter = parser.compile(top, map);
        assertNotNull("compile() must return a non‑null Converter", converter);
    }

    /** --------------------------------------------------------------------
     *  3.  Edge‑case and exception handling tests
     * -------------------------------------------------------------------- */

    /** A pattern missing the right parenthesis must raise ScanException. */
    @Test(expected = ScanException.class)
    public void testParseMissingRightParenthesisThrows() throws Exception {
        // %replace(%msg   <-- missing ')'
        String badPattern = "%replace(%msg";
        Parser<?> parser = new Parser<>(badPattern);
        parser.parse(); // should throw ScanException
    }

    /** An empty pattern should result in a null Node (no tokens). */
    @Test
    public void testParseEmptyPatternReturnsNullNode() throws Exception {
        Parser<?> parser = new Parser<>("");
        Node node = parser.parse();
        assertNull("Empty pattern should yield a null Node", node);
    }

    /** Test that a format modifier preceding a keyword is handled correctly. */
    @Test
    public void testParseWithFormatModifier() throws Exception {
        // Example: "%5msg" – format modifier "5"
        String pattern = "%5msg";
        Parser<?> parser = new Parser<>(pattern);
        Node node = parser.parse();
        assertNotNull("Node must not be null for pattern with format modifier", node);
        assertTrue("Node must be a FormattingNode", node instanceof FormattingNode);
        FormattingNode fNode = (FormattingNode) node;
        FormatInfo fi = fNode.getFormatInfo();
        assertNotNull("FormatInfo must be attached", fi);
        assertEquals("Minimum width should be parsed as 5", 5, fi.getMin());
    }

    /** Test that an option token following a simple keyword is captured. */
    @Test
    public void testParseSimpleKeywordWithOption() throws Exception {
        // %msg{option1,option2}
        String pattern = "%msg{option1,option2}";
        Parser<?> parser = new Parser<>(pattern);
        Node node = parser.parse();
        assertNotNull("Node must not be null for keyword with options", node);
        assertTrue("Node must be a FormattingNode", node instanceof FormattingNode);
        // The concrete SimpleKeywordNode stores options internally; we verify via reflection
        // because SimpleKeywordNode does not expose a public getter.
        java.lang.reflect.Method getOptionsMethod = node.getClass()
                .getDeclaredMethod("getOptions");
        getOptionsMethod.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> options = (List<String>) getOptionsMethod.invoke(node);
        assertThat("Option list must contain two entries", options, Matchers.contains("option1", "option2"));
    }

    /** Verify that passing a custom IEscapeUtil does not affect parsing of a simple pattern. */
    @Test
    public void testParserWithCustomEscapeUtil() throws Exception {
        IEscapeUtil customEscapeUtil = new RegularEscapeUtil(); // RegularEscapeUtil implements IEscapeUtil
        Parser<?> parser = new Parser<>("plainText", customEscapeUtil);
        Node node = parser.parse();
        assertNotNull("Parsing must succeed with a custom escape util", node);
        assertEquals("Node type must be LITERAL", Node.LITERAL, node.getType());
    }

}
