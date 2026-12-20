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
import org.hamcrest.Matchers;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit‑4 test suite for {@link Parser}.
 *
 * <p>The suite follows the collaborative “expert” process described in the
 * problem statement:</p>
 *
 * <ul>
 *   <li>All public constructors and methods are listed.</li>
 *   <li>For each public API a basic functional test is provided.</li>
 *   <li>Potential edge‑cases and exception scenarios are identified.</li>
 *   <li>Additional tests cover those edge‑cases.</li>
 *   <li>All tests are merged into a single test class.</li>
 * </ul>
 *
 * <p>Only the public API of the classes shown in the prompt is used – no
 * mocking, no subclassing, and no external libraries other than JUnit 4 and
 * Hamcrest.</p>
 */
public class ParserTest {

    /* --------------------------------------------------------------------- *
     *  Public API of Parser (extracted)
     *
     *  Constructors
     *   - Parser(String pattern) throws ScanException
     *   - Parser(String pattern, IEscapeUtil escapeUtil) throws ScanException
     *
     *  Public methods
     *   - Converter<E> compile(Node top, Map<String,String> converterMap)
     *   - Node parse() throws ScanException
     * --------------------------------------------------------------------- */

    /*** BASIC FUNCTIONAL TESTS ***/

    /** Test that a simple literal pattern is parsed into a LITERAL node. */
    @Test
    public void testParseSimpleLiteral() throws Exception {
        Parser<String> parser = new Parser<>("hello");
        Node node = parser.parse();

        assertNotNull("parse() must not return null for a non‑empty pattern", node);
        assertEquals("Node type should be LITERAL", Node.LITERAL, node.getType());
        assertEquals("Node value should match the literal text", "hello", node.getValue());
    }

    /** Test that the constructor accepting a custom {@link IEscapeUtil} works. */
    @Test
    public void testConstructorWithCustomEscapeUtil() throws Exception {
        IEscapeUtil escapeUtil = new RegularEscapeUtil();
        Parser<String> parser = new Parser<>("world", escapeUtil);
        Node node = parser.parse();

        assertNotNull("Parser constructed with custom IEscapeUtil must parse", node);
        assertEquals(Node.LITERAL, node.getType());
        assertEquals("world", node.getValue());
    }

    /** Test that {@code compile} returns a non‑null {@link Converter}. */
    @Test
    public void testCompileReturnsConverter() throws Exception {
        Parser<String> parser = new Parser<>("msg");
        Node top = parser.parse();

        // Use the default composite‑converter map supplied by Parser
        Map<String, String> map = Parser.DEFAULT_COMPOSITE_CONVERTER_MAP;

        Converter<String> converter = parser.compile(top, map);
        assertNotNull("compile() must return a non‑null Converter", converter);
    }

    /** Test that {@code compile} works with an empty converter map. */
    @Test
    public void testCompileWithEmptyMap() throws Exception {
        Parser<String> parser = new Parser<>("msg");
        Node top = parser.parse();

        Converter<String> converter = parser.compile(top, Collections.<String, String>emptyMap());
        assertNotNull("compile() must tolerate an empty converter map", converter);
    }

    /*** EDGE‑CASE & EXCEPTION TESTS ***/

    /**
     * An empty pattern leads to a call to {@code expectNotNull} inside {@code T()}
     * which throws {@link IllegalStateException}.
     */
    @Test(expected = IllegalStateException.class)
    public void testParseEmptyPatternThrowsIllegalStateException() throws Exception {
        Parser<String> parser = new Parser<>("");
        parser.parse(); // should throw
    }

    /**
     * A pattern with a missing right parenthesis should trigger a {@link ScanException}
     * with a message that references {@link Parser#MISSING_RIGHT_PARENTHESIS}.
     *
     * The pattern "%replace(%msg" is deliberately malformed: the composite keyword
     * {@code replace} expects a closing ')'.
     */
    @Test
    public void testParseMissingRightParenthesisThrowsScanException() {
        try {
            Parser<String> parser = new Parser<>("%replace(%msg");
            parser.parse();
            fail("Expected ScanException due to missing right parenthesis");
        } catch (ScanException e) {
            // Verify that the error message contains the constant URL hint
            assertThat(e.getMessage(),
                    Matchers.containsString(Parser.MISSING_RIGHT_PARENTHESIS));
        } catch (Exception e) {
            fail("Expected ScanException, but got: " + e);
        }
    }

    /**
     * Verify that an illegal format‑modifier (e.g. non‑numeric) results in an
     * {@link IllegalArgumentException} wrapped inside a {@link ScanException}.
     *
     * The pattern "%{bad}p" is not a valid format‑modifier; {@code FormatInfo.valueOf}
     * will throw {@code IllegalArgumentException}.
     */
    @Test
    public void testParseInvalidFormatModifierWrappedInScanException() {
        try {
            Parser<String> parser = new Parser<>("%{bad}p");
            parser.parse();
            fail("Expected ScanException caused by IllegalArgumentException");
        } catch (ScanException e) {
            // The root cause should be IllegalArgumentException
            assertTrue("Root cause must be IllegalArgumentException",
                    e.getCause() instanceof IllegalArgumentException);
        } catch (Exception e) {
            fail("Expected ScanException, but got: " + e);
        }
    }

    /**
     * Ensure that a pattern consisting only of a percent sign (i.e. an incomplete
     * conversion specifier) results in an {@link IllegalStateException}.
     */
    @Test(expected = IllegalStateException.class)
    public void testParseLonePercentThrowsIllegalStateException() throws Exception {
        Parser<String> parser = new Parser<>("%");
        parser.parse(); // should fail because the parser expects a keyword after '%'
    }

    /**
     * Test that the parser can correctly handle an option block following a
     * simple keyword.  The pattern "%msg{option1,option2}" creates a
     * {@link SimpleKeywordNode} whose options list contains the two entries.
     *
     * The test inspects the resulting node tree to confirm the options are
     * attached.
     */
    @Test
    public void testParseSimpleKeywordWithOption() throws Exception {
        // The concrete syntax for options is implementation‑specific; the
        // tokeniser used by Logback recognises {...} as an option list.
        Parser<String> parser = new Parser<>("%msg{option1,option2}");
        Node node = parser.parse();

        // The top node should be a FormattingNode (SimpleKeywordNode extends FormattingNode)
        assertTrue("Top node must be a FormattingNode", node instanceof FormattingNode);
        FormattingNode fmtNode = (FormattingNode) node;

        // Verify that the node holds the expected options (order is not guaranteed)
        assertNotNull("Options list must be present", fmtNode.getOptionsList());
        assertEquals(2, fmtNode.getOptionsList().size());
        assertTrue(fmtNode.getOptionsList().contains("option1"));
        assertTrue(fmtNode.getOptionsList().contains("option2"));
    }

    /**
     * Verify that the parser correctly propagates {@link IllegalArgumentException}
     * thrown by {@link FormatInfo#valueOf(String)} when the format modifier is
     * syntactically invalid.
     *
     * The pattern "%-XYZp" uses an unsupported format string.
     */
    @Test
    public void testParseUnsupportedFormatModifier() {
        try {
            Parser<String> parser = new Parser<>("%-XYZp");
            parser.parse();
            fail("Expected ScanException caused by IllegalArgumentException");
        } catch (ScanException e) {
            assertTrue(e.getCause() instanceof IllegalArgumentException);
        } catch (Exception e) {
            fail("Expected ScanException, but got: " + e);
        }
    }

    /**
     * Verify that the parser can handle a nested composite conversion.
     *
     * Pattern: "%replace(%msg){'foo','bar'}" – a composite converter whose
     * child is a simple keyword.
     */
    @Test
    public void testParseNestedComposite() throws Exception {
        String pattern = "%replace(%msg){'foo','bar'}";
        Parser<String> parser = new Parser<>(pattern);
        Node top = parser.parse();

        // Top node must be a CompositeNode (extends FormattingNode)
        assertTrue("Top node should be a CompositeNode", top instanceof FormattingNode);
        FormattingNode composite = (FormattingNode) top;

        // The composite node should have a child node (the %msg part)
        Node child = ((CompositeNode) composite).getChildNode();
        assertNotNull("Composite node must have a child node", child);
        assertEquals(Node.SIMPLE_KEYWORD, child.getType()); // %msg is a simple keyword

        // Options attached to the composite node
        assertNotNull("Composite node should have options", composite.getOptionsList());
        assertEquals(2, composite.getOptionsList().size());
        assertTrue(composite.getOptionsList().contains("'foo'"));
        assertTrue(composite.getOptionsList().contains("'bar'"));
    }
}
