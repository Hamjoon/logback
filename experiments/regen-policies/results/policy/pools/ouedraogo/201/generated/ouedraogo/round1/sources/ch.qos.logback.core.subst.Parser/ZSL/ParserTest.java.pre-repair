package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ParserTest {

    /* --------------------------------------------------------------------- */
    /* Helper methods                                                       */
    /* --------------------------------------------------------------------- */

    private List<Token> tokens(Token... ts) {
        List<Token> list = new ArrayList<>();
        for (Token t : ts) {
            list.add(t);
        }
        return list;
    }

    private Token lit(String value) {
        return new Token(Token.Type.LITERAL, value);
    }

    private Token start() {
        return Token.START_TOKEN; // token type START, payload is irrelevant
    }

    private Token leftCurly() {
        return Token.CURLY_LEFT_TOKEN; // token type CURLY_LEFT
    }

    private Token rightCurly() {
        return Token.CURLY_RIGHT_TOKEN; // token type CURLY_RIGHT
    }

    private Token defaultSep() {
        return Token.DEFAULT_SEP_TOKEN; // token type DEFAULT
    }

    /* --------------------------------------------------------------------- */
    /* parse() – null / empty input                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void parseReturnsNullWhenTokenListIsNull() throws ScanException {
        Parser parser = new Parser(null);
        assertNull(parser.parse());
    }

    @Test
    public void parseReturnsNullWhenTokenListIsEmpty() throws ScanException {
        Parser parser = new Parser(new ArrayList<>());
        assertNull(parser.parse());
    }

    /* --------------------------------------------------------------------- */
    /* Simple literal handling                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void parseSingleLiteral() throws ScanException {
        List<Token> list = tokens(lit("hello"));
        Parser parser = new Parser(list);
        Node result = parser.parse();

        Node expected = new Node(Node.Type.LITERAL, "hello");
        assertEquals(expected, result);
    }

    @Test
    public void parseTwoLiteralsAreAppended() throws ScanException {
        List<Token> list = tokens(lit("first"), lit("second"));
        Parser parser = new Parser(list);
        Node result = parser.parse();

        Node expected = new Node(Node.Type.LITERAL, "first");
        expected.append(new Node(Node.Type.LITERAL, "second"));
        assertEquals(expected, result);
    }

    /* --------------------------------------------------------------------- */
    /* Curly brace handling (no default)                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void parseCurlyWithInnerLiteral() throws ScanException {
        List<Token> list = tokens(leftCurly(), lit("inner"), rightCurly());
        Parser parser = new Parser(list);
        Node result = parser.parse();

        // Expected:  "{"  inner  "}"
        Node expected = new Node(Node.Type.LITERAL, CoreConstants.LEFT_ACCOLADE);
        expected.append(new Node(Node.Type.LITERAL, "inner"));
        expected.append(new Node(Node.Type.LITERAL, CoreConstants.RIGHT_ACCOLADE));

        assertEquals(expected, result);
    }

    @Test
    public void parseCurlyWithDefaultSeparatorInside() throws ScanException {
        // {inner:-default}
        List<Token> list = tokens(
                leftCurly(),
                lit("inner"),
                defaultSep(),
                lit("default"),
                rightCurly()
        );
        Parser parser = new Parser(list);
        Node result = parser.parse();

        // Build expected node manually
        Node inner = new Node(Node.Type.LITERAL, "inner");
        Node sep = new Node(Node.Type.LITERAL, CoreConstants.DEFAULT_VALUE_SEPARATOR);
        Node def = new Node(Node.Type.LITERAL, "default");
        inner.append(sep);
        inner.append(def);

        Node expected = new Node(Node.Type.LITERAL, CoreConstants.LEFT_ACCOLADE);
        expected.append(inner);
        expected.append(new Node(Node.Type.LITERAL, CoreConstants.RIGHT_ACCOLADE));

        assertEquals(expected, result);
    }

    @Test(expected = ScanException.class)
    public void parseCurlyMissingRightBraceThrows() throws ScanException {
        // {inner   (no closing })
        List<Token> list = tokens(leftCurly(), lit("inner"));
        Parser parser = new Parser(list);
        parser.parse(); // should raise ScanException via expectCurlyRight(null)
    }

    @Test(expected = IllegalArgumentException.class)
    public void parseCurlyMissingDataBeforeDefaultThrows() throws ScanException {
        // {:-default}
        List<Token> list = tokens(
                leftCurly(),
                defaultSep(),
                lit("default"),
                rightCurly()
        );
        Parser parser = new Parser(list);
        parser.parse(); // ScanException with specific message, wrapped in IllegalArgumentException
    }

    /* --------------------------------------------------------------------- */
    /* Variable handling (START token)                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void parseVariableWithoutDefault() throws ScanException {
        // ${var}
        List<Token> list = tokens(start(), lit("var"), rightCurly());
        Parser parser = new Parser(list);
        Node result = parser.parse();

        // Variable node contains the inner expression (a literal "var")
        Node inner = new Node(Node.Type.LITERAL, "var");
        Node variable = new Node(Node.Type.VARIABLE, inner); // defaultPart stays null

        assertEquals(variable, result);
    }

    @Test
    public void parseVariableWithDefaultLiteral() throws ScanException {
        // ${var:-def}
        List<Token> list = tokens(
                start(),
                lit("var"),
                defaultSep(),
                lit("def"),
                rightCurly()
        );
        Parser parser = new Parser(list);
        Node result = parser.parse();

        Node inner = new Node(Node.Type.LITERAL, "var");
        Node variable = new Node(Node.Type.VARIABLE, inner);
        Node def = new Node(Node.Type.LITERAL, "def");
        variable.defaultPart = def;

        assertEquals(variable, result);
    }

    @Test
    public void parseVariableWithEmptyDefaultWhenDefaultTokenPresentButNoExpression() throws ScanException {
        // ${var:-}
        List<Token> list = tokens(
                start(),
                lit("var"),
                defaultSep(),
                rightCurly()
        );
        Parser parser = new Parser(list);
        Node result = parser.parse();

        Node inner = new Node(Node.Type.LITERAL, "var");
        Node variable = new Node(Node.Type.VARIABLE, inner);
        // defaultPart should be an empty string literal (CoreConstants.EMPTY_STRING)
        Node empty = new Node(Node.Type.LITERAL, CoreConstants.EMPTY_STRING);
        variable.defaultPart = empty;

        assertEquals(variable, result);
    }

    /* --------------------------------------------------------------------- */
    /* Complex expression combining literals, variables and curly braces     */
    /* --------------------------------------------------------------------- */

    @Test
    public void parseComplexExpression() throws ScanException {
        // hello${var:-def}world{inner}
        List<Token> list = tokens(
                lit("hello"),
                start(),
                lit("var"),
                defaultSep(),
                lit("def"),
                rightCurly(),
                lit("world"),
                leftCurly(),
                lit("inner"),
                rightCurly()
        );
        Parser parser = new Parser(list);
        Node result = parser.parse();

        // Build expected tree step‑by‑step
        Node hello = new Node(Node.Type.LITERAL, "hello");

        Node varInner = new Node(Node.Type.LITERAL, "var");
        Node varNode = new Node(Node.Type.VARIABLE, varInner);
        Node def = new Node(Node.Type.LITERAL, "def");
        varNode.defaultPart = def;

        Node world = new Node(Node.Type.LITERAL, "world");

        Node curly = new Node(Node.Type.LITERAL, CoreConstants.LEFT_ACCOLADE);
        curly.append(new Node(Node.Type.LITERAL, "inner"));
        curly.append(new Node(Node.Type.LITERAL, CoreConstants.RIGHT_ACCOLADE));

        // chain them
        hello.append(varNode);
        hello.append(world);
        hello.append(curly);

        assertEquals(hello, result);
    }

    /* --------------------------------------------------------------------- */
    /* Direct tests for private helper methods through public behaviour      */
    /* --------------------------------------------------------------------- */

    @Test
    public void expectCurlyRightThrowsWhenTokenIsNotRightCurly() {
        // Build a parser that will reach expectCurlyRight with a LITERAL token
        List<Token> list = tokens(leftCurly(), lit("inner"), lit("oops"));
        Parser parser = new Parser(list);
        try {
            parser.parse();
            fail("Expected ScanException because token after inner literal is not a right curly");
        } catch (ScanException e) {
            assertEquals("Expecting }", e.getMessage());
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void expectNotNullThrowsWhenTokenIsNull() {
        // This situation is triggered when a right curly brace is missing.
        List<Token> list = tokens(leftCurly(), lit("inner"));
        Parser parser = new Parser(list);
        // parse() will eventually call expectCurlyRight(null) which calls expectNotNull(null)
        parser.parse();
    }
}
