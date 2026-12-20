package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ParserTest {

    /** Helper to create a literal token */
    private Token lit(String text) {
        return new Token(Token.Type.LITERAL, text);
    }

    /** Helper to create the START token ( “${” ) */
    private Token start() {
        return new Token(Token.Type.START, "${");
    }

    /** Helper to create the CURLY_LEFT token ( “{” ) */
    private Token curlyLeft() {
        return new Token(Token.Type.CURLY_LEFT, "{");
    }

    /** Helper to create the CURLY_RIGHT token ( “}” ) */
    private Token curlyRight() {
        return new Token(Token.Type.CURLY_RIGHT, "}");
    }

    /** Helper to create the DEFAULT separator token ( “:-” ) */
    private Token defSep() {
        return new Token(Token.Type.DEFAULT, ":-");
    }

    /** Convenience method – parses the supplied token list */
    private Node parse(List<Token> tokens) throws ScanException {
        return new Parser(tokens).parse();
    }

    /** --------------------------------------------------------------------- *
     *  Basic null / empty handling
     *  --------------------------------------------------------------------- */
    @Test
    public void parse_nullList_returnsNull() throws Exception {
        assertNull(new Parser(null).parse());
    }

    @Test
    public void parse_emptyList_returnsNull() throws Exception {
        assertNull(new Parser(new ArrayList<>()).parse());
    }

    /** --------------------------------------------------------------------- *
     *  Simple literal parsing – covers T() → LITERAL path
     *  --------------------------------------------------------------------- */
    @Test
    public void parse_singleLiteral() throws Exception {
        List<Token> tokens = new ArrayList<>();
        tokens.add(lit("hello"));
        Node n = parse(tokens);
        assertNotNull(n);
        // the payload of a literal node is the literal string itself
        assertEquals("hello", n.payload);
        // there must be no next node
        assertNull(getNext(n));
    }

    /** --------------------------------------------------------------------- *
     *  Variable without default – covers V() without DEFAULT token
     *  --------------------------------------------------------------------- */
    @Test
    public void parse_variableWithoutDefault() throws Exception {
        // ${name}
        List<Token> tokens = new ArrayList<>();
        tokens.add(start());          // ${
        tokens.add(lit("name"));      // name
        tokens.add(curlyRight());     // }

        Node root = parse(tokens);
        assertNotNull(root);
        // root must be a VARIABLE node
        assertEquals(Node.Type.VARIABLE, root.type);
        // its payload is the inner expression node (a literal "name")
        Node inner = (Node) root.payload;
        assertEquals(Node.Type.LITERAL, inner.type);
        assertEquals("name", inner.payload);
        // defaultPart must be null (no default supplied)
        assertNull(root.defaultPart);
    }

    /** --------------------------------------------------------------------- *
     *  Variable with explicit default – covers V() with DEFAULT token
     *  --------------------------------------------------------------------- */
    @Test
    public void parse_variableWithDefault() throws Exception {
        // ${user:-guest}
        List<Token> tokens = new ArrayList<>();
        tokens.add(start());          // ${
        tokens.add(lit("user"));      // user
        tokens.add(defSep());         // :-
        tokens.add(lit("guest"));     // guest
        tokens.add(curlyRight());     // }

        Node root = parse(tokens);
        assertNotNull(root);
        assertEquals(Node.Type.VARIABLE, root.type);

        // inner expression (payload) should be the literal "user"
        Node inner = (Node) root.payload;
        assertEquals(Node.Type.LITERAL, inner.type);
        assertEquals("user", inner.payload);

        // default part should be a literal "guest"
        Node def = root.defaultPart;
        assertNotNull(def);
        assertEquals(Node.Type.LITERAL, def.type);
        assertEquals("guest", def.payload);
    }

    /** --------------------------------------------------------------------- *
     *  Variable with empty default – the parser substitutes CoreConstants.EMPTY_STRING
     *  --------------------------------------------------------------------- */
    @Test
    public void parse_variableWithEmptyDefault() throws Exception {
        // ${key:-}
        List<Token> tokens = new ArrayList<>();
        tokens.add(start());          // ${
        tokens.add(lit("key"));       // key
        tokens.add(defSep());         // :-
        tokens.add(curlyRight());     // }

        Node root = parse(tokens);
        assertNotNull(root);
        assertEquals(Node.Type.VARIABLE, root.type);

        Node inner = (Node) root.payload;
        assertEquals(Node.Type.LITERAL, inner.type);
        assertEquals("key", inner.payload);

        // defaultPart must be a literal containing the EMPTY_STRING constant
        Node def = root.defaultPart;
        assertNotNull(def);
        assertEquals(Node.Type.LITERAL, def.type);
        assertEquals(CoreConstants.EMPTY_STRING, def.payload);
    }

    /** --------------------------------------------------------------------- *
     *  Curly‑brace expansion – C() with a default separator inside the braces
     *  --------------------------------------------------------------------- */
    @Test
    public void parse_curlyBraceWithDefaultInside() throws Exception {
        // ${{inner:-def}}
        List<Token> tokens = new ArrayList<>();
        tokens.add(start());          // ${
        tokens.add(curlyLeft());      // {
        tokens.add(lit("inner"));     // inner
        tokens.add(defSep());         // :-
        tokens.add(lit("def"));       // def
        tokens.add(curlyRight());     // }
        tokens.add(curlyRight());     // }

        Node root = parse(tokens);
        assertNotNull(root);
        // The outermost node is a VARIABLE (because we started with START)
        assertEquals(Node.Type.VARIABLE, root.type);

        // The payload of the variable is the node returned by C()
        Node curlyNode = (Node) root.payload;
        // The curlyNode should be a chain: LEFT_ACCOLADE, inner expression, DEFAULT_VALUE_SEPARATOR, def, RIGHT_ACCOLADE
        StringBuilder sb = new StringBuilder();
        Node cur = curlyNode;
        while (cur != null) {
            sb.append(cur.payload);
            cur = getNext(cur);
        }
        String expected = CoreConstants.LEFT_ACCOLADE + "inner" + CoreConstants.DEFAULT_VALUE_SEPARATOR + "def" + CoreConstants.RIGHT_ACCOLADE;
        assertEquals(expected, sb.toString());
    }

    /** --------------------------------------------------------------------- *
     *  Missing right curly after a START token – expect ScanException
     *  --------------------------------------------------------------------- */
    @Test(expected = ScanException.class)
    public void parse_missingClosingCurlyAfterStart_throws() throws Exception {
        // ${unclosed
        List<Token> tokens = new ArrayList<>();
        tokens.add(start());      // ${
        tokens.add(lit("unclosed"));
        // No CURLY_RIGHT token
        parse(tokens);
    }

    /** --------------------------------------------------------------------- *
     *  Missing right curly after a CURLY_LEFT token – expect ScanException
     *  --------------------------------------------------------------------- */
    @Test(expected = ScanException.class)
    public void parse_missingClosingCurlyAfterCurlyLeft_throws() throws Exception {
        // ${{unclosed
        List<Token> tokens = new ArrayList<>();
        tokens.add(start());      // ${
        tokens.add(curlyLeft());  // {
        tokens.add(lit("unclosed"));
        // No closing curly
        parse(tokens);
    }

    /** --------------------------------------------------------------------- *
     *  Eopt returns null when there is no further token – exercised via parse of a single literal
     *  --------------------------------------------------------------------- */
    @Test
    public void parse_EoptWhenNoMoreTokens() throws Exception {
        List<Token> tokens = new ArrayList<>();
        tokens.add(lit("solo"));
        Node n = parse(tokens);
        assertNotNull(n);
        assertEquals(Node.Type.LITERAL, n.type);
        assertEquals("solo", n.payload);
        assertNull(getNext(n));
    }

    /** --------------------------------------------------------------------- *
     *  Internal helper to get the next node via reflection (since setNext is public but getNext is not)
     *  --------------------------------------------------------------------- */
    private Node getNext(Node node) {
        try {
            java.lang.reflect.Field nextField = Node.class.getDeclaredField("next");
            nextField.setAccessible(true);
            return (Node) nextField.get(node);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
