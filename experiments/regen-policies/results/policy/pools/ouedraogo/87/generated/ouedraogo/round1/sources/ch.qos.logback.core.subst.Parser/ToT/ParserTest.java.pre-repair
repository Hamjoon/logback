package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ParserTest {

    /* -----------------------------------------------------------------------
     * Helper methods to create tokens – the public Token API only exposes the
     * constructor and a few static constants.  The concrete enum values are
     * not part of the public API, but the source of Logback defines the
     * following names (they are used by the parser implementation):
     *
     *   LITERAL, START, CURLY_LEFT, CURLY_RIGHT, DEFAULT
     *
     * The tests build tokens directly with the constructor, which is allowed
     * by the specification.
     * ----------------------------------------------------------------------- */

    private Token lit(String payload) {
        return new Token(Token.Type.LITERAL, payload);
    }

    private Token start() {
        return new Token(Token.Type.START, null);
    }

    private Token curlyLeft() {
        return new Token(Token.Type.CURLY_LEFT, null);
    }

    private Token curlyRight() {
        return new Token(Token.Type.CURLY_RIGHT, null);
    }

    private Token defaultSep() {
        return new Token(Token.Type.DEFAULT, null);
    }

    /* -----------------------------------------------------------------------
     * 1. parse() – empty / null token list returns null
     * ----------------------------------------------------------------------- */
    @Test
    public void parse_ShouldReturnNull_WhenTokenListIsEmpty() throws ScanException {
        Parser parser = new Parser(new ArrayList<>());
        assertNull("parse() must return null for an empty token list", parser.parse());
    }

    @Test
    public void parse_ShouldReturnNull_WhenTokenListIsNull() throws ScanException {
        Parser parser = new Parser(null);
        assertNull("parse() must return null for a null token list", parser.parse());
    }

    /* -----------------------------------------------------------------------
     * 2. parse() – simple literal (E -> T -> LITERAL)
     * ----------------------------------------------------------------------- */
    @Test
    public void parse_ShouldParseSingleLiteral() throws ScanException {
        List<Token> tokens = new ArrayList<>();
        tokens.add(lit("hello"));
        Parser parser = new Parser(tokens);

        Node result = parser.parse();

        // Expected: a single LITERAL node with payload "hello"
        Node expected = new Node(Node.Type.LITERAL, "hello");
        assertEquals("Parser should produce a literal node matching the input", expected, result);
    }

    /* -----------------------------------------------------------------------
     * 3. parse() – variable without default:  ${foo}
     *    Token sequence: START, LITERAL("foo"), CURLY_RIGHT
     * ----------------------------------------------------------------------- */
    @Test
    public void parse_ShouldParseVariableWithoutDefault() throws ScanException {
        List<Token> tokens = new ArrayList<>();
        tokens.add(start());          // '${'
        tokens.add(lit("foo"));       // variable name
        tokens.add(curlyRight());     // '}'

        Parser parser = new Parser(tokens);
        Node result = parser.parse();

        // Build expected structure:
        //   VARIABLE node whose payload is a LITERAL node ("foo")
        Node innerLiteral = new Node(Node.Type.LITERAL, "foo");
        Node expected = new Node(Node.Type.VARIABLE, innerLiteral);
        assertEquals("Variable without default should be parsed correctly", expected, result);
    }

    /* -----------------------------------------------------------------------
     * 4. parse() – variable with default: ${foo:-bar}
     *    Token sequence: START, LITERAL("foo"), DEFAULT, LITERAL("bar"), CURLY_RIGHT
     * ----------------------------------------------------------------------- */
    @Test
    public void parse_ShouldParseVariableWithDefault() throws ScanException {
        List<Token> tokens = new ArrayList<>();
        tokens.add(start());          // '${'
        tokens.add(lit("foo"));       // variable name
        tokens.add(defaultSep());     // ':-'
        tokens.add(lit("bar"));       // default value
        tokens.add(curlyRight());     // '}'

        Parser parser = new Parser(tokens);
        Node result = parser.parse();

        // Expected tree:
        // VARIABLE
        //   payload -> LITERAL("foo")
        //   defaultPart -> LITERAL("bar")
        Node varName = new Node(Node.Type.LITERAL, "foo");
        Node defaultVal = new Node(Node.Type.LITERAL, "bar");
        Node expected = new Node(Node.Type.VARIABLE, varName, defaultVal);
        assertEquals("Variable with default must contain both payload and default part", expected, result);
    }

    /* -----------------------------------------------------------------------
     * 5. parse() – variable with empty default (i.e. ${foo:-})
     *    The parser creates an empty string node as default part.
     * ----------------------------------------------------------------------- */
    @Test
    public void parse_ShouldCreateEmptyDefaultWhenDefaultIsMissing() throws ScanException {
        List<Token> tokens = new ArrayList<>();
        tokens.add(start());
        tokens.add(lit("foo"));
        tokens.add(defaultSep());   // ':-' but nothing after it
        tokens.add(curlyRight());

        Parser parser = new Parser(tokens);
        Node result = parser.parse();

        Node varName = new Node(Node.Type.LITERAL, "foo");
        Node emptyDefault = new Node(Node.Type.LITERAL, CoreConstants.EMPTY_STRING);
        Node expected = new Node(Node.Type.VARIABLE, varName, emptyDefault);
        assertEquals("Missing default after ':-' must be interpreted as empty string", expected, result);
    }

    /* -----------------------------------------------------------------------
     * 6. parse() – curly braces with literal content: {abc}
     *    Token sequence: CURLY_LEFT, LITERAL("abc"), CURLY_RIGHT
     * ----------------------------------------------------------------------- */
    @Test
    public void parse_ShouldParseCurlyLiteral() throws ScanException {
        List<Token> tokens = new ArrayList<>();
        tokens.add(curlyLeft());
        tokens.add(lit("abc"));
        tokens.add(curlyRight());

        Parser parser = new Parser(tokens);
        Node result = parser.parse();

        // Expected: a LITERAL node for '{', then inner literal, then '}'
        Node left = new Node(Node.Type.LITERAL, CoreConstants.LEFT_ACCOLADE);
        Node inner = new Node(Node.Type.LITERAL, "abc");
        Node right = new Node(Node.Type.LITERAL, CoreConstants.RIGHT_ACCOLADE);
        left.append(inner);
        left.append(right);

        assertEquals("Curly literal must be wrapped with left/right accolade literals", left, result);
    }

    /* -----------------------------------------------------------------------
     * 7. C() – default separator inside curly braces: {foo:-bar}
     *    Token sequence: CURLY_LEFT, LITERAL("foo"), DEFAULT, LITERAL("bar"), CURLY_RIGHT
     * ----------------------------------------------------------------------- */
    @Test
    public void parse_ShouldHandleDefaultInsideCurlyBraces() throws ScanException {
        List<Token> tokens = new ArrayList<>();
        tokens.add(curlyLeft());          // '{'
        tokens.add(lit("foo"));           // first part
        tokens.add(defaultSep());         // ':-'
        tokens.add(lit("bar"));           // second part
        tokens.add(curlyRight());         // '}'

        Parser parser = new Parser(tokens);
        Node result = parser.parse();

        // Expected tree:
        //   LITERAL("{")
        //     -> LITERAL("foo")
        //        -> LITERAL(":-")
        //        -> LITERAL("bar")
        //   -> LITERAL("}")
        Node left = new Node(Node.Type.LITERAL, CoreConstants.LEFT_ACCOLADE);
        Node foo = new Node(Node.Type.LITERAL, "foo");
        Node sep = new Node(Node.Type.LITERAL, CoreConstants.DEFAULT_VALUE_SEPARATOR);
        Node bar = new Node(Node.Type.LITERAL, "bar");
        foo.append(sep);
        foo.append(bar);
        left.append(foo);
        left.append(new Node(Node.Type.LITERAL, CoreConstants.RIGHT_ACCOLADE));

        assertEquals("Curly braces with default must produce the correct node chain", left, result);
    }

    /* -----------------------------------------------------------------------
     * 8. C() – error case: {:-foo}
     *    The parser must throw ScanException because there is no data before
     *    the default separator.
     * ----------------------------------------------------------------------- */
    @Test(expected = ScanException.class)
    public void parse_ShouldThrowWhenCurlyHasNoDataBeforeDefault() throws ScanException {
        List<Token> tokens = new ArrayList<>();
        tokens.add(curlyLeft());          // '{'
        tokens.add(defaultSep());         // ':-' immediately after '{'
        tokens.add(lit("foo"));
        tokens.add(curlyRight());

        Parser parser = new Parser(tokens);
        parser.parse();   // should raise ScanException
    }

    /* -----------------------------------------------------------------------
     * 9. Eopt() – when the next token is null it must return null (no recursion)
     * ----------------------------------------------------------------------- */
    @Test
    public void eopt_ShouldReturnNull_WhenNoMoreTokens() throws ScanException {
        List<Token> tokens = new ArrayList<>();
        // token list ends after a literal; we stop the parser after the literal.
        tokens.add(lit("x"));
        Parser parser = new Parser(tokens);

        // Consume the literal manually via private method through reflection
        // (allowed because we are testing internal behaviour).
        parser.E(); // parses the literal and leaves pointer at end

        // Now call the private Eopt() via reflection
        try {
            java.lang.reflect.Method m = Parser.class.getDeclaredMethod("Eopt");
            m.setAccessible(true);
            Object result = m.invoke(parser);
            assertNull("Eopt should return null when there is no next token", result);
        } catch (Exception e) {
            fail("Reflection call to Eopt failed: " + e);
        }
    }

    /* -----------------------------------------------------------------------
     * 10. isDefaultToken() – true only for DEFAULT token
     * ----------------------------------------------------------------------- */
    @Test
    public void isDefaultToken_ShouldIdentifyDefaultToken() throws Exception {
        Parser parser = new Parser(null); // token list not needed for this test

        java.lang.reflect.Method m = Parser.class.getDeclaredMethod("isDefaultToken", Token.class);
        m.setAccessible(true);

        assertTrue("DEFAULT token must be recognised", (Boolean) m.invoke(parser, defaultSep()));
        assertFalse("LITERAL token must NOT be recognised as default", (Boolean) m.invoke(parser, lit("x")));
        assertFalse("null must NOT be recognised as default", (Boolean) m.invoke(parser, (Object) null));
    }

    /* -----------------------------------------------------------------------
     * 11. expectCurlyRight() – throws ScanException when token is not CURLY_RIGHT
     * ----------------------------------------------------------------------- */
    @Test(expected = ScanException.class)
    public void expectCurlyRight_ShouldThrowWhenTokenIsNotRightBrace() throws Exception {
        Parser parser = new Parser(null);
        java.lang.reflect.Method m = Parser.class.getDeclaredMethod("expectCurlyRight", Token.class);
        m.setAccessible(true);
        // Pass a LITERAL token – not a right brace
        m.invoke(parser, lit("oops"));
    }

    /* -----------------------------------------------------------------------
     * 12. expectCurlyRight() – passes silently for a correct token
     * ----------------------------------------------------------------------- */
    @Test
    public void expectCurlyRight_ShouldAcceptRightBrace() throws Exception {
        Parser parser = new Parser(null);
        java.lang.reflect.Method m = Parser.class.getDeclaredMethod("expectCurlyRight", Token.class);
        m.setAccessible(true);
        // Should not throw
        try {
            m.invoke(parser, curlyRight());
        } catch (Exception e) {
            fail("expectCurlyRight threw an unexpected exception: " + e);
        }
    }

    /* -----------------------------------------------------------------------
     * 13. Full chain test – combination of literals, variables, defaults,
     *     and curly braces to ensure the parser walks the whole token list
     * ----------------------------------------------------------------------- */
    @Test
    public void parse_ShouldHandleComplexExpression() throws ScanException {
        // Expression:  hello${name:-World}{sep:-:}!
        // Token breakdown:
        // LITERAL "hello"
        // START "${"
        // LITERAL "name"
        // DEFAULT ":-"
        // LITERAL "World"
        // CURLY_RIGHT "}"
        // CURLY_LEFT "{"
        // LITERAL "sep"
        // DEFAULT ":-"
        // LITERAL ":"
        // CURLY_RIGHT "}"
        // LITERAL "!"

        List<Token> tokens = new ArrayList<>();
        tokens.add(lit("hello"));
        tokens.add(start());
        tokens.add(lit("name"));
        tokens.add(defaultSep());
        tokens.add(lit("World"));
        tokens.add(curlyRight());

        tokens.add(curlyLeft());
        tokens.add(lit("sep"));
        tokens.add(defaultSep());
        tokens.add(lit(":"));
        tokens.add(curlyRight());

        tokens.add(lit("!"));

        Parser parser = new Parser(tokens);
        Node result = parser.parse();

        // Build expected node chain manually
        Node hello = new Node(Node.Type.LITERAL, "hello");

        // ${name:-World}
        Node nameLit = new Node(Node.Type.LITERAL, "name");
        Node var = new Node(Node.Type.VARIABLE, nameLit,
                new Node(Node.Type.LITERAL, "World"));

        // {sep:-:}
        Node leftBrace = new Node(Node.Type.LITERAL, CoreConstants.LEFT_ACCOLADE);
        Node sepLit = new Node(Node.Type.LITERAL, "sep");
        Node defSep = new Node(Node.Type.LITERAL, CoreConstants.DEFAULT_VALUE_SEPARATOR);
        Node colonLit = new Node(Node.Type.LITERAL, ":");
        sepLit.append(defSep);
        sepLit.append(colonLit);
        leftBrace.append(sepLit);
        leftBrace.append(new Node(Node.Type.LITERAL, CoreConstants.RIGHT_ACCOLADE));

        Node excl = new Node(Node.Type.LITERAL, "!");

        // Chain them together
        hello.append(var);
        hello.append(leftBrace);
        hello.append(excl);

        assertEquals("Complex expression must be parsed into the correct node chain", hello, result);
    }
}
