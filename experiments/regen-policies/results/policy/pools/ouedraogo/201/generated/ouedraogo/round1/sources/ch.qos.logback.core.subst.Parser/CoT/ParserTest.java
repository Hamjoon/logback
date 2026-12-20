package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ParserTest {

    // ------------------------------------------------------------------------
    //  Public API of Parser (extracted)
    // ------------------------------------------------------------------------
    // public Parser(List<Token> tokenList)
    // public Node parse() throws ScanException
    // ------------------------------------------------------------------------

    /**
     * Helper to create a literal token.
     */
    private Token literal(String text) {
        return new Token(Token.Type.LITERAL, text);
    }

    /**
     * Helper to create a default‑separator token.
     */
    private Token defaultSep() {
        return Token.DEFAULT_SEP_TOKEN; // predefined token for “:-”
    }

    /**
     * Helper to create a start token ( “${” ).
     */
    private Token start() {
        return Token.START_TOKEN;
    }

    /**
     * Helper to create a left curly token ( “{” ).
     */
    private Token curlyLeft() {
        return Token.CURLY_LEFT_TOKEN;
    }

    /**
     * Helper to create a right curly token ( “}” ).
     */
    private Token curlyRight() {
        return Token.CURLY_RIGHT_TOKEN;
    }

    /**
     * Basic test – parsing a single literal token should return a literal node
     * with the same payload.
     */
    @Test
    public void testParseSingleLiteral() throws ScanException {
        List<Token> tokens = new ArrayList<>();
        tokens.add(literal("hello"));
        Parser parser = new Parser(tokens);
        Node node = parser.parse();

        assertNotNull("Node must not be null", node);
        assertEquals("Node type must be LITERAL", Node.Type.LITERAL, node.type);
        assertEquals("Payload must match the literal", "hello", node.payload);
    }

    /**
     * Parsing an empty token list should return {@code null}.
     */
    @Test
    public void testParseEmptyTokenList() throws ScanException {
        Parser parser = new Parser(new ArrayList<Token>());
        assertNull("Parsing empty token list must return null", parser.parse());
    }

    /**
     * Parsing a {@code null} token list should also return {@code null}.
     */
    @Test
    public void testParseNullTokenList() throws ScanException {
        Parser parser = new Parser(null);
        assertNull("Parsing null token list must return null", parser.parse());
    }

    /**
     * Test parsing of a simple variable reference without a default value:
     *   ${myVar}
     */
    @Test
    public void testParseVariableWithoutDefault() throws ScanException {
        List<Token> tokens = new ArrayList<>();
        tokens.add(start());                 // ${
        tokens.add(literal("myVar"));        // myVar
        tokens.add(curlyRight());            // }

        Parser parser = new Parser(tokens);
        Node node = parser.parse();

        assertNotNull("Variable node must not be null", node);
        assertEquals("Top node must be VARIABLE", Node.Type.VARIABLE, node.type);
        // The payload of a VARIABLE node is the inner expression node.
        Node inner = (Node) node.payload;
        assertNotNull("Inner node of variable must not be null", inner);
        assertEquals("Inner node must be LITERAL", Node.Type.LITERAL, inner.type);
        assertEquals("Inner payload must be the variable name", "myVar", inner.payload);
        // No default part should be present.
        assertNull("Default part must be null when not supplied", node.defaultPart);
    }

    /**
     * Test parsing of a variable with a default value:
     *   ${myVar:-default}
     */
    @Test
    public void testParseVariableWithDefault() throws ScanException {
        List<Token> tokens = new ArrayList<>();
        tokens.add(start());                 // ${
        tokens.add(literal("myVar"));        // myVar
        tokens.add(defaultSep());            // :-
        tokens.add(literal("default"));     // default
        tokens.add(curlyRight());            // }

        Parser parser = new Parser(tokens);
        Node node = parser.parse();

        assertNotNull("Variable node must not be null", node);
        assertEquals("Top node must be VARIABLE", Node.Type.VARIABLE, node.type);
        Node inner = (Node) node.payload;
        assertEquals("Inner node must be LITERAL (variable name)", Node.Type.LITERAL, inner.type);
        assertEquals("Variable name payload", "myVar", inner.payload);

        // The default part should be a literal node containing "default"
        Node def = (Node) node.defaultPart;
        assertNotNull("Default part must not be null", def);
        assertEquals("Default part must be LITERAL", Node.Type.LITERAL, def.type);
        assertEquals("Default payload must match", "default", def.payload);
    }

    /**
     * Test parsing of a variable with an empty default value:
     *   ${myVar:-}
     * The parser should create a default part that is an empty string literal.
     */
    @Test
    public void testParseVariableWithEmptyDefault() throws ScanException {
        List<Token> tokens = new ArrayList<>();
        tokens.add(start());                 // ${
        tokens.add(literal("myVar"));        // myVar
        tokens.add(defaultSep());            // :-
        tokens.add(curlyRight());            // }

        Parser parser = new Parser(tokens);
        Node node = parser.parse();

        assertNotNull("Variable node must not be null", node);
        assertEquals(Node.Type.VARIABLE, node.type);
        Node def = (Node) node.defaultPart;
        assertNotNull("Default part must be created even if empty", def);
        assertEquals(Node.Type.LITERAL, def.type);
        assertEquals(CoreConstants.EMPTY_STRING, def.payload);
    }

    /**
     * Test that a missing closing curly brace results in a {@link ScanException}
     * with the expected message.
     */
    @Test
    public void testMissingClosingCurlyThrowsException() {
        List<Token> tokens = new ArrayList<>();
        tokens.add(start());                 // ${
        tokens.add(literal("name"));         // name
        // No closing curly brace

        Parser parser = new Parser(tokens);
        try {
            parser.parse();
            fail("Expected ScanException due to missing '}'");
        } catch (ScanException e) {
            assertEquals("Expecting }", e.getMessage());
        }
    }

    /**
     * Test that a default separator directly after a left accolade without any
     * preceding literal triggers the specific exception message defined by the
     * constant {@code EXPECTING_DATA_AFTER_LEFT_ACCOLADE}.
     */
    @Test
    public void testDefaultAfterLeftAccoladeWithoutDataThrowsException() {
        List<Token> tokens = new ArrayList<>();
        tokens.add(curlyLeft());             // {
        tokens.add(defaultSep());            // :-
        tokens.add(literal("value"));        // value
        tokens.add(curlyRight());            // }

        Parser parser = new Parser(tokens);
        try {
            parser.parse();
            fail("Expected ScanException due to missing data after left accolade");
        } catch (ScanException e) {
            assertEquals(Parser.EXPECTING_DATA_AFTER_LEFT_ACCOLADE, e.getMessage());
        }
    }

    /**
     * Test parsing of a literal encapsulated in curly braces:
     *   {abc}
     * The parser should emit three literal nodes: "{", "abc", "}".
     */
    @Test
    public void testParseCurlyLiteral() throws ScanException {
        List<Token> tokens = new ArrayList<>();
        tokens.add(curlyLeft());             // {
        tokens.add(literal("abc"));          // abc
        tokens.add(curlyRight());            // }

        Parser parser = new Parser(tokens);
        Node node = parser.parse();

        // The top node returned is the left accolade literal node.
        assertNotNull(node);
        assertEquals(Node.Type.LITERAL, node.type);
        assertEquals(CoreConstants.LEFT_ACCOLADE, node.payload);

        // The left node should have its 'next' pointing to the inner literal.
        Node inner = node.next;
        assertNotNull(inner);
        assertEquals(Node.Type.LITERAL, inner.type);
        assertEquals("abc", inner.payload);

        // The inner node's 'next' should be the right accolade.
        Node right = inner.next;
        assertNotNull(right);
        assertEquals(Node.Type.LITERAL, right.type);
        assertEquals(CoreConstants.RIGHT_ACCOLADE, right.payload);
    }
}
