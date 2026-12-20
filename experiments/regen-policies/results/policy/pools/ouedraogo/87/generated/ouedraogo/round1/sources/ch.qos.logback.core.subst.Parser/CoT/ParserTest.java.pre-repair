package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class ParserTest {

    /* ---------------------------------------------------------------------- */
    /* Helper methods to access private fields of Node (type, payload, etc.) */
    /* ---------------------------------------------------------------------- */

    private static Object getField(Object obj, String name) throws Exception {
        Field f = obj.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(obj);
    }

    private static Node.Type getNodeType(Node node) throws Exception {
        return (Node.Type) getField(node, "type");
    }

    private static Object getPayload(Node node) throws Exception {
        return getField(node, "payload");
    }

    private static Node getDefaultPart(Node node) throws Exception {
        return (Node) getField(node, "defaultPart");
    }

    private static Node getNext(Node node) throws Exception {
        return (Node) getField(node, "next");
    }

    /* ---------------------------------------------------------------------- */
    /* 1. Constructor – basic sanity check                                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void constructorShouldAcceptNonNullList() {
        List<Token> list = Collections.emptyList();
        new Parser(list); // no exception expected
    }

    /* ---------------------------------------------------------------------- */
    /* 2. parse() – null / empty list                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void parseShouldReturnNullWhenTokenListIsNull() throws Exception {
        Parser p = new Parser(null);
        assertNull(p.parse());
    }

    @Test
    public void parseShouldReturnNullWhenTokenListIsEmpty() throws Exception {
        Parser p = new Parser(Collections.emptyList());
        assertNull(p.parse());
    }

    /* ---------------------------------------------------------------------- */
    /* 3. parse() – single literal                                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void parseShouldReturnLiteralNode() throws Exception {
        Token lit = new Token(Token.Type.LITERAL, "abc");
        Parser p = new Parser(Collections.singletonList(lit));

        Node result = p.parse();

        assertNotNull(result);
        assertEquals(Node.Type.LITERAL, getNodeType(result));
        assertEquals("abc", getPayload(result));
        assertNull(getNext(result));
    }

    /* ---------------------------------------------------------------------- */
    /* 4. parse() – curly‑braced literal ({inner})                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void parseShouldHandleCurlyExpression() throws Exception {
        Token left  = new Token(Token.Type.CURLY_LEFT, null);
        Token inner = new Token(Token.Type.LITERAL, "inner");
        Token right = new Token(Token.Type.CURLY_RIGHT, null);
        Parser p = new Parser(Arrays.asList(left, inner, right));

        Node result = p.parse();

        // Expected chain: LEFT_ACCOLADE -> "inner" -> RIGHT_ACCOLADE
        Node expectedLeft = new Node(Node.Type.LITERAL, CoreConstants.LEFT_ACCOLADE);
        Node expectedInner = new Node(Node.Type.LITERAL, "inner");
        Node expectedRight = new Node(Node.Type.LITERAL, CoreConstants.RIGHT_ACCOLADE);
        expectedLeft.append(expectedInner);
        expectedLeft.append(expectedRight);

        assertEquals(expectedLeft, result);
    }

    /* ---------------------------------------------------------------------- */
    /* 5. parse() – variable with default (${var:-def})                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void parseShouldHandleVariableWithDefault() throws Exception {
        Token start   = new Token(Token.Type.START, null);          // "${"
        Token varLit  = new Token(Token.Type.LITERAL, "var");
        Token defSep  = new Token(Token.Type.DEFAULT, null);        // ":-"
        Token defLit  = new Token(Token.Type.LITERAL, "def");
        Token right   = new Token(Token.Type.CURLY_RIGHT, null);   // "}"
        Parser p = new Parser(Arrays.asList(start, varLit, defSep, defLit, right));

        Node result = p.parse();

        // Build expected VARIABLE node
        Node varNode = new Node(Node.Type.LITERAL, "var");
        Node variable = new Node(Node.Type.VARIABLE, varNode);
        Node defaultNode = new Node(Node.Type.LITERAL, "def");
        // defaultPart is a package‑private field – set via reflection
        Field defField = Node.class.getDeclaredField("defaultPart");
        defField.setAccessible(true);
        defField.set(variable, defaultNode);

        assertEquals(variable, result);
    }

    /* ---------------------------------------------------------------------- */
    /* 6. expectNotNull – IllegalArgumentException when token is null           */
    /* ---------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void expectNotNullShouldThrowWhenTokenIsNull() {
        Parser p = new Parser(Collections.emptyList());
        p.expectNotNull(null, "something");
    }

    /* ---------------------------------------------------------------------- */
    /* 7. expectCurlyRight – IllegalArgumentException when token is null        */
    /* ---------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void expectCurlyRightShouldThrowWhenTokenIsNull() throws Exception {
        Parser p = new Parser(Collections.emptyList());
        p.expectCurlyRight(null);
    }

    /* ---------------------------------------------------------------------- */
    /* 8. expectCurlyRight – ScanException when token type is not CURLY_RIGHT   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void expectCurlyRightShouldThrowScanExceptionForWrongToken() {
        Parser p = new Parser(Collections.emptyList());
        Token wrong = new Token(Token.Type.LITERAL, "x");
        try {
            p.expectCurlyRight(wrong);
            fail("Expected ScanException");
        } catch (ScanException e) {
            assertEquals("Expecting }", e.getMessage());
        }
    }

    /* ---------------------------------------------------------------------- */
    /* 9. advanceTokenPointer – pointer increment (checked via reflection)      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void advanceTokenPointerShouldIncreasePointer() throws Exception {
        Parser p = new Parser(Collections.emptyList());

        // access private field 'pointer'
        Field ptrField = Parser.class.getDeclaredField("pointer");
        ptrField.setAccessible(true);
        int before = (int) ptrField.get(p);

        p.advanceTokenPointer();

        int after = (int) ptrField.get(p);
        assertEquals(before + 1, after);
    }

    /* ---------------------------------------------------------------------- */
    /* 10. parse – missing closing brace → ScanException                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void parseShouldThrowWhenCurlyBraceNotClosed() {
        Token left  = new Token(Token.Type.CURLY_LEFT, null);
        Token inner = new Token(Token.Type.LITERAL, "inner");
        Parser p = new Parser(Arrays.asList(left, inner)); // no right brace

        try {
            p.parse();
            fail("Expected ScanException for missing '}'");
        } catch (ScanException e) {
            assertEquals("Expecting }", e.getMessage());
        }
    }

    /* ---------------------------------------------------------------------- */
    /* 11. parse – default token right after left curly → specific ScanException */
    /* ---------------------------------------------------------------------- */

    @Test
    public void parseShouldThrowWhenDefaultImmediatelyAfterLeftCurly() {
        Token left   = new Token(Token.Type.CURLY_LEFT, null);
        Token defSep = new Token(Token.Type.DEFAULT, null); // ":-"
        Token defLit = new Token(Token.Type.LITERAL, "def");
        Token right  = new Token(Token.Type.CURLY_RIGHT, null);
        Parser p = new Parser(Arrays.asList(left, defSep, defLit, right));

        try {
            p.parse();
            fail("Expected ScanException for missing data after left accolade");
        } catch (ScanException e) {
            assertEquals(Parser.EXPECTING_DATA_AFTER_LEFT_ACCOLADE, e.getMessage());
        }
    }

    /* ---------------------------------------------------------------------- */
    /* 12. isDefaultToken – null argument should return false (package‑private) */
    /* ---------------------------------------------------------------------- */

    @Test
    public void isDefaultTokenShouldReturnFalseForNull() throws Exception {
        Parser p = new Parser(Collections.emptyList());
        // isDefaultToken is package‑private, we can invoke it directly
        boolean result = p.isDefaultToken(null);
        assertFalse(result);
    }
}
