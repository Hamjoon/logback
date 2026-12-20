package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ParserTest {

    /** Helper to read private fields of Node */
    private static Object getNodeField(Node node, String fieldName) throws Exception {
        Field f = Node.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(node);
    }

    /** Helper to walk the linked list of Nodes and collect their payloads (as Strings) */
    private static List<String> collectPayloads(Node head) throws Exception {
        List<String> payloads = new ArrayList<>();
        Node cur = head;
        while (cur != null) {
            Object payload = getNodeField(cur, "payload");
            if (payload instanceof String) {
                payloads.add((String) payload);
            } else if (payload instanceof Node) {
                // for VARIABLE nodes we store the inner node's payload representation
                Node inner = (Node) payload;
                payloads.add("VAR:" + getNodeField(inner, "payload"));
            } else {
                payloads.add(String.valueOf(payload));
            }
            cur = (Node) getNodeField(cur, "next");
        }
        return payloads;
    }

    @Test
    public void parse_nullOrEmptyList_returnsNull() throws Exception {
        Parser emptyParser = new Parser(new ArrayList<>());
        assertNull(emptyParser.parse());

        Parser nullParser = new Parser(null);
        assertNull(nullParser.parse());
    }

    @Test
    public void parse_literalToken_returnsLiteralNode() throws Exception {
        List<Token> tokens = new ArrayList<>();
        tokens.add(new Token(Token.Type.LITERAL, "hello"));
        Parser p = new Parser(tokens);
        Node result = p.parse();

        assertNotNull(result);
        assertEquals(Node.Type.LITERAL, getNodeField(result, "type"));
        assertEquals("hello", getNodeField(result, "payload"));
        assertNull(getNodeField(result, "next"));
    }

    @Test
    public void parse_simpleVariable_withoutDefault() throws Exception {
        List<Token> tokens = new ArrayList<>();
        tokens.add(new Token(Token.Type.START, ""));          // '${'
        tokens.add(new Token(Token.Type.LITERAL, "varName")); // varName
        tokens.add(new Token(Token.Type.CURLY_RIGHT, ""));   // '}'

        Parser p = new Parser(tokens);
        Node result = p.parse();

        // top level node must be VARIABLE
        assertEquals(Node.Type.VARIABLE, getNodeField(result, "type"));
        Node inner = (Node) getNodeField(result, "payload");
        assertEquals(Node.Type.LITERAL, getNodeField(inner, "type"));
        assertEquals("varName", getNodeField(inner, "payload"));
        assertNull(getNodeField(result, "defaultPart"));
    }

    @Test
    public void parse_variableWithDefault_nonEmpty() throws Exception {
        List<Token> tokens = new ArrayList<>();
        tokens.add(new Token(Token.Type.START, ""));          // '${'
        tokens.add(new Token(Token.Type.LITERAL, "foo"));    // foo
        tokens.add(new Token(Token.Type.DEFAULT, ""));       // ':-'
        tokens.add(new Token(Token.Type.LITERAL, "bar"));    // bar
        tokens.add(new Token(Token.Type.CURLY_RIGHT, ""));   // '}'

        Parser p = new Parser(tokens);
        Node varNode = p.parse();

        // VARIABLE node
        assertEquals(Node.Type.VARIABLE, getNodeField(varNode, "type"));
        Node inner = (Node) getNodeField(varNode, "payload");
        assertEquals(Node.Type.LITERAL, getNodeField(inner, "type"));
        assertEquals("foo", getNodeField(inner, "payload"));

        // default part should be a LITERAL node with "bar"
        Node def = (Node) getNodeField(varNode, "defaultPart");
        assertNotNull(def);
        assertEquals(Node.Type.LITERAL, getNodeField(def, "type"));
        assertEquals("bar", getNodeField(def, "payload"));
    }

    @Test
    public void parse_variableWithEmptyDefault_createsEmptyStringNode() throws Exception {
        List<Token> tokens = new ArrayList<>();
        tokens.add(new Token(Token.Type.START, ""));          // '${'
        tokens.add(new Token(Token.Type.LITERAL, "foo"));    // foo
        tokens.add(new Token(Token.Type.DEFAULT, ""));       // ':-'
        tokens.add(new Token(Token.Type.CURLY_RIGHT, ""));   // '}'

        Parser p = new Parser(tokens);
        Node varNode = p.parse();

        assertEquals(Node.Type.VARIABLE, getNodeField(varNode, "type"));
        Node def = (Node) getNodeField(varNode, "defaultPart");
        assertNotNull(def);
        assertEquals(Node.Type.LITERAL, getNodeField(def, "type"));
        assertEquals(CoreConstants.EMPTY_STRING, getNodeField(def, "payload"));
    }

    @Test
    public void parse_nestedVariableWithDefault() throws Exception {
        // ${${inner}:-default}
        List<Token> tokens = new ArrayList<>();
        tokens.add(new Token(Token.Type.START, ""));           // outer ${
        tokens.add(new Token(Token.Type.START, ""));           // inner ${
        tokens.add(new Token(Token.Type.LITERAL, "inner"));   // inner var name
        tokens.add(new Token(Token.Type.CURLY_RIGHT, ""));    // }
        tokens.add(new Token(Token.Type.DEFAULT, ""));        // :-
        tokens.add(new Token(Token.Type.LITERAL, "default")); // default text
        tokens.add(new Token(Token.Type.CURLY_RIGHT, ""));    // outer }

        Parser p = new Parser(tokens);
        Node outerVar = p.parse();

        // outer variable node
        assertEquals(Node.Type.VARIABLE, getNodeField(outerVar, "type"));
        Node innerVar = (Node) getNodeField(outerVar, "payload");
        // inner variable should be of type VARIABLE as well
        assertEquals(Node.Type.VARIABLE, getNodeField(innerVar, "type"));
        Node innerLiteral = (Node) getNodeField(innerVar, "payload");
        assertEquals(Node.Type.LITERAL, getNodeField(innerLiteral, "type"));
        assertEquals("inner", getNodeField(innerLiteral, "payload"));

        // default part of outer variable
        Node outerDef = (Node) getNodeField(outerVar, "defaultPart");
        assertEquals(Node.Type.LITERAL, getNodeField(outerDef, "type"));
        assertEquals("default", getNodeField(outerDef, "payload"));
    }

    @Test
    public void parse_curlyBraceWithDefault_insideCurly_returnsCorrectChain() throws Exception {
        // {a:-b}
        List<Token> tokens = new ArrayList<>();
        tokens.add(new Token(Token.Type.CURLY_LEFT, ""));    // '{'
        tokens.add(new Token(Token.Type.LITERAL, "a"));     // a
        tokens.add(new Token(Token.Type.DEFAULT, ""));      // :-
        tokens.add(new Token(Token.Type.LITERAL, "b"));     // b
        tokens.add(new Token(Token.Type.CURLY_RIGHT, "")); // '}'

        Parser p = new Parser(tokens);
        Node result = p.parse();

        // The result should be a chain: LEFT_ACCOLADE, "a", ":-", "b", RIGHT_ACCOLADE
        List<String> payloads = collectPayloads(result);
        assertThat(payloads, contains(
                CoreConstants.LEFT_ACCOLADE,
                "a",
                CoreConstants.DEFAULT_VALUE_SEPARATOR,
                "b",
                CoreConstants.RIGHT_ACCOLADE
        ));
    }

    @Test
    public void parse_missingClosingBrace_throwsScanException() {
        List<Token> tokens = new ArrayList<>();
        tokens.add(new Token(Token.Type.START, ""));          // '${'
        tokens.add(new Token(Token.Type.LITERAL, "foo"));    // foo
        // No closing curly

        Parser p = new Parser(tokens);
        try {
            p.parse();
            fail("Expected ScanException due to missing closing brace");
        } catch (ScanException e) {
            assertEquals("Expecting }", e.getMessage());
        }
    }

    @Test
    public void parse_missingDataAfterLeftBraceBeforeDefault_throwsScanException() {
        // {:-b}
        List<Token> tokens = new ArrayList<>();
        tokens.add(new Token(Token.Type.CURLY_LEFT, ""));    // '{'
        tokens.add(new Token(Token.Type.DEFAULT, ""));      // ':-' (invalid, no data before)
        tokens.add(new Token(Token.Type.LITERAL, "b"));     // b
        tokens.add(new Token(Token.Type.CURLY_RIGHT, "")); // '}'

        Parser p = new Parser(tokens);
        try {
            p.parse();
            fail("Expected ScanException for missing data after left accolade");
        } catch (ScanException e) {
            assertEquals(Parser.EXPECTING_DATA_AFTER_LEFT_ACCOLADE, e.getMessage());
        }
    }

    @Test
    public void isDefaultToken_behaviour() throws Exception {
        Parser p = new Parser(new ArrayList<>());

        Token defaultTok = new Token(Token.Type.DEFAULT, "");
        Token literalTok = new Token(Token.Type.LITERAL, "x");
        Token nullTok = null;

        // Use reflection to invoke private method
        java.lang.reflect.Method m = Parser.class.getDeclaredMethod("isDefaultToken", Token.class);
        m.setAccessible(true);
        assertTrue((Boolean) m.invoke(p, defaultTok));
        assertFalse((Boolean) m.invoke(p, literalTok));
        assertFalse((Boolean) m.invoke(p, nullTok));
    }

    @Test
    public void advanceTokenPointer_and_peekAtCurrentToken() throws Exception {
        List<Token> tokens = new ArrayList<>();
        Token t1 = new Token(Token.Type.LITERAL, "first");
        Token t2 = new Token(Token.Type.LITERAL, "second");
        tokens.add(t1);
        tokens.add(t2);
        Parser p = new Parser(tokens);

        // initially pointer at 0
        assertSame(t1, p.peekAtCurentToken());

        // advance
        p.advanceTokenPointer();
        assertSame(t2, p.peekAtCurentToken());

        // advance beyond list
        p.advanceTokenPointer();
        assertNull(p.peekAtCurentToken());
    }

    @Test
    public void expectNotNull_withNull_throwsIllegalArgumentException() throws Exception {
        Parser p = new Parser(new ArrayList<>());
        try {
            p.expectNotNull(null, "something");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertEquals("All tokens consumed but was expecting \"something\"", e.getMessage());
        }
    }

    @Test
    public void expectCurlyRight_validAndInvalidScenarios() throws Exception {
        Parser p = new Parser(new ArrayList<>());

        // valid case
        Token right = new Token(Token.Type.CURLY_RIGHT, "");
        p.expectCurlyRight(right); // should not throw

        // null token -> ScanException via expectNotNull
        try {
            p.expectCurlyRight(null);
            fail("Expected ScanException for null token");
        } catch (ScanException e) {
            assertEquals("Expecting }", e.getMessage());
        }

        // wrong token type
        Token wrong = new Token(Token.Type.LITERAL, "x");
        try {
            p.expectCurlyRight(wrong);
            fail("Expected ScanException for non-curly-right token");
        } catch (ScanException e) {
            assertEquals("Expecting }", e.getMessage());
        }
    }

    @Test
    public void Eopt_returnsNullWhenNoMoreTokens() throws Exception {
        List<Token> tokens = new ArrayList<>();
        tokens.add(new Token(Token.Type.LITERAL, "only"));
        Parser p = new Parser(tokens);
        // consume the only token via T/E
        Node node = p.parse(); // consumes the token
        // Now pointer is at end, calling Eopt directly should give null
        java.lang.reflect.Method m = Parser.class.getDeclaredMethod("Eopt");
        m.setAccessible(true);
        Object result = m.invoke(p);
        assertNull(result);
    }
}
