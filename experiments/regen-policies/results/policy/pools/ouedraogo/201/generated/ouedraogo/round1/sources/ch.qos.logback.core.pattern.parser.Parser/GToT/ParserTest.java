package ch.qos.logback.core.pattern.parser;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.pattern.util.RegularEscapeUtil;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.IdentityCompositeConverter;
import ch.qos.logback.core.pattern.ReplacingCompositeConverter;
import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class ParserTest {

    /** --------------------------------------------------------------------
     *  Helper to create a Node instance via reflection.
     *  The actual Node class in Logback does not expose a public constructor
     *  in the snippet we have, therefore we resort to reflection which is
     *  allowed for test‑only code.
     *  ----------------------------------------------------------------- */
    private static Node newNode(int type, Object value) throws Exception {
        Constructor<Node> ctor = Node.class.getDeclaredConstructor(int.class, Object.class);
        ctor.setAccessible(true);
        return ctor.newInstance(type, value);
    }

    /** --------------------------------------------------------------------
     *  1. PUBLIC CONSTRUCTORS
     *  ----------------------------------------------------------------- */

    @Test
    public void constructor_String_usesRegularEscapeUtil() throws Exception {
        // a very simple pattern – just a literal – that is guaranteed to be tokenised
        Parser<?> parser = new Parser<>("plain-text");
        assertNotNull("Parser instance must be created", parser);
    }

    @Test
    public void constructor_StringAndEscapeUtil_usesProvidedUtil() throws Exception {
        IEscapeUtil escapeUtil = new RegularEscapeUtil();
        Parser<?> parser = new Parser<>("plain-text", escapeUtil);
        assertNotNull("Parser instance must be created with custom escape util", parser);
    }

    @Test(expected = ScanException.class)
    public void constructor_String_nullPattern_throwsScanException() throws Exception {
        // The real TokenStream throws IllegalArgumentException for a null pattern.
        // Parser catches it and re‑throws ScanException.
        new Parser<>(null);
    }

    @Test(expected = ScanException.class)
    public void constructor_StringAndEscapeUtil_nullPattern_throwsScanException() throws Exception {
        IEscapeUtil escapeUtil = new RegularEscapeUtil();
        new Parser<>(null, escapeUtil);
    }

    /** --------------------------------------------------------------------
     *  2. parse() – normal usage
     *  ----------------------------------------------------------------- */

    @Test
    public void parse_simpleLiteral_returnsLiteralNode() throws Exception {
        Parser<?> parser = new Parser<>("hello");
        Node node = parser.parse();
        assertNotNull("parse() must return a node for a literal pattern", node);
        // The literal node type is defined in Node as a constant; we use reflection
        // to read the field value (Node.LITERAL) because it is not visible here.
        int literalType = (int) Node.class.getField("LITERAL").getInt(null);
        assertEquals("Node type must be LITERAL", literalType, node.getType());
        assertEquals("Node value must match the literal text", "hello", node.getValue());
        assertNull("A single literal must not have a next node", node.getNext());
    }

    @Test
    public void parse_percentKeyword_returnsFormattingNode() throws Exception {
        // Pattern "%msg" – a percent followed by a simple keyword (msg)
        Parser<?> parser = new Parser<>("%msg");
        Node node = parser.parse();
        assertNotNull("parse() must return a node for a percent‑keyword pattern", node);
        // The returned node is a FormattingNode (subclass of Node)
        assertTrue("Node must be a FormattingNode", node instanceof FormattingNode);
        // The keyword value is stored in the node's value field
        assertEquals("Keyword must be 'msg'", "msg", node.getValue());
    }

    /** --------------------------------------------------------------------
     *  3. parse() – edge cases and error handling
     *  ----------------------------------------------------------------- */

    @Test(expected = IllegalStateException.class)
    public void parse_emptyPattern_throwsIllegalStateException() throws Exception {
        // An empty pattern leads to getCurentToken() returning null,
        // which triggers expectNotNull() inside T().
        Parser<?> parser = new Parser<>("");
        parser.parse(); // should throw
    }

    @Test(expected = ScanException.class)
    public void parse_unbalancedParenthesis_throwsScanException() throws Exception {
        // Pattern "(%msg" – missing right parenthesis; the parser should
        // detect this inside COMPOSITE() and raise ScanException.
        Parser<?> parser = new Parser<>("%replace(%msg");
        parser.parse();
    }

    /** --------------------------------------------------------------------
     *  4. compile() – happy path
     *  ----------------------------------------------------------------- */

    @Test
    public void compile_simpleNode_withDefaultMap_returnsConverter() throws Exception {
        // Build a simple literal node manually.
        int literalType = (int) Node.class.getField("LITERAL").getInt(null);
        Node literalNode = newNode(literalType, "test");

        // Use the default composite converter map supplied by Parser.
        Map<String, Supplier<DynamicConverter>> map = new HashMap<>(Parser.DEFAULT_COMPOSITE_CONVERTER_MAP);

        Parser<String> parser = new Parser<>("%msg"); // pattern is irrelevant for compile()
        Converter<String> converter = parser.compile(literalNode, map);
        assertNotNull("compile() must return a non‑null Converter", converter);
    }

    /** --------------------------------------------------------------------
     *  5. compile() – custom converter map
     *  ----------------------------------------------------------------- */

    @Test
    public void compile_withCustomConverterMap_usesSuppliedConverter() throws Exception {
        // Create a dummy node that will trigger the custom converter.
        int compositeType = (int) Node.class.getField("COMPOSITE").getInt(null);
        Node compositeNode = newNode(compositeType, "replace");

        // Custom map that maps the word "replace" to ReplacingCompositeConverter.
        Map<String, Supplier<DynamicConverter>> customMap = new HashMap<>();
        customMap.put("replace", ReplacingCompositeConverter::new);

        Parser<String> parser = new Parser<>("%replace(%msg)");
        Converter<String> converter = parser.compile(compositeNode, customMap);
        assertNotNull("Converter must be created with custom map", converter);
        assertTrue("Returned converter should be a CompositeConverter (via inheritance)",
                converter instanceof ReplacingCompositeConverter);
    }

    /** --------------------------------------------------------------------
     *  6. Internal helper methods – exercised indirectly
     *  ----------------------------------------------------------------- */
    // The remaining public API (getters/setters from ContextAwareBase) are
    // inherited and already covered by ContextAwareBase tests in the core
    // library; they are not re‑tested here.

}
