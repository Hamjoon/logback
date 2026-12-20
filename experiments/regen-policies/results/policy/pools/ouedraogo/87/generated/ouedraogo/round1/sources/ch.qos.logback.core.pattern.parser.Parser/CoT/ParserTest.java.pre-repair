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

/**
 * JUnit‑4 test suite for {@link Parser}.
 *
 * <p>The test class is generated in several steps as required by the task:</p>
 *
 * <ol>
 *   <li>Listing of all public methods (including constructors) of {@link Parser}.</li>
 *   <li>Basic sanity tests for each public method.</li>
 *   <li>Identification of edge‑case / exception scenarios.</li>
 *   <li>Specific tests that trigger those edge cases.</li>
 *   <li>All tests are merged into a single file, delimited by the required markers.</li>
 * </ol>
 *
 * <p>Only the APIs that appear in the supplied source code or in the listed
 * dependency signatures are used – no external mocking frameworks are employed.</p>
 */
public class ParserTest {

    /* ---------------------------------------------------------------------- */
    /* 1. Public API of Parser (extracted from the source)                    */
    /* ---------------------------------------------------------------------- */
    //
    // public Parser(String pattern) throws ScanException
    // public Parser(String pattern, IEscapeUtil escapeUtil) throws ScanException
    // public Converter<E> compile(Node top, Map<String, String> converterMap)
    // public Node parse() throws ScanException
    //

    /* ---------------------------------------------------------------------- */
    /* 2. Basic functionality tests                                           */
    /* ---------------------------------------------------------------------- */

    /**
     * Verify that the {@code Parser(String)} constructor creates an instance
     * without throwing when a simple, well‑formed pattern is supplied.
     */
    @Test
    public void testConstructor_String_ok() throws ScanException {
        Parser<?> parser = new Parser<>("Hello world");
        assertNotNull("Parser instance should not be null", parser);
    }

    /**
     * Verify that the {@code Parser(String, IEscapeUtil)} constructor works
     * with the default {@link RegularEscapeUtil}.
     */
    @Test
    public void testConstructor_StringEscapeUtil_ok() throws ScanException {
        IEscapeUtil escapeUtil = new RegularEscapeUtil();
        Parser<?> parser = new Parser<>("%-5level", escapeUtil);
        assertNotNull("Parser instance should not be null", parser);
    }

    /**
     * Basic sanity test for {@code parse()} – a literal pattern should be
     * parsed into a {@link Node} (type {@link Node#LITERAL} is internal, but we
     * can at least assert that a non‑null node is returned and that the node
     * has a non‑null value).
     */
    @Test
    public void testParse_literal() throws ScanException {
        Parser<?> parser = new Parser<>("simpleLiteral");
        Node node = parser.parse();
        assertNotNull("parse() must return a node", node);
        assertNotNull("Node value must not be null for a literal", node.getValue());
        // The literal text is stored as a String; we check that it matches.
        assertEquals("simpleLiteral", node.getValue().toString());
    }

    /**
     * Basic sanity test for {@code compile()} – we use a dummy {@link Node}
     * (the concrete {@link Node} class has a public no‑arg constructor) and a
     * minimal converter map. The method should return a {@link Converter}
     * instance (the concrete type depends on the map; we only assert non‑null).
     */
    @Test
    public void testCompile_basic() throws ScanException {
        Parser<?> parser = new Parser<>("%msg");
        Node dummyTop = new Node();                     // empty node – sufficient for the test
        Map<String, String> map = new HashMap<>();
        map.put("msg", IdentityCompositeConverter.class.getName());

        Converter<?> converter = parser.compile(dummyTop, map);
        assertNotNull("compile() must return a non‑null Converter", converter);
    }

    /* ---------------------------------------------------------------------- */
    /* 3. Edge‑case & exception handling identification                        */
    /* ---------------------------------------------------------------------- */
    //
    // a) Passing a null pattern string to the constructors – the internal
    //    TokenStream is expected to throw IllegalArgumentException which is
    //    wrapped into ScanException.
    //
    // b) Supplying a null IEscapeUtil to the two‑arg constructor – same
    //    wrapping behaviour is expected.
    //
    // c) Calling {@code compile()} with a null top node or a null converter
    //    map should result in a NullPointerException (the Compiler class does
    //    not guard against null arguments).
    //
    // d) Parsing an ill‑formed pattern that lacks a closing parenthesis
    //    triggers a ScanException from the {@code COMPOSITE} method.
    //

    /* ---------------------------------------------------------------------- */
    /* 4. Tests for the identified edge cases                                   */
    /* ---------------------------------------------------------------------- */

    /**
     * Constructor should wrap an {@link IllegalArgumentException} thrown by
     * {@link TokenStream} into a {@link ScanException} when the pattern is
     * {@code null}.
     */
    @Test(expected = ScanException.class)
    public void testConstructor_String_nullPattern() throws ScanException {
        new Parser<>(null);
    }

    /**
     * Two‑argument constructor should also wrap the IllegalArgumentException
     * when the pattern is {@code null}, even if a valid escape util is supplied.
     */
    @Test(expected = ScanException.class)
    public void testConstructor_StringEscapeUtil_nullPattern() throws ScanException {
        IEscapeUtil escapeUtil = new RegularEscapeUtil();
        new Parser<>(null, escapeUtil);
    }

    /**
     * Two‑argument constructor should wrap the IllegalArgumentException when
     * the escape util itself is {@code null}. The underlying TokenStream will
     * receive a {@code null} escape util and fail.
     */
    @Test(expected = ScanException.class)
    public void testConstructor_StringEscapeUtil_nullEscapeUtil() throws ScanException {
        new Parser<>("somePattern", null);
    }

    /**
     * {@code compile()} must throw a NullPointerException when the supplied
     * top node is {@code null}.
     */
    @Test(expected = NullPointerException.class)
    public void testCompile_nullTopNode() throws ScanException {
        Parser<?> parser = new Parser<>("%msg");
        Map<String, String> map = Collections.singletonMap(
                "msg", IdentityCompositeConverter.class.getName());
        parser.compile(null, map);
    }

    /**
     * {@code compile()} must throw a NullPointerException when the converter
     * map is {@code null}.
     */
    @Test(expected = NullPointerException.class)
    public void testCompile_nullConverterMap() throws ScanException {
        Parser<?> parser = new Parser<>("%msg");
        Node dummyTop = new Node();
        parser.compile(dummyTop, null);
    }

    /**
     * Parsing a pattern with an unmatched '(' should raise a {@link ScanException}
     * (the parser expects a matching ')'). Example pattern: "%replace(%msg".
     */
    @Test(expected = ScanException.class)
    public void testParse_unmatchedParenthesis() throws ScanException {
        // The pattern uses the composite keyword "replace" which is known to the parser.
        Parser<?> parser = new Parser<>("%replace(%msg");
        parser.parse(); // should fail because ')' is missing
    }

    /**
     * Parsing a pattern that contains a format modifier (e.g. "%-5level")
     * should succeed and produce a node whose child is a {@link FormattingNode}.
     */
    @Test
    public void testParse_withFormatModifier() throws ScanException {
        Parser<?> parser = new Parser<>("%-5level");
        Node node = parser.parse();
        assertNotNull("Root node must not be null", node);
        // The root node returned by parse() for a formatted keyword is a FormattingNode.
        assertTrue("Root node should be a FormattingNode",
                node instanceof FormattingNode);
        FormattingNode fmtNode = (FormattingNode) node;
        // Verify that the format info has been parsed correctly (min = 5, left pad = true).
        FormatInfo fi = fmtNode.getFormatInfo();
        assertNotNull("FormatInfo must be present", fi);
        assertEquals("Minimum width should be 5", 5, fi.getMin());
        assertTrue("Left pad flag should be true for '-'", fi.isLeftPad());
    }

    /**
     * Verify that an option list attached to a simple keyword is correctly
     * stored in the resulting {@link SimpleKeywordNode}. The pattern
     * " %date{HH:mm:ss} " contains an option list with a single element.
     */
    @Test
    public void testParse_simpleKeywordWithOption() throws ScanException {
        Parser<?> parser = new Parser<>("%date{HH:mm:ss}");
        Node node = parser.parse();
        assertNotNull("Node must not be null", node);
        // The node type for a keyword is FormattingNode (sub‑class SimpleKeywordNode)
        assertTrue("Node should be a FormattingNode", node instanceof FormattingNode);
        FormattingNode fmtNode = (FormattingNode) node;
        // The option list is stored inside the SimpleKeywordNode (which extends FormattingNode)
        // Retrieve it via reflection because the concrete class does not expose a getter.
        java.lang.reflect.Method getOptionsMethod = fmtNode.getClass().getMethod("getOptions");
        @SuppressWarnings("unchecked")
        java.util.List<String> options = (java.util.List<String>) getOptionsMethod.invoke(fmtNode);
        assertNotNull("Options list must not be null", options);
        assertEquals("Exactly one option expected", 1, options.size());
        assertEquals("Option value must match", "HH:mm:ss", options.get(0));
    }
}
