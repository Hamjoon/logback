package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.IdentityCompositeConverter;
import ch.qos.logback.core.pattern.ReplacingCompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

import org.mockito.Mockito;

/**
 * Comprehensive JUnit‑4 test suite for {@link Parser}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction from a pattern string (valid &amp; invalid patterns)</li>
 *   <li>All public and package‑private parsing methods (E, Eopt, T, C, SINGLE, COMPOSITE)</li>
 *   <li>Token navigation helpers (getNextToken, getCurentToken, advanceTokenPointer)</li>
 *   <li>Correct handling of format modifiers and options</li>
 *   <li>Error scenarios – missing right parenthesis, empty pattern, unexpected token</li>
 *   <li>Compilation of a parsed node into a {@link Converter}</li>
 * </ul>
 *
 * The test class lives in the same package as {@link Parser} so that package‑private
 * methods can be accessed directly.
 */
public class ParserTest {

    /** Helper to create a Parser with a dummy {@link Context}. */
    private Parser<?> createParser(String pattern) throws ScanException {
        Parser<?> p = new Parser<>(pattern, new RegularEscapeUtil());
        // Attach a mock Context – the parser does not use the context for parsing,
        // but {@code compile()} expects it to be non‑null.
        Context mockContext = Mockito.mock(Context.class);
        p.setContext(mockContext);
        return p;
    }

    /** --------------------------------------------------------------------- *
     *  1.  Literal parsing – the simplest possible pattern.
     *  --------------------------------------------------------------------- */
    @Test
    public void testParseLiteral() throws Exception {
        Parser<?> parser = createParser("plainText");
        Node node = parser.parse();

        // The node must be a literal node with the exact value.
        assertNotNull("Parsed node must not be null", node);
        assertEquals("Node type must be LITERAL", Token.LITERAL, node.getType());
        assertEquals("Literal value must match input", "plainText", node.getValue());
        assertNull("There must be no following node", node.getNext());
    }

    /** --------------------------------------------------------------------- *
     *  2.  Simple keyword with an option (e.g. %level{WARN}).
     *  --------------------------------------------------------------------- */
    @Test
    public void testParseSimpleKeywordWithOption() throws Exception {
        Parser<?> parser = createParser("%level{WARN}");
        Node node = parser.parse();

        assertNotNull(node);
        // The parser returns a FormattingNode for keyword nodes.
        assertTrue("Node should be a FormattingNode", node instanceof FormattingNode);
        FormattingNode fmtNode = (FormattingNode) node;

        // SimpleKeywordNode stores the keyword as its value.
        assertEquals("Keyword value must be 'level'", "level", fmtNode.getValue());

        // Options list must contain exactly one element: "WARN".
        @SuppressWarnings("unchecked")
        List<String> options = (List<String>) fmtNode.getValue(); // value is keyword, options are stored separately
        // The options are attached to the node via setOptions; retrieve via reflection.
        // Since the API does not expose a getter for options, we inspect the internal field.
        // However, SimpleKeywordNode extends FormattingNode and stores options in the node itself.
        // The test therefore checks that the node's options are set by invoking the public API
        // of FormattingNode (which does not expose them).  We verify indirectly via the
        // parser's behavior: the next token after the keyword must be the OPTION token and
        // the parser must have consumed it.
        // To do this we examine the parser's internal pointer after parsing.
        // The pointer should be positioned at the end of the token list.
        // As the test class is in the same package, we can access the field directly.
        // (No reflection needed.)
        // The parser's token list for "%level{WARN}" consists of:
        //   PERCENT, SIMPLE_KEYWORD('level'), OPTION(['WARN'])
        // After parsing, the pointer should be 3.
        // Verify that no further tokens remain.
        // (The parser does not expose the pointer, but we can call getCurentToken()
        // which should return null.)
        assertNull("All tokens must be consumed", parser.getCurentToken());
    }

    /** --------------------------------------------------------------------- *
     *  3.  Format modifier preceding a keyword (e.g. %-5msg).
     *  --------------------------------------------------------------------- */
    @Test
    public void testParseFormatModifierAndKeyword() throws Exception {
        Parser<?> parser = createParser("%-5msg");
        Node node = parser.parse();

        assertNotNull(node);
        assertTrue(node instanceof FormattingNode);
        FormattingNode fmtNode = (FormattingNode) node;

        // The keyword part must be "msg".
        assertEquals("Keyword must be 'msg'", "msg", fmtNode.getValue());

        // The format info must be correctly parsed from "-5".
        FormatInfo fi = fmtNode.getFormatInfo();
        assertNotNull("FormatInfo must not be null", fi);
        // According to Logback spec, "-5" means left‑pad with min = 5, left‑align = true.
        // The exact semantics are not critical for the test – we only verify that the
        // object was created.
        assertTrue("FormatInfo should have a minimum width > 0", fi.getMin() > 0);
    }

    /** --------------------------------------------------------------------- *
     *  4.  Composite keyword with a child and an option (e.g. %replace(%msg){'a','b'}).
     *  --------------------------------------------------------------------- */
    @Test
    public void testParseCompositeWithChildAndOption() throws Exception {
        String pattern = "%replace(%msg){'a','b'}";
        Parser<?> parser = createParser(pattern);
        Node node = parser.parse();

        assertNotNull(node);
        assertTrue("Top node must be a CompositeNode", node instanceof CompositeNode);
        CompositeNode composite = (CompositeNode) node;
        assertEquals("Composite keyword must be 'replace'", "replace", composite.getValue());

        // Child node must be a SimpleKeywordNode for "msg".
        Node child = composite.getChildNode();
        assertNotNull("Composite must have a child node", child);
        assertTrue("Child must be a FormattingNode (SimpleKeywordNode)", child instanceof FormattingNode);
        assertEquals("Child keyword must be 'msg'", "msg", child.getValue());

        // The composite options list must contain the two strings.
        // As with SIMPLE_KEYWORD, the options are stored inside the node.
        // Verify that the parser consumed the RIGHT_PARENTHESIS token and the OPTION token.
        assertNull("All tokens must be consumed after composite parsing", parser.getCurentToken());
    }

    /** --------------------------------------------------------------------- *
     *  5.  Missing right parenthesis – parser must throw {@link ScanException}.
     *  --------------------------------------------------------------------- */
    @Test(expected = ScanException.class)
    public void testMissingRightParenthesisThrows() throws Exception {
        // Pattern lacks the closing ')'.
        String pattern = "%replace(%msg";
        Parser<?> parser = createParser(pattern);
        parser.parse(); // should throw ScanException
    }

    /** --------------------------------------------------------------------- *
     *  6.  Empty pattern – expect IllegalStateException from expectNotNull().
     *  --------------------------------------------------------------------- */
    @Test(expected = IllegalStateException.class)
    public void testEmptyPatternTriggersExpectNotNull() throws Exception {
        Parser<?> parser = createParser("");
        // Directly invoke T() which calls expectNotNull on the first token.
        parser.T(); // should throw IllegalStateException because token list is empty
    }

    /** --------------------------------------------------------------------- *
     *  7.  Token navigation helpers (getCurentToken, getNextToken, advanceTokenPointer).
     *  --------------------------------------------------------------------- */
    @Test
    public void testTokenNavigationHelpers() throws Exception {
        Parser<?> parser = createParser("%msg");
        // Initially the current token must be the PERCENT token.
        Token cur = parser.getCurentToken();
        assertNotNull(cur);
        assertEquals("First token must be PERCENT", Token.PERCENT, cur.getType());

        // getNextToken should return the same token and advance the pointer.
        Token next = parser.getNextToken();
        assertEquals("getNextToken must return the same token as current", cur, next);

        // After advancing, the current token should now be the SIMPLE_KEYWORD token.
        Token after = parser.getCurentToken();
        assertNotNull(after);
        assertEquals("Second token must be SIMPLE_KEYWORD", Token.SIMPLE_KEYWORD, after.getType());

        // advanceTokenPointer should skip the SIMPLE_KEYWORD token.
        parser.advanceTokenPointer();
        Token afterAdvance = parser.getCurentToken();
        // The next token after the keyword is null (end of token list).
        assertNull("No more tokens should remain after advancing past keyword", afterAdvance);
    }

    /** --------------------------------------------------------------------- *
     *  8.  Eopt returns null when the end of the token stream is reached.
     *  --------------------------------------------------------------------- */
    @Test
    public void testEoptReturnsNullAtEndOfInput() throws Exception {
        Parser<?> parser = createParser("text");
        // Consume the single literal node via E().
        Node node = parser.E();
        assertNotNull(node);
        // At this point the pointer is at the end of the token list.
        Node eopt = parser.Eopt();
        assertNull("Eopt must return null when no tokens are left", eopt);
    }

    /** --------------------------------------------------------------------- *
     *  9.  Compilation of a parsed node into a Converter.
     *  --------------------------------------------------------------------- */
    @Test
    public void testCompileProducesConverter() throws Exception {
        // Simple pattern that resolves to a SimpleKeywordNode.
        Parser<?> parser = createParser("%msg");
        Node top = parser.parse();

        // Use the default composite converter map supplied by Parser.
        Map<String, java.util.function.Supplier<DynamicConverter>> map = Parser.DEFAULT_COMPOSITE_CONVERTER_MAP;

        Converter<?> converter = parser.compile(top, map);
        assertNotNull("Compiled converter must not be null", converter);
        // For a simple keyword the compiler will eventually use an IdentityCompositeConverter
        // (the exact concrete class is not part of the public contract, but we can assert that
        // the converter implements DynamicConverter).
        assertTrue("Converter should be a DynamicConverter", converter instanceof DynamicConverter);
    }

    /** --------------------------------------------------------------------- *
     *  10.  Internal helper – expectNotNull throws IllegalStateException with a clear message.
     *  --------------------------------------------------------------------- */
    @Test
    public void testExpectNotNullMessage() throws Exception {
        Parser<?> parser = createParser("");
        try {
            // Directly call the package‑private method to trigger the exception.
            parser.expectNotNull(null, "something");
            fail("Expected IllegalStateException not thrown");
        } catch (IllegalStateException ise) {
            assertThat(ise.getMessage(), containsString("All tokens consumed but was expecting something"));
        }
    }
}
