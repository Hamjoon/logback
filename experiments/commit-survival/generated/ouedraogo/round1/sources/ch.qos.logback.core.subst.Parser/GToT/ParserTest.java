package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class ParserTest {

    /* --------------------------------------------------------------------- */
    /* Helper methods                                                       */
    /* --------------------------------------------------------------------- */

    private Token token(Token.Type type, String payload) {
        return new Token(type, payload);
    }

    private List<Token> tokens(Token... ts) {
        List<Token> list = new ArrayList<>();
        Collections.addAll(list, ts);
        return list;
    }

    private Node literal(String s) {
        return new Node(Node.Type.LITERAL, s);
    }

    private Node variable(Node payload, Node defaultPart) {
        if (defaultPart == null) {
            return new Node(Node.Type.VARIABLE, payload);
        }
        return new Node(Node.Type.VARIABLE, payload, defaultPart);
    }

    /* --------------------------------------------------------------------- */
    /* Public method: Parser(List<Token>)                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void constructor_shouldStoreTokenList() {
        List<Token> list = tokens(token(Token.Type.LITERAL, "a"));
        Parser parser = new Parser(list);
        // No direct accessor – we just verify that parse works with the stored list
        assertNotNull(parser);
    }

    /* --------------------------------------------------------------------- */
    /* Public method: parse()                                                */
    /* --------------------------------------------------------------------- */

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
    public void parse_singleLiteral_returnsLiteralNode() throws ScanException {
        List<Token> list = tokens(token(Token.Type.LITERAL, "hello"));
        Parser parser = new Parser(list);
        Node expected = literal("hello");
        assertEquals(expected, parser.parse());
    }

    @Test
    public void parse_curlyBraceWithoutDefault_returnsBraceChain() throws ScanException {
        // Input: {x}
        List<Token> list = tokens(
                token(Token.Type.CURLY_LEFT, null),   // {
                token(Token.Type.LITERAL, "x"),       // x
                token(Token.Type.CURLY_RIGHT, null)   // }
        );
        Parser parser = new Parser(list);

        // Expected chain: "{" -> "x" -> "}"
        Node left = literal(CoreConstants.LEFT_ACCOLADE);
        Node inner = literal("x");
        Node right = literal(CoreConstants.RIGHT_ACCOLADE);
        left.append(inner);
        left.append(right);

        assertEquals(left, parser.parse());
    }

    @Test
    public void parse_variableWithDefault_returnsVariableNode() throws ScanException {
        // Input: ${foo:-bar}
        List<Token> list = tokens(
                token(Token.Type.START, null),          // ${
                token(Token.Type.LITERAL, "foo"),       // foo
                token(Token.Type.DEFAULT, null),        // :-
                token(Token.Type.LITERAL, "bar"),       // bar
                token(Token.Type.CURLY_RIGHT, null)    // }
        );
        Parser parser = new Parser(list);

        Node payload = literal("foo");
        Node defaultPart = literal("bar");
        Node expected = variable(payload, defaultPart);

        assertEquals(expected, parser.parse());
    }

    @Test
    public void parse_variableWithEmptyDefault_returnsVariableNodeWithEmptyString() throws ScanException {
        // Input: ${foo:-}
        List<Token> list = tokens(
                token(Token.Type.START, null),          // ${
                token(Token.Type.LITERAL, "foo"),       // foo
                token(Token.Type.DEFAULT, null),        // :-
                token(Token.Type.CURLY_RIGHT, null)    // }
        );
        Parser parser = new Parser(list);

        Node payload = literal("foo");
        Node defaultPart = literal(CoreConstants.EMPTY_STRING);
        Node expected = variable(payload, defaultPart);

        assertEquals(expected, parser.parse());
    }

    @Test
    public void parse_missingClosingBrace_throwsScanException() {
        // Input: ${foo   (no closing })
        List<Token> list = tokens(
                token(Token.Type.START, null),          // ${
                token(Token.Type.LITERAL, "foo")        // foo
                // missing CURLY_RIGHT
        );
        Parser parser = new Parser(list);
        try {
            parser.parse();
            fail("Expected ScanException due to missing '}'");
        } catch (ScanException e) {
            assertEquals("Expecting }", e.getMessage());
        }
    }

    @Test
    public void parse_defaultTokenWithoutDataAfterLeftAccolade_throwsScanException() {
        // Input: {:-x}
        List<Token> list = tokens(
                token(Token.Type.CURLY_LEFT, null),   // {
                token(Token.Type.DEFAULT, null),      // :-
                token(Token.Type.LITERAL, "x"),       // x
                token(Token.Type.CURLY_RIGHT, null)   // }
        );
        Parser parser = new Parser(list);
        try {
            parser.parse();
            fail("Expected ScanException due to missing data after left accolade");
        } catch (ScanException e) {
            assertEquals(Parser.EXPECTING_DATA_AFTER_LEFT_ACCOLADE, e.getMessage());
        }
    }

    @Test
    public void parse_complexNestedStructure() throws ScanException {
        // Input: ${{foo:-${bar}}}
        // Token sequence:
        // START, CURLY_LEFT, LITERAL "foo", DEFAULT, START, LITERAL "bar", CURLY_RIGHT, CURLY_RIGHT, CURLY_RIGHT
        List<Token> list = tokens(
                token(Token.Type.START, null),          // ${
                token(Token.Type.CURLY_LEFT, null),     // {
                token(Token.Type.LITERAL, "foo"),       // foo
                token(Token.Type.DEFAULT, null),        // :-
                token(Token.Type.START, null),          // ${
                token(Token.Type.LITERAL, "bar"),       // bar
                token(Token.Type.CURLY_RIGHT, null),    // }
                token(Token.Type.CURLY_RIGHT, null),    // }
                token(Token.Type.CURLY_RIGHT, null)     // }
        );
        Parser parser = new Parser(list);

        // Build expected structure manually
        // inner variable ${bar}
        Node innerVar = variable(literal("bar"), null);
        // default part is the inner variable node
        Node payload = literal("foo");
        Node outerVar = variable(payload, innerVar);
        // The whole thing is wrapped by a leading and trailing brace because of the outermost '{' '}' pair
        Node leftBrace = literal(CoreConstants.LEFT_ACCOLADE);
        Node rightBrace = literal(CoreConstants.RIGHT_ACCOLADE);
        leftBrace.append(outerVar);
        leftBrace.append(rightBrace);

        assertEquals(leftBrace, parser.parse());
    }

    /* --------------------------------------------------------------------- */
    /* Static constant verification                                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void staticConstant_EXPECTING_DATA_AFTER_LEFT_ACCOLADE_isCorrect() {
        assertEquals("Expecting at least a literal between left accolade and ':-'",
                Parser.EXPECTING_DATA_AFTER_LEFT_ACCOLADE);
    }
}
