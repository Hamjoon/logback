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
import ch.qos.logback.core.pattern.FormattingConverter;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.pattern.parser.Token;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.FormattingNode;
import ch.qos.logback.core.pattern.CompositeConverter;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link Parser}.
 *
 * The tests exercise every public and package‑private method of {@code Parser}
 * using real {@link TokenStream} instances (no mocking of Logback classes).
 * The test class lives in the same package so that package‑private members
 * (e.g. {@code getNextToken()}, {@code expectNotNull()}, etc.) are directly
 * accessible.
 */
public class ParserTest {

    /** Helper to create a parser for a given pattern. */
    private Parser<Object> createParser(String pattern) throws ScanException {
        return new Parser<>(pattern);
    }

    /** Helper to create a parser with a custom escape util (still uses the real TokenStream). */
    private Parser<Object> createParser(String pattern, IEscapeUtil escapeUtil) throws ScanException {
        return new Parser<>(pattern, escapeUtil);
    }

    /** Verify that a plain literal pattern yields a single LITERAL node. */
    @Test
    public void literalParsingProducesLiteralNode() throws Exception {
        Parser<Object> parser = createParser("HelloWorld");
        Node root = parser.parse();

        assertNotNull("Root node must not be null", root);
        // The literal node type is defined in Token.LITERAL (an int constant)
        assertEquals("Node type should be LITERAL", Token.LITERAL, root.getType());
        assertEquals("Node value must match the literal text", "HelloWorld", root.getValue());

        // After parsing the whole pattern there must be no more tokens.
        assertNull("No further token should be available", parser.getCurentToken());
    }

    /** Verify parsing of a simple keyword (%msg) and that options are attached when present. */
    @Test
    public void simpleKeywordParsingWithAndWithoutOption() throws Exception {
        // without option
        Parser<Object> parserNoOpt = createParser("%msg");
        Node rootNoOpt = parserNoOpt.parse();
        assertTrue("Root node should be a SimpleKeywordNode", rootNoOpt instanceof SimpleKeywordNode);
        assertEquals("Keyword value must be 'msg'", "msg", rootNoOpt.getValue());

        // with option
        Parser<Object> parserOpt = createParser("%msg{foo,bar}");
        Node rootOpt = parserOpt.parse();
        assertTrue("Root node should be a SimpleKeywordNode", rootOpt instanceof SimpleKeywordNode);
        assertEquals("Keyword value must be 'msg'", "msg", rootOpt.getValue());

        // options are stored inside the SimpleKeywordNode (a subclass of FormattingNode)
        SimpleKeywordNode skNode = (SimpleKeywordNode) rootOpt;
        List<String> opts = skNode.getOptions();
        assertThat("Options list should contain exactly two elements", opts, contains("foo", "bar"));
    }

    /** Verify that a format modifier (e.g. %5msg) is parsed and attached to the FormattingNode. */
    @Test
    public void formatModifierIsAppliedToKeyword() throws Exception {
        Parser<Object> parser = createParser("%5msg");
        Node root = parser.parse();

        assertTrue("Root node must be a FormattingNode (SimpleKeywordNode extends it)", root instanceof FormattingNode);
        FormattingNode fmtNode = (FormattingNode) root;

        // The format info should be parsed from the modifier "5"
        FormatInfo fi = fmtNode.getFormatInfo();
        assertNotNull("FormatInfo must be non‑null", fi);
        assertEquals("Minimum width should be 5", 5, fi.getMin());
        // When only a minimum is supplied, max stays at Integer.MAX_VALUE (default)
        assertEquals("Maximum width should be default (Integer.MAX_VALUE)", Integer.MAX_VALUE, fi.getMax());
    }

    /** Verify parsing of a composite converter (%replace(...){...}) and its child hierarchy. */
    @Test
    public void compositeParsingCreatesCompositeNodeWithChildAndOptions() throws Exception {
        // Pattern: %replace(%msg){'a','b'}
        // The option list for the replace composite is two strings: a and b.
        Parser<Object> parser = createParser("%replace(%msg){a,b}");
        Node root = parser.parse();

        assertTrue("Root node should be a CompositeNode", root instanceof CompositeNode);
        CompositeNode compNode = (CompositeNode) root;
        assertEquals("Composite keyword must be 'replace'", "replace", compNode.getValue());

        // Child node should be the %msg keyword
        Node child = compNode.getChildNode();
        assertNotNull("Composite must have a child node", child);
        assertTrue("Child node must be a SimpleKeywordNode", child instanceof SimpleKeywordNode);
        assertEquals("Child keyword value must be 'msg'", "msg", child.getValue());

        // Options attached to the composite
        List<String> opts = compNode.getOptions();
        assertThat("Composite options list must contain exactly two entries", opts, contains("a", "b"));
    }

    /** Verify that a missing right parenthesis inside a composite triggers a ScanException
     * and that the error message contains the documented URL. */
    @Test
    public void missingRightParenthesisThrowsScanException() throws Exception {
        // Pattern deliberately missing the closing ')'
        Parser<Object> parser = createParser("%replace(%msg");
        try {
            parser.parse();
            fail("Expected ScanException due to missing right parenthesis");
        } catch (ScanException ex) {
            String msg = ex.getMessage();
            assertThat("Exception message should mention RIGHT_PARENTHESIS", msg, containsString("RIGHT_PARENTHESIS"));
            assertThat("Message must contain the reference URL", msg, containsString(Parser.MISSING_RIGHT_PARENTHESIS));
        }
    }

    /** Directly test the package‑private expectNotNull method to ensure it throws IllegalStateException
     * when a null token is supplied. */
    @Test
    public void expectNotNullThrowsWhenTokenIsNull() throws Exception {
        Parser<Object> parser = createParser(""); // empty pattern → no tokens
        try {
            parser.expectNotNull(null, "something");
            fail("expectNotNull should have thrown IllegalStateException");
        } catch (IllegalStateException ise) {
            assertThat(ise.getMessage(), containsString("was expecting something"));
        }
    }

    /** Verify that getNextToken advances the pointer and returns tokens in order. */
    @Test
    public void tokenIterationWorksCorrectly() throws Exception {
        Parser<Object> parser = createParser("%msg%level");
        // First token is PERCENT (type Token.PERCENT)
        Token first = parser.getCurentToken();
        assertNotNull(first);
        assertEquals(Token.PERCENT, first.getType());

        // getNextToken should consume the PERCENT and return it
        Token consumed = parser.getNextToken();
        assertEquals(first, consumed);
        // pointer now points at the SIMPLE_KEYWORD token for "msg"
        Token second = parser.getCurentToken();
        assertEquals(Token.SIMPLE_KEYWORD, second.getType());
        assertEquals("msg", second.getValue());

        // Advance manually and verify the third token (second %)
        parser.advanceTokenPointer(); // moves past "msg"
        Token third = parser.getCurentToken();
        assertEquals(Token.PERCENT, third.getType());
    }

    /** Verify that the parser constructor that accepts a custom IEscapeUtil still works
     * for a simple pattern. */
    @Test
    public void parserWithCustomEscapeUtilParsesSuccessfully() throws Exception {
        IEscapeUtil customEscape = new RegularEscapeUtil(); // uses the real implementation
        Parser<Object> parser = createParser("plainText", customEscape);
        Node root = parser.parse();
        assertNotNull(root);
        assertEquals(Token.LITERAL, root.getType());
        assertEquals("plainText", root.getValue());
    }

    /** Test the private Eopt() method indirectly via a pattern that contains two consecutive
     * expressions, ensuring that the linked list of nodes is correctly built. */
    @Test
    public void eoptCreatesLinkedNodeChain() throws Exception {
        // Pattern with two simple keywords back‑to‑back: %msg%level
        Parser<Object> parser = createParser("%msg%level");
        Node root = parser.parse();

        // Root should be the first SimpleKeywordNode
        assertTrue(root instanceof SimpleKeywordNode);
        assertEquals("msg", root.getValue());

        // The next node should be linked via setNext()
        Node second = root.getNext();
        assertNotNull("Second node must be linked", second);
        assertTrue(second instanceof SimpleKeywordNode);
        assertEquals("level", second.getValue());

        // No further nodes
        assertNull("There should be no third node", second.getNext());
    }

    /** Verify that calling advanceTokenPointer without consuming a token moves the pointer forward. */
    @Test
    public void advanceTokenPointerAdvancesWithoutReturningToken() throws Exception {
        Parser<Object> parser = createParser("%msg");
        Token first = parser.getCurentToken();
        assertEquals(Token.PERCENT, first.getType());

        parser.advanceTokenPointer(); // move past '%'
        Token afterAdvance = parser.getCurentToken();
        assertEquals(Token.SIMPLE_KEYWORD, afterAdvance.getType());
        assertEquals("msg", afterAdvance.getValue());
    }
}
