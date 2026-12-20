package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ParserTest {

    /* -------------------------------------------------------------
     * Helper methods to build token lists
     * ------------------------------------------------------------- */
    private Token literal(String txt) {
        return new Token(Token.Type.LITERAL, txt);
    }

    private Token start() {
        return Token.START_TOKEN;
    }

    private Token curlyLeft() {
        return Token.CURLY_LEFT_TOKEN;
    }

    private Token curlyRight() {
        return Token.CURLY_RIGHT_TOKEN;
    }

    private Token defaultSep() {
        return Token.DEFAULT_SEP_TOKEN;
    }

    /* -------------------------------------------------------------
     * 1. parse() – null / empty list
     * ------------------------------------------------------------- */
    @Test
    public void parseNullOrEmptyReturnsNull() throws ScanException {
        Parser p1 = new Parser(null);
        assertNull(p1.parse());

        Parser p2 = new Parser(new ArrayList<>());
        assertNull(p2.parse());
    }

    /* -------------------------------------------------------------
     * 2. parse() – simple literal
     * ------------------------------------------------------------- */
    @Test
    public void parseSimpleLiteral() throws ScanException {
        List<Token> tokens = Arrays.asList(literal("hello"));
        Parser parser = new Parser(tokens);
        Node result = parser.parse();

        Node expected = new Node(Node.Type.LITERAL, "hello");
        assertEquals(expected, result);
    }

    /* -------------------------------------------------------------
     * 3. parse() – variable without default
     *    ${foo}
     * ------------------------------------------------------------- */
    @Test
    public void parseVariableWithoutDefault() throws ScanException {
        List<Token> tokens = Arrays.asList(
                start(),
                literal("foo"),
                curlyRight()
        );
        Parser parser = new Parser(tokens);
        Node result = parser.parse();

        // inner expression is a literal node "foo"
        Node inner = new Node(Node.Type.LITERAL, "foo");
        // variable node – defaultPart is null
        Node expected = new Node(Node.Type.VARIABLE, inner);
        assertEquals(expected, result);
    }

    /* -------------------------------------------------------------
     * 4. parse() – variable with default value
     *    ${foo:-bar}
     * ------------------------------------------------------------- */
    @Test
    public void parseVariableWithDefault() throws ScanException {
        List<Token> tokens = Arrays.asList(
                start(),
                literal("foo"),
                defaultSep(),
                literal("bar"),
                curlyRight()
        );
        Parser parser = new Parser(tokens);
        Node result = parser.parse();

        Node inner = new Node(Node.Type.LITERAL, "foo");
        Node defaultNode = new Node(Node.Type.LITERAL, "bar");
        Node expected = new Node(Node.Type.VARIABLE, inner, defaultNode);
        assertEquals(expected, result);
    }

    /* -------------------------------------------------------------
     * 5. parse() – variable with empty default (i.e. ${foo:-})
     * ------------------------------------------------------------- */
    @Test
    public void parseVariableWithEmptyDefault() throws ScanException {
        List<Token> tokens = Arrays.asList(
                start(),
                literal("foo"),
                defaultSep(),
                curlyRight()
        );
        Parser parser = new Parser(tokens);
        Node result = parser.parse();

        Node inner = new Node(Node.Type.LITERAL, "foo");
        Node emptyDefault = new Node(Node.Type.LITERAL, CoreConstants.EMPTY_STRING);
        Node expected = new Node(Node.Type.VARIABLE, inner, emptyDefault);
        assertEquals(expected, result);
    }

    /* -------------------------------------------------------------
     * 6. parse() – conditional expression with default separator
     *    ${a:-b}
     * ------------------------------------------------------------- */
    @Test
    public void parseConditionalExpressionWithDefaultSeparator() throws ScanException {
        List<Token> tokens = Arrays.asList(
                curlyLeft(),
                literal("a"),
                defaultSep(),
                literal("b"),
                curlyRight()
        );
        Parser parser = new Parser(tokens);
        Node result = parser.parse();

        // Build expected chain: { a :- b }
        Node leftCurly = new Node(Node.Type.LITERAL, CoreConstants.LEFT_ACCOLADE);
        Node rightCurly = new Node(Node.Type.LITERAL, CoreConstants.RIGHT_ACCOLADE);

        Node a = new Node(Node.Type.LITERAL, "a");
        Node sep = new Node(Node.Type.LITERAL, CoreConstants.DEFAULT_VALUE_SEPARATOR);
        Node b = new Node(Node.Type.LITERAL, "b");

        // Build inner chain a :- b
        a.append(sep);
        a.append(b);

        // Wrap with curly braces
        leftCurly.append(a);
        leftCurly.append(rightCurly);

        assertEquals(leftCurly, result);
    }

    /* -------------------------------------------------------------
     * 7. parse() – conditional expression without default separator
     *    ${x}
     * ------------------------------------------------------------- */
    @Test
    public void parseConditionalExpressionWithoutDefaultSeparator() throws ScanException {
        List<Token> tokens = Arrays.asList(
                curlyLeft(),
                literal("x"),
                curlyRight()
        );
        Parser parser = new Parser(tokens);
        Node result = parser.parse();

        Node leftCurly = new Node(Node.Type.LITERAL, CoreConstants.LEFT_ACCOLADE);
        Node rightCurly = new Node(Node.Type.LITERAL, CoreConstants.RIGHT_ACCOLADE);
        Node x = new Node(Node.Type.LITERAL, "x");

        leftCurly.append(x);
        leftCurly.append(rightCurly);

        assertEquals(leftCurly, result);
    }

    /* -------------------------------------------------------------
     * 8. C() – error when default token appears immediately after '{'
     *    ${:-b}
     * ------------------------------------------------------------- */
    @Test
    public void conditionalMissingDataAfterLeftAccoladeThrows() {
        List<Token> tokens = Arrays.asList(
                curlyLeft(),
                defaultSep(),
                literal("b"),
                curlyRight()
        );
        Parser parser = new Parser(tokens);
        ScanException thrown = assertThrows(ScanException.class, parser::parse);
        assertThat(thrown.getMessage(), containsString(Parser.EXPECTING_DATA_AFTER_LEFT_ACCOLADE));
    }

    /* -------------------------------------------------------------
     * 9. expectCurlyRight – throws ScanException for non‑'}' token
     * ------------------------------------------------------------- */
    @Test
    public void expectCurlyRightThrowsWhenTokenIsNotRightBrace() {
        Parser parser = new Parser(Arrays.asList(literal("x"))); // dummy list
        Token notRight = literal("notRight"); // type LITERAL, not CURLY_RIGHT
        ScanException ex = assertThrows(ScanException.class, () -> parser.expectCurlyRight(notRight));
        assertEquals("Expecting }", ex.getMessage());
    }

    /* -------------------------------------------------------------
     * 10. expectNotNull – throws IllegalArgumentException when token is null
     * ------------------------------------------------------------- */
    @Test
    public void expectNotNullThrowsWhenTokenIsNull() {
        Parser parser = new Parser(Arrays.asList(literal("x")));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> parser.expectNotNull(null, "something"));
        assertThat(ex.getMessage(), containsString("All tokens consumed but was expecting \"something\""));
    }

    /* -------------------------------------------------------------
     * 11. isDefaultToken – true only for DEFAULT token
     * ------------------------------------------------------------- */
    @Test
    public void isDefaultTokenBehaviour() {
        Parser parser = new Parser(new ArrayList<>());

        assertTrue(parser.isDefaultToken(defaultSep()));
        assertFalse(parser.isDefaultToken(literal("foo")));
        assertFalse(parser.isDefaultToken(start()));
        assertFalse(parser.isDefaultToken(null));
    }

    /* -------------------------------------------------------------
     * 12. advanceTokenPointer / peekAtCurentToken – basic pointer movement
     * ------------------------------------------------------------- */
    @Test
    public void advanceAndPeekBehaviour() {
        List<Token> tokens = Arrays.asList(literal("a"), literal("b"));
        Parser parser = new Parser(tokens);

        // initially points to first token
        assertEquals(literal("a"), parser.peekAtCurentToken());

        // advance once
        parser.advanceTokenPointer();
        assertEquals(literal("b"), parser.peekAtCurentToken());

        // advance beyond list
        parser.advanceTokenPointer();
        assertNull(parser.peekAtCurentToken());
    }

    /* -------------------------------------------------------------
     * 13. Eopt – returns null at end of input, otherwise parses next E
     * ------------------------------------------------------------- */
    @Test
    public void eoptBehaviour() throws ScanException {
        // case 1: no more tokens -> null
        Parser p1 = new Parser(new ArrayList<>());
        assertNull(p1.Eopt());

        // case 2: another literal after first one
        List<Token> tokens = Arrays.asList(literal("first"), literal("second"));
        Parser p2 = new Parser(tokens);
        // consume first literal via E()
        Node first = p2.E();
        assertEquals(new Node(Node.Type.LITERAL, "first"), first);
        // now Eopt should parse the second literal
        Node second = p2.Eopt();
        assertEquals(new Node(Node.Type.LITERAL, "second"), second);
    }

    /* -------------------------------------------------------------
     * 14. Full mixed expression: ${a}b${c:-d}
     * ------------------------------------------------------------- */
    @Test
    public void parseComplexMixedExpression() throws ScanException {
        List<Token> tokens = Arrays.asList(
                start(), literal("a"), curlyRight(),
                literal("b"),
                start(), literal("c"), defaultSep(), literal("d"), curlyRight()
        );
        Parser parser = new Parser(tokens);
        Node result = parser.parse();

        // Build expected chain:
        // 1) variable ${a}
        Node varA = new Node(Node.Type.VARIABLE,
                new Node(Node.Type.LITERAL, "a"));
        // 2) literal "b"
        Node litB = new Node(Node.Type.LITERAL, "b");
        // 3) variable ${c:-d}
        Node innerC = new Node(Node.Type.LITERAL, "c");
        Node defaultD = new Node(Node.Type.LITERAL, "d");
        Node varC = new Node(Node.Type.VARIABLE, innerC, defaultD);

        // Link them: varA -> litB -> varC
        varA.append(litB);
        varA.append(varC);

        assertEquals(varA, result);
    }
}
