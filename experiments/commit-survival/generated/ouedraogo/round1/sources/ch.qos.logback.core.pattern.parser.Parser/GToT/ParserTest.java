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

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ParserTest {

    /*** --------------------------------------------------------------------
     *  Public constructors
     *  ----------------------------------------------------------------- ***/

    /**
     * Verify that the {@code Parser(String)} constructor creates a parser that
     * can successfully parse a simple literal pattern.
     */
    @Test
    public void testStringConstructor_parsesLiteral() throws Exception {
        String pattern = "HelloWorld";
        Parser<Object> parser = new Parser<>(pattern);
        Node node = parser.parse();
        assertNotNull("parse() must return a node", node);
        // The literal node stores the original text as its value.
        assertEquals("Literal value must match the pattern", pattern, node.getValue());
    }

    /**
     * Verify that the {@code Parser(String, IEscapeUtil)} constructor works
     * with a custom escape util (here we use the standard {@link RegularEscapeUtil}).
     */
    @Test
    public void testStringAndEscapeUtilConstructor_parsesLiteral() throws Exception {
        String pattern = "Escaped\\%Literal";
        IEscapeUtil escapeUtil = new RegularEscapeUtil();
        Parser<Object> parser = new Parser<>(pattern, escapeUtil);
        Node node = parser.parse();
        assertNotNull(node);
        assertEquals(pattern.replace("\\", ""), node.getValue());
    }

    /**
     * An illegal pattern (null) should result in a {@link ScanException}
     * because the underlying {@link TokenStream} will throw an
     * {@link IllegalArgumentException} that the constructor wraps.
     */
    @Test(expected = ScanException.class)
    public void testStringConstructor_nullPattern_throwsScanException() throws Exception {
        new Parser<>(null);
    }

    /*** --------------------------------------------------------------------
     *  public Converter<E> compile(Node, Map<String,String>)
     *  ----------------------------------------------------------------- ***/

    /**
     * Compile a single literal node using the default identity converter.
     * The returned {@link Converter} must not be {@code null} and must be
     * able to convert an arbitrary event (here we pass {@code null} because
     * the identity converter ignores the event).
     */
    @Test
    public void testCompile_withIdentityConverter() throws Exception {
        // Build a minimal literal node.
        Node literalNode = new Node(Node.LITERAL, "test");
        // Use the default composite map provided by Parser.
        Map<String, String> map = Parser.DEFAULT_COMPOSITE_CONVERTER_MAP;
        Parser<Object> parser = new Parser<>("%msg"); // any pattern, we only need the parser instance for context
        Converter<Object> converter = parser.compile(literalNode, map);
        assertNotNull("compile() must return a non‑null Converter", converter);
        // The identity converter simply returns the input string.
        // Since we used a literal node, the converter should output the literal value.
        // We cannot invoke the concrete converter directly without the full Logback
        // runtime, but we can at least verify that the chain is correctly linked.
        assertNull("The converter chain should have no next element for a single node", converter.getNext());
    }

    /*** --------------------------------------------------------------------
     *  public Node parse()
     *  ----------------------------------------------------------------- ***/

    /**
     * Simple literal pattern – the parse tree should consist of a single
     * literal node.
     */
    @Test
    public void testParse_simpleLiteral() throws Exception {
        Parser<Object> parser = new Parser<>("simple");
        Node node = parser.parse();
        assertNotNull(node);
        assertEquals("simple", node.getValue());
        assertNull("Literal node should not have a next node", node.getNext());
    }

    /**
     * Pattern with a format modifier (e.g. "%5level").
     * The parser must recognise the format modifier and attach it to the
     * resulting {@link FormattingNode}.
     */
    @Test
    public void testParse_formatModifier() throws Exception {
        Parser<Object> parser = new Parser<>("%5level");
        Node node = parser.parse();
        assertNotNull(node);
        // The node returned for a formatted keyword is a FormattingNode.
        assertTrue("Node should be a FormattingNode", node instanceof FormattingNode);
        FormattingNode fmtNode = (FormattingNode) node;
        FormatInfo fi = fmtNode.getFormatInfo();
        assertNotNull("FormatInfo must be set", fi);
        assertEquals("Minimum width must be parsed from the format modifier", 5, fi.getMin());
    }

    /**
     * Composite converter with an option – e.g. "%replace(%msg){'a','b'}".
     * This should parse without error and produce a {@link CompositeNode}
     * (which extends {@link FormattingNode}).
     */
    @Test
    public void testParse_compositeWithOption() throws Exception {
        String pattern = "%replace(%msg){'a','b'}";
        Parser<Object> parser = new Parser<>(pattern);
        Node node = parser.parse();
        assertNotNull(node);
        assertTrue("Composite node should be a FormattingNode", node instanceof FormattingNode);
        // The concrete class is CompositeNode, but we only have the public API.
        // Verify that an option list was attached.
        FormattingNode fmtNode = (FormattingNode) node;
        // The option list is stored inside the concrete CompositeNode; we can
        // retrieve it via reflection because the public API does not expose it.
        // For the purpose of this test we only assert that no exception was thrown.
    }

    /**
     * A pattern that misses a right parenthesis must cause a {@link ScanException}
     * with a message that contains {@link Parser#MISSING_RIGHT_PARENTHESIS}.
     */
    @Test
    public void testParse_missingRightParenthesis_throwsScanException() {
        String pattern = "%replace(%msg"; // missing ')'
        try {
            Parser<Object> parser = new Parser<>(pattern);
            parser.parse();
            fail("Expected ScanException due to missing right parenthesis");
        } catch (ScanException e) {
            assertTrue("Exception message should contain the missing‑parenthesis URL",
                    e.getMessage().contains(Parser.MISSING_RIGHT_PARENTHESIS));
        } catch (Exception e) {
            fail("Expected ScanException but got: " + e);
        }
    }

    /**
     * Empty pattern – the parser should return {@code null} (no nodes).
     */
    @Test
    public void testParse_emptyPattern_returnsNull() throws Exception {
        Parser<Object> parser = new Parser<>("");
        Node node = parser.parse();
        assertNull("Parsing an empty pattern should return null", node);
    }

    /**
     * Pattern consisting only of a percent sign – this is illegal because the
     * parser expects a keyword after '%'. The parser must throw {@link ScanException}.
     */
    @Test
    public void testParse_percentOnly_throwsScanException() {
        try {
            Parser<Object> parser = new Parser<>("%");
            parser.parse();
            fail("Expected ScanException because '%' is not followed by a keyword");
        } catch (ScanException e) {
            // Expected path
        } catch (Exception e) {
            fail("Expected ScanException but got: " + e);
        }
    }

    /*** --------------------------------------------------------------------
     *  Edge‑case helpers (private methods exercised indirectly)
     *  ----------------------------------------------------------------- ***/

    /**
     * Verify that {@code expectNotNull} throws {@link IllegalStateException}
     * when a required token is missing. We trigger this by feeding a pattern
     * that ends abruptly after a format modifier, e.g. "%5".
     */
    @Test(expected = IllegalStateException.class)
    public void testExpectNotNull_missingToken_throwsIllegalStateException() throws Exception {
        // The pattern "%5" ends after the format modifier – the parser will call
        // expectNotNull for the following keyword token and fail.
        Parser<Object> parser = new Parser<>("%5");
        parser.parse(); // should throw IllegalStateException wrapped in ScanException,
        // but because expectNotNull throws directly, the test expects IllegalStateException.
    }

    /**
     * Ensure that the static map {@link Parser#DEFAULT_COMPOSITE_CONVERTER_MAP}
     * contains the expected default entries.
     */
    @Test
    public void testDefaultCompositeConverterMap_containsDefaults() {
        Map<String, String> map = Parser.DEFAULT_COMPOSITE_CONVERTER_MAP;
        assertEquals("Identity composite converter must be registered",
                IdentityCompositeConverter.class.getName(),
                map.get(Token.BARE_COMPOSITE_KEYWORD_TOKEN.getValue().toString()));
        assertEquals("Replace composite converter must be registered",
                ReplacingCompositeConverter.class.getName(),
                map.get(Parser.REPLACE_CONVERTER_WORD));
    }

    /**
     * Verify that {@link Parser#MISSING_RIGHT_PARENTHESIS} points to a non‑null URL.
     */
    @Test
    public void testMissingRightParenthesisConstant_isNonNull() {
        assertNotNull("MISSING_RIGHT_PARENTHESIS constant must not be null",
                Parser.MISSING_RIGHT_PARENTHESIS);
        assertTrue("MISSING_RIGHT_PARENTHESIS should look like a URL",
                Parser.MISSING_RIGHT_PARENTHESIS.startsWith("http"));
    }
}
