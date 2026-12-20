package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ParserTest {

    /* --------------------------------------------------------------
     *  Helper methods to inspect the internal state of Node instances
     * -------------------------------------------------------------- */
    private static Node.Type getNodeType(Node node) throws Exception {
        Field f = Node.class.getDeclaredField("type");
        f.setAccessible(true);
        return (Node.Type) f.get(node);
    }

    private static Object getNodePayload(Node node) throws Exception {
        Field f = Node.class.getDeclaredField("payload");
        f.setAccessible(true);
        return f.get(node);
    }

    private static Object getNodeDefaultPart(Node node) throws Exception {
        Field f = Node.class.getDeclaredField("defaultPart");
        f.setAccessible(true);
        return f.get(node);
    }

    private static Node getNodeNext(Node node) throws Exception {
        Field f = Node.class.getDeclaredField("next");
        f.setAccessible(true);
        return (Node) f.get(node);
    }

    /* --------------------------------------------------------------
     *  1. parse() – null / empty token list
     * -------------------------------------------------------------- */
    @Test
    public void testParse_NullOrEmptyTokenList_ReturnsNull() throws Exception {
        Parser parserWithNull = new Parser(null);
        assertNull("parse() should return null when token list is null", parserWithNull.parse());

        Parser parserWithEmpty = new Parser(new ArrayList<>());
        assertNull("parse() should return null when token list is empty", parserWithEmpty.parse());
    }

    /* --------------------------------------------------------------
     *  2. parse() – single literal token
     * -------------------------------------------------------------- */
    @Test
    public void testParse_SingleLiteral() throws Exception {
        List<Token> tokens = new ArrayList<>();
        tokens.add(new Token(Token.Type.LITERAL, "hello"));
        Parser parser = new Parser(tokens);

        Node result = parser.parse();

        assertNotNull(result);
        assertEquals(Node.Type.LITERAL, getNodeType(result));
        assertEquals("hello", getNodePayload(result));
        assertNull(getNodeNext(result));
    }

    /* --------------------------------------------------------------
     *  3. parse() – variable without default (e.g. ${var})
     * -------------------------------------------------------------- */
    @Test
    public void testParse_VariableWithoutDefault() throws Exception {
        List<Token> tokens = new ArrayList<>();
        tokens.add(new Token(Token.Type.START, null));          // '${'
        tokens.add(new Token(Token.Type.LITERAL, "myVar"));    // var name
        tokens.add(new Token(Token.Type.CURLY_RIGHT, null));   // '}'

        Parser parser = new Parser(tokens);
        Node result = parser.parse();

        // top node must be a VARIABLE node
        assertNotNull(result);
        assertEquals(Node.Type.VARIABLE, getNodeType(result));

        // payload of VARIABLE node is the inner expression (a literal node "myVar")
        Node inner = (Node) getNodePayload(result);
        assertNotNull(inner);
        assertEquals(Node.Type.LITERAL, getNodeType(inner));
        assertEquals("myVar", getNodePayload(inner));

        // no default part
        assertNull(getNodeDefaultPart(result));
    }

    /* --------------------------------------------------------------
     *  4. parse() – variable with default (e.g. ${var:-def})
     * -------------------------------------------------------------- */
    @Test
    public void testParse_VariableWithDefault() throws Exception {
        List<Token> tokens = new ArrayList<>();
        tokens.add(new Token(Token.Type.START, null));          // '${'
        tokens.add(new Token(Token.Type.LITERAL, "var"));      // var name
        tokens.add(new Token(Token.Type.DEFAULT, null));       // ':-'
        tokens.add(new Token(Token.Type.LITERAL, "defaultVal")); // default value
        tokens.add(new Token(Token.Type.CURLY_RIGHT, null));   // '}'

        Parser parser = new Parser(tokens);
        Node result = parser.parse();

        // VARIABLE node
        assertNotNull(result);
        assertEquals(Node.Type.VARIABLE, getNodeType(result));

        // payload = inner expression (literal "var")
        Node varNameNode = (Node) getNodePayload(result);
        assertNotNull(varNameNode);
        assertEquals(Node.Type.LITERAL, getNodeType(varNameNode));
        assertEquals("var", getNodePayload(varNameNode));

        // defaultPart must be a literal node with payload "defaultVal"
        Node defaultNode = (Node) getNodeDefaultPart(result);
        assertNotNull(defaultNode);
        assertEquals(Node.Type.LITERAL, getNodeType(defaultNode));
        assertEquals("defaultVal", getNodePayload(defaultNode));
    }

    /* --------------------------------------------------------------
     *  5. parse() – curly braces with default separator (e.g. {a:-b})
     * -------------------------------------------------------------- */
    @Test
    public void testParse_CurlyWithDefaultSeparator() throws Exception {
        List<Token> tokens = new ArrayList<>();
        tokens.add(new Token(Token.Type.CURLY_LEFT, null));    // '{'
        tokens.add(new Token(Token.Type.LITERAL, "a"));        // left side
        tokens.add(new Token(Token.Type.DEFAULT, null));       // ':-'
        tokens.add(new Token(Token.Type.LITERAL, "b"));        // right side
        tokens.add(new Token(Token.Type.CURLY_RIGHT, null));   // '}'

        Parser parser = new Parser(tokens);
        Node result = parser.parse();

        // The outermost node is a LITERAL node representing the left accolade '{'
        assertNotNull(result);
        assertEquals(Node.Type.LITERAL, getNodeType(result));
        assertEquals(CoreConstants.LEFT_ACCOLADE, getNodePayload(result));

        // The chain should be: '{' -> innerNode (which is the result of C()) -> '}'
        Node innerNode = getNodeNext(result);
        assertNotNull(innerNode);
        // innerNode is the node returned from C(), which should be the left side literal 'a'
        assertEquals(Node.Type.LITERAL, getNodeType(innerNode));
        assertEquals("a", getNodePayload(innerNode));

        // After 'a' we expect the default separator literal ":-"
        Node sepNode = getNodeNext(innerNode);
        assertNotNull(sepNode);
        assertEquals(Node.Type.LITERAL, getNodeType(sepNode));
        assertEquals(CoreConstants.DEFAULT_VALUE_SEPARATOR, getNodePayload(sepNode));

        // Then the right side literal 'b'
        Node rightNode = getNodeNext(sepNode);
        assertNotNull(rightNode);
        assertEquals(Node.Type.LITERAL, getNodeType(rightNode));
        assertEquals("b", getNodePayload(rightNode));

        // Finally the right accolade '}'
        Node rightAccolade = getNodeNext(rightNode);
        assertNotNull(rightAccolade);
        assertEquals(Node.Type.LITERAL, getNodeType(rightAccolade));
        assertEquals(CoreConstants.RIGHT_ACCOLADE, getNodePayload(rightAccolade));
        assertNull(getNodeNext(rightAccolade));
    }

    /* --------------------------------------------------------------
     *  6. expectCurlyRight() – throws ScanException on wrong token
     * -------------------------------------------------------------- */
    @Test(expected = ScanException.class)
    public void testExpectCurlyRight_WrongToken_ThrowsScanException() throws Exception {
        Parser parser = new Parser(new ArrayList<>());
        // Directly invoke the private method via reflection
        Token wrongToken = new Token(Token.Type.LITERAL, "x");
        java.lang.reflect.Method m = Parser.class.getDeclaredMethod("expectCurlyRight", Token.class);
        m.setAccessible(true);
        m.invoke(parser, wrongToken);
    }

    /* --------------------------------------------------------------
     *  7. expectNotNull() – throws IllegalArgumentException when token is null
     * -------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testExpectNotNull_NullToken_ThrowsIllegalArgumentException() throws Exception {
        Parser parser = new Parser(new ArrayList<>());
        java.lang.reflect.Method m = Parser.class.getDeclaredMethod("expectNotNull", Token.class, String.class);
        m.setAccessible(true);
        m.invoke(parser, null, "}");
    }

    /* --------------------------------------------------------------
     *  8. isDefaultToken() – true for DEFAULT, false otherwise
     * -------------------------------------------------------------- */
    @Test
    public void testIsDefaultToken() throws Exception {
        Parser parser = new Parser(new ArrayList<>());

        java.lang.reflect.Method m = Parser.class.getDeclaredMethod("isDefaultToken", Token.class);
        m.setAccessible(true);

        Token defaultToken = new Token(Token.Type.DEFAULT, null);
        Token literalToken = new Token(Token.Type.LITERAL, "x");
        Token nullToken = null;

        assertTrue((Boolean) m.invoke(parser, defaultToken));
        assertFalse((Boolean) m.invoke(parser, literalToken));
        assertFalse((Boolean) m.invoke(parser, nullToken));
    }

    /* --------------------------------------------------------------
     *  9. advanceTokenPointer() and peekAtCurentToken()
     * -------------------------------------------------------------- */
    @Test
    public void testAdvanceAndPeek() throws Exception {
        List<Token> tokens = new ArrayList<>();
        tokens.add(new Token(Token.Type.LITERAL, "first"));
        tokens.add(new Token(Token.Type.LITERAL, "second"));
        Parser parser = new Parser(tokens);

        // peek should see first token
        java.lang.reflect.Method peekMethod = Parser.class.getDeclaredMethod("peekAtCurentToken");
        peekMethod.setAccessible(true);
        Token first = (Token) peekMethod.invoke(parser);
        assertEquals(Token.Type.LITERAL, first.type);
        assertEquals("first", first.payload);

        // advance pointer
        java.lang.reflect.Method advanceMethod = Parser.class.getDeclaredMethod("advanceTokenPointer");
        advanceMethod.setAccessible(true);
        advanceMethod.invoke(parser);

        // now peek should see second token
        Token second = (Token) peekMethod.invoke(parser);
        assertEquals(Token.Type.LITERAL, second.type);
        assertEquals("second", second.payload);
    }

    /* --------------------------------------------------------------
     *  10. Eopt() – returns null when no more tokens (end of input)
     * -------------------------------------------------------------- */
    @Test
    public void testEopt_NoMoreTokens_ReturnsNull() throws Exception {
        List<Token> tokens = new ArrayList<>();
        tokens.add(new Token(Token.Type.LITERAL, "only"));
        Parser parser = new Parser(tokens);

        // consume the literal via private method E()
        java.lang.reflect.Method eMethod = Parser.class.getDeclaredMethod("E");
        eMethod.setAccessible(true);
        Node first = (Node) eMethod.invoke(parser);
        assertNotNull(first);

        // now call Eopt()
        java.lang.reflect.Method eoptMethod = Parser.class.getDeclaredMethod("Eopt");
        eoptMethod.setAccessible(true);
        Object result = eoptMethod.invoke(parser);
        assertNull("Eopt() should return null when there are no more tokens", result);
    }
}
