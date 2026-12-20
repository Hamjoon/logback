package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ParserTest {

    // -------------------------------------------------------------------------
    // Helper methods to build token lists
    // -------------------------------------------------------------------------

    private Token literal(String text) {
        return new Token(Token.Type.LITERAL, text);
    }

    private Token defaultToken() {
        return Token.DEFAULT_SEP_TOKEN; // the static token representing ":-"
    }

    private Token startToken() {
        return Token.START_TOKEN; // "${"
    }

    private Token curlyLeft() {
        return Token.CURLY_LEFT_TOKEN; // "{"
    }

    private Token curlyRight() {
        return Token.CURLY_RIGHT_TOKEN; // "}"
    }

    // -------------------------------------------------------------------------
    // Basic parse() behaviour
    // -------------------------------------------------------------------------

    @Test
    public void parse_nullOrEmpty_returnsNull() throws ScanException {
        Parser p1 = new Parser(null);
        assertNull(p1.parse());

        Parser p2 = new Parser(new ArrayList<>());
        assertNull(p2.parse());
    }

    @Test
    public void parse_singleLiteral_returnsLiteralNode() throws ScanException {
        List<Token> tokens = new ArrayList<>();
        tokens.add(literal("hello"));
        Parser parser = new Parser(tokens);

        Node expected = new Node(Node.Type.LITERAL, "hello");
        assertEquals(expected, parser.parse());
    }

    @Test
    public void parse_twoLiterals_returnsChain() throws ScanException {
        List<Token> tokens = new ArrayList<>();
        tokens.add(literal("first"));
        tokens.add(literal("second"));
        Parser parser = new Parser(tokens);

        Node n1 = new Node(Node.Type.LITERAL, "first");
        Node n2 = new Node(Node.Type.LITERAL, "second");
        n1.append(n2); // chain the two literals

        assertEquals(n1, parser.parse());
    }

    // -------------------------------------------------------------------------
    // Variable parsing (START ... })
    // -------------------------------------------------------------------------

    @Test
    public void parse_variableWithoutDefault() throws ScanException {
        List<Token> tokens = new ArrayList<>();
        tokens.add(startToken());          // ${
        tokens.add(literal("var"));
        tokens.add(curlyRight());          // }
        Parser parser = new Parser(tokens);

        Node inner = new Node(Node.Type.LITERAL, "var");
        Node expected = new Node(Node.Type.VARIABLE, inner);

        assertEquals(expected, parser.parse());
    }

    @Test
    public void parse_variableWithDefaultValue() throws ScanException {
        List<Token> tokens = new ArrayList<>();
        tokens.add(startToken());          // ${
        tokens.add(literal("foo"));
        tokens.add(defaultToken());        // :-
        tokens.add(literal("bar"));
        tokens.add(curlyRight());          // }
        Parser parser = new Parser(tokens);

        Node varName = new Node(Node.Type.LITERAL, "foo");
        Node defaultVal = new Node(Node.Type.LITERAL, "bar");
        Node expected = new Node(Node.Type.VARIABLE, varName, defaultVal);

        assertEquals(expected, parser.parse());
    }

    @Test
    public void parse_variableWithEmptyDefault() throws ScanException {
        List<Token> tokens = new ArrayList<>();
        tokens.add(startToken());          // ${
        tokens.add(literal("foo"));
        tokens.add(defaultToken());        // :-
        tokens.add(curlyRight());          // }
        Parser parser = new Parser(tokens);

        Node varName = new Node(Node.Type.LITERAL, "foo");
        Node emptyDefault = new Node(Node.Type.LITERAL, CoreConstants.EMPTY_STRING);
        Node expected = new Node(Node.Type.VARIABLE, varName, emptyDefault);

        assertEquals(expected, parser.parse());
    }

    // -------------------------------------------------------------------------
    // Curly expression parsing (C)
    // -------------------------------------------------------------------------

    @Test
    public void parse_curlySimpleExpression() throws ScanException {
        List<Token> tokens = new ArrayList<>();
        tokens.add(curlyLeft());           // {
        tokens.add(literal("x"));
        tokens.add(curlyRight());          // }
        Parser parser = new Parser(tokens);

        Node left = new Node(Node.Type.LITERAL, CoreConstants.LEFT_ACCOLADE);
        Node inner = new Node(Node.Type.LITERAL, "x");
        Node right = new Node(Node.Type.LITERAL, CoreConstants.RIGHT_ACCOLADE);
        left.append(inner);
        left.append(right);

        assertEquals(left, parser.parse());
    }

    @Test
    public void parse_curlyWithDefaultSeparator() throws ScanException {
        List<Token> tokens = new ArrayList<>();
        tokens.add(curlyLeft());           // {
        tokens.add(literal("a"));
        tokens.add(defaultToken());        // :-
        tokens.add(literal("b"));
        tokens.add(curlyRight());          // }
        Parser parser = new Parser(tokens);

        // inner part: "a" + DEFAULT_VALUE_SEPARATOR + "b"
        Node a = new Node(Node.Type.LITERAL, "a");
        Node sep = new Node(Node.Type.LITERAL, CoreConstants.DEFAULT_VALUE_SEPARATOR);
        Node b = new Node(Node.Type.LITERAL, "b");
        a.append(sep);
        a.append(b);

        Node left = new Node(Node.Type.LITERAL, CoreConstants.LEFT_ACCOLADE);
        left.append(a);
        left.append(new Node(Node.Type.LITERAL, CoreConstants.RIGHT_ACCOLADE));

        assertEquals(left, parser.parse());
    }

    @Test(expected = ScanException.class)
    public void parse_curlyMissingDataBeforeDefault_throws() throws ScanException {
        List<Token> tokens = new ArrayList<>();
        tokens.add(curlyLeft());           // {
        tokens.add(defaultToken());        // :-
        tokens.add(curlyRight());          // }
        Parser parser = new Parser(tokens);
        parser.parse(); // should throw ScanException with EXPECTING_DATA_AFTER_LEFT_ACCOLADE
    }

    // -------------------------------------------------------------------------
    // Low‑level helper methods (package‑private) – exercised directly
    // -------------------------------------------------------------------------

    @Test
    public void isDefaultToken_recognisesDefault() {
        Parser parser = new Parser(new ArrayList<>());

        assertTrue(parser.isDefaultToken(defaultToken()));
        assertFalse(parser.isDefaultToken(literal("x")));
        assertFalse(parser.isDefaultToken(null));
    }

    @Test
    public void advance_and_peek_pointerBehaviour() {
        List<Token> tokens = new ArrayList<>();
        tokens.add(literal("first"));
        tokens.add(literal("second"));
        Parser parser = new Parser(tokens);

        // first peek
        assertEquals(tokens.get(0), parser.peekAtCurentToken());

        // advance and peek again
        parser.advanceTokenPointer();
        assertEquals(tokens.get(1), parser.peekAtCurentToken());

        // advance past end
        parser.advanceTokenPointer();
        assertNull(parser.peekAtCurentToken());
    }

    @Test(expected = IllegalArgumentException.class)
    public void expectNotNull_nullToken_throws() {
        Parser parser = new Parser(new ArrayList<>());
        parser.expectNotNull(null, "something");
    }

    @Test
    public void expectCurlyRight_correctToken_noException() throws ScanException {
        Parser parser = new Parser(new ArrayList<>());
        parser.expectCurlyRight(curlyRight()); // should pass silently
    }

    @Test(expected = ScanException.class)
    public void expectCurlyRight_wrongToken_throws() throws ScanException {
        Parser parser = new Parser(new ArrayList<>());
        parser.expectCurlyRight(literal("notRight")); // should throw ScanException
    }
}
