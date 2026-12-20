package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link Parser}.
 *
 * The suite contains one test per public / package‑private method of {@link Parser},
 * exercising normal behaviour, edge cases and the error paths defined in the source.
 *
 * <p>All objects are created directly via their public constructors – no mocking
 * frameworks are used, as required by the task description.</p>
 */
public class ParserTest {

    /* --------------------------------------------------------------------- */
    /* Helper utilities                                                    */
    /* --------------------------------------------------------------------- */

    /** Shortcut for creating a token list. */
    private List<Token> tokens(Token... ts) {
        return new ArrayList<>(Arrays.asList(ts));
    }

    /** Creates a literal token. */
    private Token lit(String text) {
        return new Token(Token.Type.LITERAL, text);
    }

    /** Shortcut for the default separator token (":-"). */
    private Token def() {
        return Token.DEFAULT_SEP_TOKEN;
    }

    /** Shortcut for the start token ("${"). */
    private Token start() {
        return Token.START_TOKEN;
    }

    /** Shortcut for the left curly token ("{"). */
    private Token leftCurly() {
        return Token.CURLY_LEFT_TOKEN;
    }

    /** Shortcut for the right curly token ("}"). */
    private Token rightCurly() {
        return Token.CURLY_RIGHT_TOKEN;
    }

    /* --------------------------------------------------------------------- */
    /* parse()                                                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void parse_nullOrEmpty_returnsNull() throws Exception {
        assertNull(new Parser(null).parse());
        assertNull(new Parser(Collections.emptyList()).parse());
    }

    @Test
    public void parse_simpleLiteral_returnsLiteralNode() throws Exception {
        List<Token> list = tokens(lit("hello"));
        Parser parser = new Parser(list);
        Node result = parser.parse();

        Node expected = new Node(Node.Type.LITERAL, "hello");
        assertEquals("Parser should return a literal node for a single literal token", expected, result);
    }

    @Test
    public void parse_variableWithDefault_returnsVariableNodeWithDefault() throws Exception {
        // Represents the string "${name:-default}"
        List<Token> list = tokens(
                start(),
                lit("name"),
                def(),
                lit("default"),
                rightCurly()
        );
        Parser parser = new Parser(list);
        Node result = parser.parse();

        // Expected structure:
        // VARIABLE
        //   └─ LITERAL("name")
        //       defaultPart → LITERAL("default")
        Node nameNode = new Node(Node.Type.LITERAL, "name");
        Node defaultNode = new Node(Node.Type.LITERAL, "default");
        Node variable = new Node(Node.Type.VARIABLE, nameNode);
        variable.defaultPart = defaultNode;

        assertEquals("Variable with default should be parsed correctly", variable, result);
    }

    @Test
    public void parse_variableWithoutDefault_returnsVariableNodeWithEmptyDefault() throws Exception {
        // Represents the string "${foo}"
        List<Token> list = tokens(
                start(),
                lit("foo"),
                rightCurly()
        );
        Parser parser = new Parser(list);
        Node result = parser.parse();

        Node fooNode = new Node(Node.Type.LITERAL, "foo");
        Node variable = new Node(Node.Type.VARIABLE, fooNode);
        // defaultPart should be an EMPTY_STRING literal
        variable.defaultPart = new Node(Node.Type.LITERAL, CoreConstants.EMPTY_STRING);

        assertEquals("Variable without default must contain EMPTY_STRING as defaultPart", variable, result);
    }

    @Test
    public void parse_curlyWithDefaultSeparator_returnsCurlyNodeChain() throws Exception {
        // Represents the string "{a:-b}"
        List<Token> list = tokens(
                leftCurly(),
                lit("a"),
                def(),
                lit("b"),
                rightCurly()
        );
        Parser parser = new Parser(list);
        Node result = parser.parse();

        // Expected chain:
        // LITERAL("{")
        //   └─ LITERAL("a")
        //          └─ LITERAL(":-")
        //                └─ LITERAL("b")
        //                     └─ LITERAL("}")
        Node left = new Node(Node.Type.LITERAL, CoreConstants.LEFT_ACCOLADE);
        Node a = new Node(Node.Type.LITERAL, "a");
        Node sep = new Node(Node.Type.LITERAL, CoreConstants.DEFAULT_VALUE_SEPARATOR);
        Node b = new Node(Node.Type.LITERAL, "b");
        Node right = new Node(Node.Type.LITERAL, CoreConstants.RIGHT_ACCOLADE);

        left.append(a);
        a.append(sep);
        sep.append(b);
        b.append(right);

        assertEquals("Curly expression with default separator should be parsed correctly", left, result);
    }

    @Test
    public void parse_curlyMissingDataBeforeSeparator_throwsScanException() {
        // Represents the string "{:-b}"
        List<Token> list = tokens(
                leftCurly(),
                def(),
                lit("b"),
                rightCurly()
        );
        Parser parser = new Parser(list);
        try {
            parser.parse();
            fail("Expected ScanException because there is no literal before ':-' inside braces");
        } catch (ScanException e) {
            assertEquals(Parser.EXPECTING_DATA_AFTER_LEFT_ACCOLADE, e.getMessage());
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    /* --------------------------------------------------------------------- */
    /* E() – exercised indirectly by parse() tests, but a dedicated sanity */
    /* check is added to guarantee the recursion termination.               */
    /* --------------------------------------------------------------------- */

    @Test
    public void e_singleLiteral_returnsLiteralNode() throws Exception {
        Parser parser = new Parser(tokens(lit("x")));
        // invoke the private method via reflection
        Node node = (Node) java.lang.reflect.Method.class
                .cast(Parser.class.getDeclaredMethod("E"))
                .invoke(parser);
        assertEquals(new Node(Node.Type.LITERAL, "x"), node);
    }

    /* --------------------------------------------------------------------- */
    /* Eopt() – test both branches (null and recursive call)                */
    /* --------------------------------------------------------------------- */

    @Test
    public void eopt_whenNoMoreTokens_returnsNull() throws Exception {
        Parser parser = new Parser(Collections.emptyList());
        java.lang.reflect.Method m = Parser.class.getDeclaredMethod("Eopt");
        m.setAccessible(true);
        Object result = m.invoke(parser);
        assertNull(result);
    }

    @Test
    public void eopt_whenTokensRemain_delegatesToE() throws Exception {
        Parser parser = new Parser(tokens(lit("y")));
        java.lang.reflect.Method m = Parser.class.getDeclaredMethod("Eopt");
        m.setAccessible(true);
        Object result = m.invoke(parser);
        assertEquals(new Node(Node.Type.LITERAL, "y"), result);
    }

    /* --------------------------------------------------------------------- */
    /* T() – three distinct branches                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void t_literalBranch_returnsLiteralNode() throws Exception {
        Parser parser = new Parser(tokens(lit("z")));
        java.lang.reflect.Method m = Parser.class.getDeclaredMethod("T");
        m.setAccessible(true);
        Node node = (Node) m.invoke(parser);
        assertEquals(new Node(Node.Type.LITERAL, "z"), node);
    }

    @Test
    public void t_curlyBranch_parsesInnerCAndWrapsWithBraces() throws Exception {
        // "{a}"
        List<Token> list = tokens(
                leftCurly(),
                lit("a"),
                rightCurly()
        );
        Parser parser = new Parser(list);
        java.lang.reflect.Method m = Parser.class.getDeclaredMethod("T");
        m.setAccessible(true);
        Node result = (Node) m.invoke(parser);

        Node left = new Node(Node.Type.LITERAL, CoreConstants.LEFT_ACCOLADE);
        Node a = new Node(Node.Type.LITERAL, "a");
        Node right = new Node(Node.Type.LITERAL, CoreConstants.RIGHT_ACCOLADE);
        left.append(a);
        a.append(right);

        assertEquals(left, result);
    }

    @Test
    public void t_startBranch_parsesVariable() throws Exception {
        // "${v}"
        List<Token> list = tokens(
                start(),
                lit("v"),
                rightCurly()
        );
        Parser parser = new Parser(list);
        java.lang.reflect.Method m = Parser.class.getDeclaredMethod("T");
        m.setAccessible(true);
        Node result = (Node) m.invoke(parser);

        Node vLit = new Node(Node.Type.LITERAL, "v");
        Node variable = new Node(Node.Type.VARIABLE, vLit);
        variable.defaultPart = new Node(Node.Type.LITERAL, CoreConstants.EMPTY_STRING);

        assertEquals(variable, result);
    }

    @Test
    public void t_unrecognisedToken_returnsNull() throws Exception {
        // Token type that is not LITERAL, CURLY_LEFT or START
        Token unknown = new Token(Token.Type.DEFAULT, "??"); // using DEFAULT as a stand‑in for an unknown branch
        Parser parser = new Parser(tokens(unknown));
        java.lang.reflect.Method m = Parser.class.getDeclaredMethod("T");
        m.setAccessible(true);
        Object result = m.invoke(parser);
        assertNull(result);
    }

    /* --------------------------------------------------------------------- */
    /* V() – variable parsing with and without default part                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void v_withDefaultSeparator_parsesVariableWithDefault() throws Exception {
        // Inside a variable: "name:-def"
        List<Token> list = tokens(
                lit("name"),
                def(),
                lit("def")
        );
        Parser parser = new Parser(list);
        java.lang.reflect.Method m = Parser.class.getDeclaredMethod("V");
        m.setAccessible(true);
        Node result = (Node) m.invoke(parser);

        Node nameLit = new Node(Node.Type.LITERAL, "name");
        Node defLit = new Node(Node.Type.LITERAL, "def");
        Node variable = new Node(Node.Type.VARIABLE, nameLit);
        variable.defaultPart = defLit;

        assertEquals(variable, result);
    }

    @Test
    public void v_withoutDefaultSeparator_parsesVariableWithEmptyDefault() throws Exception {
        List<Token> list = tokens(lit("only"));
        Parser parser = new Parser(list);
        java.lang.reflect.Method m = Parser.class.getDeclaredMethod("V");
        m.setAccessible(true);
        Node result = (Node) m.invoke(parser);

        Node onlyLit = new Node(Node.Type.LITERAL, "only");
        Node variable = new Node(Node.Type.VARIABLE, onlyLit);
        variable.defaultPart = new Node(Node.Type.LITERAL, CoreConstants.EMPTY_STRING);

        assertEquals(variable, result);
    }

    /* --------------------------------------------------------------------- */
    /* C() – default separator handling inside curly braces                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void c_withDefaultSeparator_buildsCorrectChain() throws Exception {
        // Inside braces: "x:-y"
        List<Token> list = tokens(
                lit("x"),
                def(),
                lit("y")
        );
        Parser parser = new Parser(list);
        java.lang.reflect.Method m = Parser.class.getDeclaredMethod("C");
        m.setAccessible(true);
        Node result = (Node) m.invoke(parser);

        Node x = new Node(Node.Type.LITERAL, "x");
        Node sep = new Node(Node.Type.LITERAL, CoreConstants.DEFAULT_VALUE_SEPARATOR);
        Node y = new Node(Node.Type.LITERAL, "y");

        x.append(sep);
        sep.append(y);

        assertEquals(x, result);
    }

    @Test
    public void c_withoutDefaultSeparator_returnsFirstExpressionUnchanged() throws Exception {
        List<Token> list = tokens(lit("plain"));
        Parser parser = new Parser(list);
        java.lang.reflect.Method m = Parser.class.getDeclaredMethod("C");
        m.setAccessible(true);
        Node result = (Node) m.invoke(parser);

        Node expected = new Node(Node.Type.LITERAL, "plain");
        assertEquals(expected, result);
    }

    /* --------------------------------------------------------------------- */
    /* isDefaultToken() – true / false cases                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void isDefaultToken_trueForDefault() throws Exception {
        Parser parser = new Parser(Collections.emptyList());
        java.lang.reflect.Method m = Parser.class.getDeclaredMethod("isDefaultToken", Token.class);
        m.setAccessible(true);
        boolean result = (boolean) m.invoke(parser, def());
        assertTrue(result);
    }

    @Test
    public void isDefaultToken_falseForOtherTokens() throws Exception {
        Parser parser = new Parser(Collections.emptyList());
        java.lang.reflect.Method m = Parser.class.getDeclaredMethod("isDefaultToken", Token.class);
        m.setAccessible(true);
        boolean result = (boolean) m.invoke(parser, lit("abc"));
        assertFalse(result);
    }

    /* --------------------------------------------------------------------- */
    /* advanceTokenPointer() – pointer movement verification               */
    /* --------------------------------------------------------------------- */

    @Test
    public void advanceTokenPointer_movesPointerForward() throws Exception {
        List<Token> list = tokens(lit("a"), lit("b"));
        Parser parser = new Parser(list);

        // initial pointer should be 0
        java.lang.reflect.Field f = Parser.class.getDeclaredField("pointer");
        f.setAccessible(true);
        assertEquals(0, f.getInt(parser));

        // first advance
        parser.advanceTokenPointer();
        assertEquals(1, f.getInt(parser));

        // second advance
        parser.advanceTokenPointer();
        assertEquals(2, f.getInt(parser));
    }

    /* --------------------------------------------------------------------- */
    /* expectNotNull() – IllegalArgumentException when token is null       */
    /* --------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void expectNotNull_nullToken_throwsIllegalArgumentException() throws Exception {
        Parser parser = new Parser(Collections.emptyList());
        java.lang.reflect.Method m = Parser.class.getDeclaredMethod("expectNotNull", Token.class, String.class);
        m.setAccessible(true);
        m.invoke(parser, null, "something");
    }

    /* --------------------------------------------------------------------- */
    /* expectCurlyRight() – correct token passes, wrong token throws ScanException */
    /* --------------------------------------------------------------------- */

    @Test
    public void expectCurlyRight_correctToken_succeeds() throws Exception {
        Parser parser = new Parser(Collections.emptyList());
        java.lang.reflect.Method m = Parser.class.getDeclaredMethod("expectCurlyRight", Token.class);
        m.setAccessible(true);
        // Should not throw
        m.invoke(parser, rightCurly());
    }

    @Test(expected = ScanException.class)
    public void expectCurlyRight_wrongToken_throwsScanException() throws Exception {
        Parser parser = new Parser(Collections.emptyList());
        java.lang.reflect.Method m = Parser.class.getDeclaredMethod("expectCurlyRight", Token.class);
        m.setAccessible(true);
        m.invoke(parser, lit("notRight"));
    }

    /* --------------------------------------------------------------------- */
    /* peekAtCurentToken() – basic forward lookups                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void peekAtCurentToken_returnsCurrentOrNull() throws Exception {
        List<Token> list = tokens(lit("first"), lit("second"));
        Parser parser = new Parser(list);

        // first peek
        Token first = parser.peekAtCurentToken();
        assertEquals(lit("first"), first);

        // advance and peek again
        parser.advanceTokenPointer();
        Token second = parser.peekAtCurentToken();
        assertEquals(lit("second"), second);

        // advance past the end
        parser.advanceTokenPointer();
        Token after = parser.peekAtCurentToken();
        assertNull(after);
    }
}
