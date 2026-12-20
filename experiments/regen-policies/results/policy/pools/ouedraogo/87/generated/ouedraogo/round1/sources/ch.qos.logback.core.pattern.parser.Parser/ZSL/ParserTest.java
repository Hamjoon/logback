package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.pattern.IdentityCompositeConverter;
import ch.qos.logback.core.pattern.ReplacingCompositeConverter;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class ParserTest {

    /**
     * Helper TokenStream that simply returns a pre‑constructed token list.
     * This is useful for exercising the low‑level parsing methods without
     * relying on the real tokeniser implementation.
     */
    private static class DummyTokenStream extends TokenStream {
        private final List<Token> tokens;

        DummyTokenStream(List<Token> tokens) {
            this.tokens = tokens;
        }

        @SuppressWarnings("unchecked")
        public List<Token> tokenize() {
            return tokens;
        }
    }

    /**
     * Verify that parsing a plain literal pattern yields a single LITERAL node
     * whose value equals the pattern string.
     */
    @Test
    public void parseLiteral_returnsLiteralNode() throws Exception {
        Parser<Object> parser = new Parser<>("simpleText");
        Node node = parser.parse();

        // Node type constants are defined in Node (public static final int LITERAL …)
        assertEquals(Node.LITERAL, node.getType());
        assertEquals("simpleText", node.getValue());
        assertNull(node.getNext()); // only one node
    }

    /**
     * Verify that a simple keyword (e.g. %msg) is parsed into a FormattingNode
     * (actually a SimpleKeywordNode) and that the node chain is correct.
     */
    @Test
    public void parseSimpleKeyword_returnsFormattingNode() throws Exception {
        Parser<Object> parser = new Parser<>("%msg");
        Node node = parser.parse();

        // The first node should be a FormattingNode (SimpleKeywordNode)
        assertTrue(node instanceof FormattingNode);
        // SimpleKeywordNode stores the keyword as its value
        assertEquals("msg", node.getValue());

        // No further nodes
        assertNull(node.getNext());
    }

    /**
     * Verify that a format modifier (e.g. %5msg) is attached to the formatting
     * node via its FormatInfo property.
     */
    @Test
    public void parseWithFormatModifier_attachesFormatInfo() throws Exception {
        Parser<Object> parser = new Parser<>("%5msg");
        Node node = parser.parse();

        assertTrue(node instanceof FormattingNode);
        FormattingNode fn = (FormattingNode) node;

        // The format modifier "5" means a minimum width of 5 (right‑aligned)
        FormatInfo fi = fn.getFormatInfo();
        assertNotNull(fi);
        assertEquals(5, fi.getMin());
        // max is left at the default (Integer.MAX_VALUE)
        assertEquals(Integer.MAX_VALUE, fi.getMax());
    }

    /**
     * Verify that a composite converter (e.g. %replace(%msg){'a','b'}) is
     * parsed into a CompositeNode with a proper child node and options.
     */
    @Test
    public void parseCompositeConverter_parsesChildAndOptions() throws Exception {
        // The pattern uses the built‑in "replace" composite converter.
        Parser<Object> parser = new Parser<>("%replace(%msg){'foo','bar'}");
        Node node = parser.parse();

        assertTrue(node instanceof CompositeNode);
        CompositeNode comp = (CompositeNode) node;

        // The keyword stored in the composite node should be "replace"
        assertEquals("replace", comp.getValue());

        // Child node should be the simple keyword %msg
        Node child = comp.getChildNode();
        assertNotNull(child);
        assertTrue(child instanceof FormattingNode);
        assertEquals("msg", child.getValue());

        // Options list should contain the two strings 'foo' and 'bar'
        List<String> opts = comp.getOptions();
        assertNotNull(opts);
        assertEquals(2, opts.size());
        assertEquals("foo", opts.get(0));
        assertEquals("bar", opts.get(1));
    }

    /**
     * Verify that a missing right parenthesis inside a composite conversion
     * results in a ScanException with the expected message fragment.
     */
    @Test
    public void parseCompositeMissingRightParen_throwsScanException() {
        Parser<Object> parser = null;
        try {
            parser = new Parser<>("%replace(%msg");
            parser.parse();
            fail("Expected ScanException due to missing right parenthesis");
        } catch (ScanException e) {
            assertTrue(e.getMessage().contains("Expecting RIGHT_PARENTHESIS"));
            // The parser should also have logged the URL constant for more info.
            assertTrue(e.getMessage().contains(Parser.MISSING_RIGHT_PARENTHESIS));
        }
    }

    /**
     * Verify that the public compile() method returns a non‑null Converter
     * when a valid node tree and a correct converter map are supplied.
     */
    @Test
    public void compile_returnsConverter() throws Exception {
        // Use a simple pattern that will be compiled with the default map.
        Parser<Object> parser = new Parser<>("%msg");
        Node top = parser.parse();

        // The DEFAULT_COMPOSITE_CONVERTER_MAP already contains the mapping for
        // the identity composite converter and the replace converter.
        Map<String, String> map = Parser.DEFAULT_COMPOSITE_CONVERTER_MAP;

        Converter<Object> converter = parser.compile(top, map);
        assertNotNull(converter);
        // The concrete type depends on the parsed node; we only assert that
        // it implements the Converter interface.
        assertTrue(converter instanceof Converter);
    }

    /**
     * Verify that the internal helper methods behave correctly when the token
     * list is empty.  Calling E() should trigger an IllegalStateException
     * because T() expects a non‑null token.
     */
    @Test
    public void emptyTokenList_E_throwsIllegalStateException() {
        Parser<Object> parser = new Parser<>(new DummyTokenStream(Collections.emptyList()));
        try {
            parser.E();
            fail("Expected IllegalStateException when token list is empty");
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage().contains("All tokens consumed"));
        } catch (ScanException e) {
            fail("Did not expect ScanException here");
        }
    }

    /**
     * Verify that getNextToken / getCurentToken / advanceTokenPointer work as
     * expected by stepping through a known token list.
     */
    @Test
    public void tokenNavigation_worksCorrectly() throws Exception {
        // Create three tokens: LITERAL "a", PERCENT "%", SIMPLE_KEYWORD "msg"
        Token t1 = new Token(Token.LITERAL, "a");
        Token t2 = new Token(Token.PERCENT);
        Token t3 = new Token(Token.SIMPLE_KEYWORD, "msg");

        List<Token> tokens = Arrays.asList(t1, t2, t3);
        Parser<Object> parser = new Parser<>(new DummyTokenStream(tokens));

        // The first call to getCurentToken should return the literal token
        assertEquals(t1, parser.getCurentToken());

        // Advance and check the next token
        parser.advanceTokenPointer();
        assertEquals(t2, parser.getCurentToken());

        // getNextToken should return the percent token and move the pointer forward
        Token next = parser.getNextToken();
        assertEquals(t2, next);
        assertEquals(t3, parser.getCurentToken());

        // Another getNextToken should return the simple keyword token
        assertEquals(t3, parser.getNextToken());

        // After consuming all tokens, getCurentToken should return null
        assertNull(parser.getCurentToken());
    }
}
