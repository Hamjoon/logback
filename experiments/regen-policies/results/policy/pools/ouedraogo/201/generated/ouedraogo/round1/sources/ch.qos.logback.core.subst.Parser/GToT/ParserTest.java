package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class ParserTest {

    /* --------------------------------------------------------------------- *
     *  Helper methods to build token lists                                   *
     * --------------------------------------------------------------------- */

    private Token literal(String text) {
        return new Token(Token.Type.LITERAL, text);
    }

    private Token curlyLeft() {
        return new Token(Token.Type.CURLY_LEFT, String.valueOf(CoreConstants.CURLY_LEFT));
    }

    private Token curlyRight() {
        return new Token(Token.Type.CURLY_RIGHT, String.valueOf(CoreConstants.CURLY_RIGHT));
    }

    private Token start() {
        return new Token(Token.Type.START, null);
    }

    private Token defaultSep() {
        // The library provides a static token constant, but creating an equivalent
        // token works as well.
        return new Token(Token.Type.DEFAULT, null);
    }

    private List<Token> tokens(Token... ts) {
        List<Token> list = new ArrayList<>();
        Collections.addAll(list, ts);
        return list;
    }

    /* --------------------------------------------------------------------- *
     *  Public method tests (Parser.parse)                                    *
     * --------------------------------------------------------------------- */

    @Test
    public void parse_nullTokenList_returnsNull() throws ScanException {
        Parser parser = new Parser(null);
        assertNull(parser.parse());
    }

    @Test
    public void parse_emptyTokenList_returnsNull() throws ScanException {
        Parser parser = new Parser(Collections.emptyList());
        assertNull(parser.parse());
    }

    @Test
    public void parse_simpleLiteral_returnsLiteralNode() throws ScanException {
        Parser parser = new Parser(tokens(literal("hello")));
        Node result = parser.parse();

        Node expected = new Node(Node.Type.LITERAL, "hello");
        assertEquals(expected, result);
    }

    @Test
    public void parse_curlyExpressionWithoutDefault_returnsCurlyChain() throws ScanException {
        // Input: {x}
        Parser parser = new Parser(tokens(
                curlyLeft(),
                literal("x"),
                curlyRight()
        ));

        Node result = parser.parse();

        // Build expected chain: LEFT_ACCOLADE -> "x" -> RIGHT_ACCOLADE
        Node left = new Node(Node.Type.LITERAL, CoreConstants.LEFT_ACCOLADE);
        Node inner = new Node(Node.Type.LITERAL, "x");
        Node right = new Node(Node.Type.LITERAL, CoreConstants.RIGHT_ACCOLADE);
        left.append(inner);
        left.append(right);

        assertEquals(left, result);
    }

    @Test
    public void parse_variableWithExplicitDefault_returnsVariableNodeWithDefault() throws ScanException {
        // Input: ${foo:-bar}
        Parser parser = new Parser(tokens(
                start(),
                literal("foo"),
                defaultSep(),
                literal("bar"),
                curlyRight()
        ));

        Node result = parser.parse();

        // Expected variable node:
        // payload = literal node "foo"
        // defaultPart = literal node "bar"
        Node payload = new Node(Node.Type.LITERAL, "foo");
        Node defaultPart = new Node(Node.Type.LITERAL, "bar");
        Node expected = new Node(Node.Type.VARIABLE, payload);
        expected.defaultPart = defaultPart;   // direct field access as per API

        assertEquals(expected, result);
    }

    @Test
    public void parse_variableWithMissingDefaultPart_returnsVariableNodeWithEmptyDefault() throws ScanException {
        // Input: ${foo:-}
        Parser parser = new Parser(tokens(
                start(),
                literal("foo"),
                defaultSep(),
                curlyRight()
        ));

        Node result = parser.parse();

        Node payload = new Node(Node.Type.LITERAL, "foo");
        Node emptyDefault = new Node(Node.Type.LITERAL, CoreConstants.EMPTY_STRING);
        Node expected = new Node(Node.Type.VARIABLE, payload);
        expected.defaultPart = emptyDefault;

        assertEquals(expected, result);
    }

    @Test
    public void parse_missingClosingBrace_throwsScanException() {
        // Input: ${foo   (no closing })
        Parser parser = new Parser(tokens(
                start(),
                literal("foo")
                // No CURLY_RIGHT token
        ));

        try {
            parser.parse();
            fail("Expected ScanException due to missing closing brace");
        } catch (ScanException e) {
            assertEquals("Expecting }", e.getMessage());
        }
    }

    @Test
    public void parse_missingLiteralAfterLeftAccolade_throwsScanException() {
        // Input: {:-}
        Parser parser = new Parser(tokens(
                curlyLeft(),
                defaultSep(),
                curlyRight()
        ));

        try {
            parser.parse();
            fail("Expected ScanException because there is no literal after left accolade");
        } catch (ScanException e) {
            assertEquals(Parser.EXPECTING_DATA_AFTER_LEFT_ACCOLADE, e.getMessage());
        }
    }

    @Test
    public void parse_complexNestedStructure_returnsCorrectTree() throws ScanException {
        // Input: ${{a:-b}:-${c}}
        // Token sequence:
        // START, CURLY_LEFT, LITERAL "a", DEFAULT, LITERAL "b", CURLY_RIGHT,
        // DEFAULT, START, LITERAL "c", CURLY_RIGHT, CURLY_RIGHT
        Parser parser = new Parser(tokens(
                start(),
                curlyLeft(),
                literal("a"),
                defaultSep(),
                literal("b"),
                curlyRight(),
                defaultSep(),
                start(),
                literal("c"),
                curlyRight(),
                curlyRight()
        ));

        Node result = parser.parse();

        // Build expected tree step‑by‑step
        // Inner curly: {a:-b}
        Node innerLeft = new Node(Node.Type.LITERAL, CoreConstants.LEFT_ACCOLADE);
        Node aNode = new Node(Node.Type.LITERAL, "a");
        Node sep = new Node(Node.Type.LITERAL, CoreConstants.DEFAULT_VALUE_SEPARATOR);
        Node bNode = new Node(Node.Type.LITERAL, "b");
        Node innerRight = new Node(Node.Type.LITERAL, CoreConstants.RIGHT_ACCOLADE);
        aNode.append(sep);
        aNode.append(bNode);
        innerLeft.append(aNode);
        innerLeft.append(innerRight);

        // Variable ${c}
        Node varC = new Node(Node.Type.VARIABLE,
                new Node(Node.Type.LITERAL, "c"));
        // No default, so defaultPart = empty string
        varC.defaultPart = new Node(Node.Type.LITERAL, CoreConstants.EMPTY_STRING);

        // Outer variable payload = inner curly node
        Node outerVar = new Node(Node.Type.VARIABLE, innerLeft);
        // default part = varC
        outerVar.defaultPart = varC;

        // The whole parse result is the outer variable node
        assertEquals(outerVar, result);
    }
}
