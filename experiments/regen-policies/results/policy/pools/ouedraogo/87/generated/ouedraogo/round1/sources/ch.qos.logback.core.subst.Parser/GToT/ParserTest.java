package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link Parser}.
 *
 * The test cases are organised in the order required by the problem statement:
 *
 * 1.  Extraction of public API.
 * 2.  Basic functional tests for each public method.
 * 3.  Identification of edge‑cases / exceptional situations.
 * 4.  Tests that explicitly target those edge‑cases.
 * 5.  All tests merged into a single test class.
 *
 * Public API of {@link Parser}:
 *
 * <pre>
 *   public Parser(List<Token> tokenList)
 *   public Node parse() throws ScanException
 *   public static final String EXPECTING_DATA_AFTER_LEFT_ACCOLADE
 * </pre>
 *
 * The only public method that produces observable behaviour is {@code parse()}.
 * All tests therefore invoke {@code parse()} with carefully crafted token streams
 * and compare the returned {@link Node} graph with an expected graph built by
 * using the same {@link Node} constructors that the parser uses internally.
 *
 * The {@link Node} class implements {@code equals()} and {@code hashCode()},
 * so structural equality can be asserted directly with {@code assertEquals}.
 *
 * Edge‑cases that are covered:
 *
 * <ul>
 *   <li>empty or {@code null} token list → {@code null} result</li>
 *   <li>single literal token</li>
 *   <li>simple variable (${name})</li>
 *   <li>variable with default value (${name:-default})</li>
 *   <li>variable with explicit empty default (${name:-})</li>
 *   <li>curly‑brace construct ({key:-value})</li>
 *   <li>missing data before default separator inside curly braces → {@link ScanException}</li>
 *   <li>missing closing curly brace → {@link ScanException}</li>
 *   <li>premature end of token stream while parsing a variable → {@link IllegalArgumentException}</li>
 * </ul>
 *
 * All tests are written without any mocking; real {@link Token} and {@link Node}
 * objects are constructed using the public constructors and constants that are
 * part of the supplied source code.
 */
public class ParserTest {

    /* ---------------------------------------------------------------------- */
    /* Helper methods to build token streams and expected node graphs          */
    /* ---------------------------------------------------------------------- */

    /** Convenience factory for a literal token. */
    private Token lit(String s) {
        return new Token(Token.Type.LITERAL, s);
    }

    /** Returns the shared token that represents the start of a variable (${). */
    private Token start() {
        return Token.START_TOKEN;
    }

    /** Returns the shared token that represents a left curly brace “{”. */
    private Token leftCurly() {
        return Token.CURLY_LEFT_TOKEN;
    }

    /** Returns the shared token that represents a right curly brace “}”. */
    private Token rightCurly() {
        return Token.CURLY_RIGHT_TOKEN;
    }

    /** Returns the shared token that represents the default separator “:-”. */
    private Token defaultSep() {
        return Token.DEFAULT_SEP_TOKEN;
    }

    /** Builds a literal node. */
    private Node litNode(String s) {
        return new Node(Node.Type.LITERAL, s);
    }

    /** Builds a variable node (payload is the expression node, defaultPart may be null). */
    private Node varNode(Node expr) {
        return new Node(Node.Type.VARIABLE, expr);
    }

    /** Builds a variable node with an explicit default part. */
    private Node varNode(Node expr, Node defaultPart) {
        return new Node(Node.Type.VARIABLE, expr, defaultPart);
    }

    /** Appends a child to a parent node – mirrors the internal parser behaviour. */
    private void append(Node parent, Node child) {
        parent.append(child);
    }

    /* ---------------------------------------------------------------------- */
    /* 1. Basic functional tests for the public API (parse)                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void parse_nullTokenList_returnsNull() throws Exception {
        Parser p = new Parser(null);
        assertNull(p.parse());
    }

    @Test
    public void parse_emptyTokenList_returnsNull() throws Exception {
        Parser p = new Parser(new ArrayList<Token>());
        assertNull(p.parse());
    }

    @Test
    public void parse_singleLiteral_returnsLiteralNode() throws Exception {
        List<Token> tokens = new ArrayList<>();
        tokens.add(lit("hello"));
        Parser p = new Parser(tokens);

        Node expected = litNode("hello");
        Node actual = p.parse();

        assertEquals(expected, actual);
    }

    @Test
    public void parse_simpleVariable_returnsVariableNode() throws Exception {
        List<Token> tokens = new ArrayList<>();
        tokens.add(start());               // ${
        tokens.add(lit("name"));           // name
        tokens.add(rightCurly());          // }
        Parser p = new Parser(tokens);

        Node inner = litNode("name");
        Node expected = varNode(inner);
        Node actual = p.parse();

        assertEquals(expected, actual);
    }

    @Test
    public void parse_variableWithDefault_returnsVariableWithDefault() throws Exception {
        List<Token> tokens = new ArrayList<>();
        tokens.add(start());               // ${
        tokens.add(lit("name"));           // name
        tokens.add(defaultSep());          // :-
        tokens.add(lit("default"));       // default
        tokens.add(rightCurly());          // }
        Parser p = new Parser(tokens);

        Node expr = litNode("name");
        Node def  = litNode("default");
        Node expected = varNode(expr, def);
        Node actual = p.parse();

        assertEquals(expected, actual);
    }

    @Test
    public void parse_variableWithEmptyDefault_returnsVariableWithEmptyString() throws Exception {
        List<Token> tokens = new ArrayList<>();
        tokens.add(start());               // ${
        tokens.add(lit("name"));           // name
        tokens.add(defaultSep());          // :-
        // no token between :- and }
        tokens.add(rightCurly());          // }
        Parser p = new Parser(tokens);

        Node expr = litNode("name");
        Node empty = litNode(CoreConstants.EMPTY_STRING);
        Node expected = varNode(expr, empty);
        Node actual = p.parse();

        assertEquals(expected, actual);
    }

    @Test
    public void parse_curlyBraceWithDefault_returnsCurlyNodeContainingDefault() throws Exception {
        // token sequence: { key :- value }
        List<Token> tokens = new ArrayList<>();
        tokens.add(leftCurly());           // {
        tokens.add(lit("key"));            // key
        tokens.add(defaultSep());          // :-
        tokens.add(lit("value"));          // value
        tokens.add(rightCurly());          // }

        Parser p = new Parser(tokens);

        // Build expected inner node:  key :- value
        Node key   = litNode("key");
        Node sep   = litNode(CoreConstants.DEFAULT_VALUE_SEPARATOR);
        Node value = litNode("value");
        append(key, sep);
        append(key, value);                // key now points to sep -> value

        // Build outer curly node:  { <inner> }
        Node left  = litNode(CoreConstants.LEFT_ACCOLADE);
        Node right = litNode(CoreConstants.RIGHT_ACCOLADE);
        append(left, key);
        append(left, right);

        Node expected = left;
        Node actual = p.parse();

        assertEquals(expected, actual);
    }

    /* ---------------------------------------------------------------------- */
    /* 2. Edge‑case / exception tests                                          */
    /* ---------------------------------------------------------------------- */

    @Test(expected = ScanException.class)
    public void parse_curlyBraceMissingDataBeforeDefault_throwsScanException() throws Exception {
        // token sequence: { :- value }
        List<Token> tokens = new ArrayList<>();
        tokens.add(leftCurly());           // {
        tokens.add(defaultSep());          // :-
        tokens.add(lit("value"));          // value
        tokens.add(rightCurly());          // }

        Parser p = new Parser(tokens);
        p.parse(); // should throw ScanException with message EXPECTING_DATA_AFTER_LEFT_ACCOLADE
    }

    @Test(expected = ScanException.class)
    public void parse_variableMissingClosingBrace_throwsScanException() throws Exception {
        // token sequence: ${ name :- default   (no '}')
        List<Token> tokens = new ArrayList<>();
        tokens.add(start());               // ${
        tokens.add(lit("name"));           // name
        tokens.add(defaultSep());          // :-
        tokens.add(lit("default"));       // default
        // missing right curly

        Parser p = new Parser(tokens);
        p.parse(); // expect ScanException("Expecting }")
    }

    @Test(expected = IllegalArgumentException.class)
    public void parse_variablePrematureEnd_throwsIllegalArgumentException() throws Exception {
        // token sequence: ${   (nothing else)
        List<Token> tokens = new ArrayList<>();
        tokens.add(start());               // ${
        // end of list – parser will eventually call expectNotNull with null

        Parser p = new Parser(tokens);
        p.parse(); // expect IllegalArgumentException from expectNotNull
    }

    /* ---------------------------------------------------------------------- */
    /* 3. Additional sanity checks (constant visibility, etc.)                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void constant_EXPECTING_DATA_AFTER_LEFT_ACCOLADE_isPublic() {
        // The constant is declared as public static final in the source.
        assertNotNull(Parser.EXPECTING_DATA_AFTER_LEFT_ACCOLADE);
    }
}
