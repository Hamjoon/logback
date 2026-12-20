package ch.qos.logback.core.pattern.parser;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.IdentityCompositeConverter;
import ch.qos.logback.core.pattern.ReplacingCompositeConverter;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class ParserTest {

    /**
     * Minimal concrete {@link TokenStream} that returns a pre‑built list of tokens.
     * This allows us to test the parser logic without depending on the real
     * tokenisation algorithm.
     */
    private static class DummyTokenStream extends TokenStream {
        private final List<Token> tokens;

        DummyTokenStream(List<Token> tokens) {
            this.tokens = tokens;
        }

        @Override
        public List<Token> tokenize() {
            return tokens;
        }
    }

    /**
     * Helper to create a token with a single String value.
     */
    private static Token token(int type, String value) {
        return new Token(type, value);
    }

    /**
     * Helper to create a token that carries an option list.
     */
    private static Token optionToken(List<String> options) {
        return new Token(Token.OPTION, options);
    }

    /**
     * -----------------------------------------------------------------
     * 1.  Simple literal parsing – pattern consisting of a single LITERAL.
     * -----------------------------------------------------------------
     */
    @Test
    public void testParseSingleLiteral() throws Exception {
        List<Token> tokens = Collections.singletonList(
                token(Token.LITERAL, "helloWorld")
        );

        Parser<Object> parser = new Parser<>(new DummyTokenStream(tokens));

        Node result = parser.parse();

        assertNotNull("Resulting node must not be null", result);
        assertEquals("Node type must be LITERAL", Node.LITERAL, result.getType());
        assertEquals("Node value must match the literal", "helloWorld", result.getValue());
        assertNull("There must be no next node", result.getNext());
    }

    /**
     * -----------------------------------------------------------------
     * 2.  Percent + simple keyword (no options) – e.g. "%msg".
     * -----------------------------------------------------------------
     */
    @Test
    public void testParsePercentSimpleKeyword() throws Exception {
        List<Token> tokens = Arrays.asList(
                token(Token.PERCENT, "%"),
                token(Token.SIMPLE_KEYWORD, "msg")
        );

        Parser<Object> parser = new Parser<>(new DummyTokenStream(tokens));

        Node result = parser.parse();

        assertNotNull("Result must not be null", result);
        // SimpleKeywordNode extends FormattingNode
        assertTrue("Result should be a FormattingNode (SimpleKeywordNode)",
                result instanceof FormattingNode);
        assertEquals("Keyword token value must be stored as node value",
                "msg", result.getValue());
        // No options – next must be null
        assertNull("No following node expected", result.getNext());
    }

    /**
     * -----------------------------------------------------------------
     * 3.  Composite converter with a child literal and an option list.
     *     Pattern: "%replace(inner)%{opt1,opt2}"
     * -----------------------------------------------------------------
     */
    @Test
    public void testParseCompositeWithOption() throws Exception {
        List<Token> tokens = Arrays.asList(
                token(Token.PERCENT, "%"),
                token(Token.COMPOSITE_KEYWORD, "replace"),
                // child expression: a literal "inner"
                token(Token.LITERAL, "inner"),
                token(Token.RIGHT_PARENTHESIS, ")"),
                // option token following the composite
                optionToken(Arrays.asList("opt1", "opt2"))
        );

        Parser<Object> parser = new Parser<>(new DummyTokenStream(tokens));

        Node result = parser.parse();

        assertNotNull("Root node must not be null", result);
        assertTrue("Root must be a CompositeNode (subclass of FormattingNode)",
                result instanceof FormattingNode);
        assertEquals("Composite keyword must be 'replace'", "replace", result.getValue());

        // Verify child node
        Node child = ((CompositeNode) result).getChildNode();
        assertNotNull("Composite must have a child node", child);
        assertEquals("Child node type must be LITERAL", Node.LITERAL, child.getType());
        assertEquals("Child node value must be 'inner'", "inner", child.getValue());

        // Verify options attached to the composite
        CompositeNode compNode = (CompositeNode) result;
        List<String> opts = compNode.getOptions();
        assertNotNull("Options list must not be null", opts);
        assertEquals("Two options expected", 2, opts.size());
        assertEquals("First option", "opt1", opts.get(0));
        assertEquals("Second option", "opt2", opts.get(1));
    }

    /**
     * -----------------------------------------------------------------
     * 4.  Composite without a closing right parenthesis – should raise
     *     ScanException with a helpful error message.
     * -----------------------------------------------------------------
     */
    @Test
    public void testCompositeMissingRightParenthesisThrows() {
        List<Token> tokens = Arrays.asList(
                token(Token.PERCENT, "%"),
                token(Token.COMPOSITE_KEYWORD, "replace"),
                token(Token.LITERAL, "inner")
                // No RIGHT_PARENTHESIS token
        );

        Parser<Object> parser = new Parser<>(new DummyTokenStream(tokens));

        try {
            parser.parse();
            fail("Expected ScanException due to missing ')'");
        } catch (ScanException e) {
            assertTrue("Error message should mention RIGHT_PARENTHESIS",
                    e.getMessage().contains("Expecting RIGHT_PARENTHESIS"));
            // Verify that the static URL constant is part of the logged error (added via addError)
            // Since addError writes to the internal status manager, we just check that the message contains the URL.
            assertTrue("Message should contain the reference URL",
                    e.getMessage().contains(Parser.MISSING_RIGHT_PARENTHESIS));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    /**
     * -----------------------------------------------------------------
     * 5.  Eopt when there are no further tokens – must return null.
     * -----------------------------------------------------------------
     */
    @Test
    public void testEoptReturnsNullAtEndOfInput() throws Exception {
        List<Token> tokens = Collections.singletonList(
                token(Token.LITERAL, "only")
        );

        Parser<Object> parser = new Parser<>(new DummyTokenStream(tokens));

        // Consume the single literal via parse()
        parser.parse();

        // At this point the pointer is at the end of the token list.
        Node eopt = parser.Eopt();

        assertNull("Eopt should return null when no more tokens are available", eopt);
    }

    /**
     * -----------------------------------------------------------------
     * 6.  expectNotNull throws IllegalStateException when a null token is supplied.
     * -----------------------------------------------------------------
     */
    @Test(expected = IllegalStateException.class)
    public void testExpectNotNullThrowsWhenTokenIsNull() {
        Parser<Object> parser = new Parser<>(new DummyTokenStream(Collections.emptyList()));
        parser.expectNotNull(null, "something");
    }

    /**
     * -----------------------------------------------------------------
     * 7.  Token navigation helpers – getCurentToken, getNextToken,
     *     advanceTokenPointer – work as documented.
     * -----------------------------------------------------------------
     */
    @Test
    public void testTokenNavigationMethods() throws Exception {
        List<Token> tokens = Arrays.asList(
                token(Token.LITERAL, "first"),
                token(Token.LITERAL, "second")
        );

        Parser<Object> parser = new Parser<>(new DummyTokenStream(tokens));

        // Initially pointer = 0
        Token cur = parser.getCurentToken();
        assertNotNull("Current token should be first element", cur);
        assertEquals("First token value", "first", cur.getValue());

        // getNextToken should return the same token and move pointer forward
        Token next = parser.getNextToken();
        assertEquals("getNextToken should return first token", "first", next.getValue());

        // Now pointer is at index 1
        Token cur2 = parser.getCurentToken();
        assertEquals("Current token now should be second", "second", cur2.getValue());

        // advance manually
        parser.advanceTokenPointer();

        // Pointer is now past the list
        assertNull("No token should be present after advancing past end", parser.getCurentToken());
        assertNull("getNextToken should return null at end", parser.getNextToken());
    }

    /**
     * -----------------------------------------------------------------
     * 8.  Constructor that receives a pattern string and an escape util.
     *     When the underlying TokenStream throws IllegalArgumentException,
     *     the parser must wrap it into a ScanException.
     * -----------------------------------------------------------------
     */
    @Test
    public void testParserStringCtorWrapsIllegalArgumentException() {
        // Use a dummy escape util – the implementation does not matter here.
        IEscapeUtil escapeUtil = new RegularEscapeUtil();

        // We need a TokenStream that throws IllegalArgumentException from its constructor.
        // Because the real Parser(String, IEscapeUtil) creates a TokenStream internally,
        // we cannot inject a faulty stream directly. Instead we provoke the failure
        // by passing a null pattern (the real TokenStream validates the pattern).
        // The exact behaviour of TokenStream is not part of the public contract,
        // but the Parser is required to translate any IllegalArgumentException
        // into a ScanException.
        try {
            new Parser<>(null, escapeUtil);
            fail("Expected ScanException due to illegal argument in TokenStream");
        } catch (ScanException e) {
            assertTrue("Root cause must be IllegalArgumentException",
                    e.getCause() instanceof IllegalArgumentException);
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    /**
     * -----------------------------------------------------------------
     * 9.  Verify that the static DEFAULT_COMPOSITE_CONVERTER_MAP contains the
     *     expected default entries.
     * -----------------------------------------------------------------
     */
    @Test
    public void testDefaultCompositeConverterMapContents() {
        assertEquals("IdentityCompositeConverter should be mapped to the bare composite keyword",
                IdentityCompositeConverter.class.getName(),
                Parser.DEFAULT_COMPOSITE_CONVERTER_MAP.get(Token.BARE_COMPOSITE_KEYWORD_TOKEN.getValue().toString()));

        assertEquals("ReplacingCompositeConverter should be mapped to the word 'replace'",
                ReplacingCompositeConverter.class.getName(),
                Parser.DEFAULT_COMPOSITE_CONVERTER_MAP.get(Parser.REPLACE_CONVERTER_WORD));
    }

    /**
     * -----------------------------------------------------------------
     * 10.  Compile method creates a Compiler and returns a Converter.
     *      We only verify that the method does not throw and returns a non‑null
     *      Converter when supplied with a minimal node tree.
     * -----------------------------------------------------------------
     */
    @Test
    public void testCompileReturnsConverter() {
        // Build a minimal node tree: a single literal node.
        Node literalNode = new Node(Node.LITERAL, "test");

        Parser<Object> parser = new Parser<>(new DummyTokenStream(Collections.emptyList()));
        // Use the DEFAULT_COMPOSITE_CONVERTER_MAP as the converter map.
        Converter<Object> converter = parser.compile(literalNode, Parser.DEFAULT_COMPOSITE_CONVERTER_MAP);

        assertNotNull("Compile should return a non‑null Converter", converter);
    }
}
