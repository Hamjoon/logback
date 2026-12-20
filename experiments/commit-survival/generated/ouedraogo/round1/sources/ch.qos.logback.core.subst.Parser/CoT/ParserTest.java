package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class ParserTest {

    /* ---------------------------------------------------------------------- */
    /*  Helper methods to inspect Node internals (payload & defaultPart)      */
    /* ---------------------------------------------------------------------- */

    private Object getPayload(Node node) throws Exception {
        Field payloadField = Node.class.getDeclaredField("payload");
        payloadField.setAccessible(true);
        return payloadField.get(node);
    }

    private Node getDefaultPart(Node node) throws Exception {
        Field defaultPartField = Node.class.getDeclaredField("defaultPart");
        defaultPartField.setAccessible(true);
        return (Node) defaultPartField.get(node);
    }

    /* ---------------------------------------------------------------------- */
    /*  1. Public method signatures                                            */
    /* ---------------------------------------------------------------------- */

    // public Parser(List<Token> tokenList)
    // public Node parse() throws ScanException

    /* ---------------------------------------------------------------------- */
    /*  2. Basic functional test cases                                        */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testParse_NullTokenList_ReturnsNull() throws Exception {
        Parser parser = new Parser(null);
        assertNull("parse() should return null when token list is null", parser.parse());
    }

    @Test
    public void testParse_EmptyTokenList_ReturnsNull() throws Exception {
        Parser parser = new Parser(new ArrayList<Token>());
        assertNull("parse() should return null when token list is empty", parser.parse());
    }

    @Test
    public void testParse_SingleLiteral_ReturnsLiteralNode() throws Exception {
        Token lit = new Token(Token.Type.LITERAL, "hello");
        Parser parser = new Parser(Arrays.asList(lit));

        Node result = parser.parse();
        assertNotNull("Resulting node must not be null", result);
        // Node type should be LITERAL and payload should be the literal string
        assertEquals("Payload must match the literal text", "hello", getPayload(result));
    }

    @Test
    public void testParse_VariableWithoutDefault_ReturnsVariableNode() throws Exception {
        // Syntax: ${var}
        Token start = Token.START_TOKEN;          // '${'
        Token varName = new Token(Token.Type.LITERAL, "myVar");
        Token end = Token.CURLY_RIGHT_TOKEN;       // '}'

        Parser parser = new Parser(Arrays.asList(start, varName, end));

        Node result = parser.parse();
        assertNotNull("Variable node must not be null", result);
        // The outer node is of type VARIABLE; its payload is the inner literal node
        Node inner = (Node) getPayload(result);
        assertNotNull("Inner payload (literal) must not be null", inner);
        assertEquals("Inner payload must be the variable name", "myVar", getPayload(inner));
        // No default part should be set
        assertNull("Default part should be null when not provided", getDefaultPart(result));
    }

    @Test
    public void testParse_VariableWithDefault_ReturnsVariableNodeWithDefault() throws Exception {
        // Syntax: ${myVar:-def}
        Token start = Token.START_TOKEN;                     // '${'
        Token varName = new Token(Token.Type.LITERAL, "myVar");
        Token defaultSep = Token.DEFAULT_SEP_TOKEN;          // ':-'
        Token defVal = new Token(Token.Type.LITERAL, "def");
        Token end = Token.CURLY_RIGHT_TOKEN;                // '}'

        Parser parser = new Parser(Arrays.asList(start, varName, defaultSep, defVal, end));

        Node result = parser.parse();
        assertNotNull("Variable node must not be null", result);

        // Verify inner variable name
        Node inner = (Node) getPayload(result);
        assertEquals("Variable name must be 'myVar'", "myVar", getPayload(inner));

        // Verify default part exists and contains the default literal
        Node defaultPart = getDefaultPart(result);
        assertNotNull("Default part must not be null when default is provided", defaultPart);
        assertEquals("Default literal payload must be 'def'", "def", getPayload(defaultPart));
    }

    @Test
    public void testParse_VariableMissingClosingBrace_ThrowsIllegalArgumentException() {
        // Syntax: ${myVar   (missing '}')
        Token start = Token.START_TOKEN;
        Token varName = new Token(Token.Type.LITERAL, "myVar");
        // No closing curly token

        Parser parser = new Parser(Arrays.asList(start, varName));

        try {
            parser.parse();
            fail("Expected IllegalArgumentException due to missing closing brace");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Expecting \"}\""));
        } catch (Exception e) {
            fail("Expected IllegalArgumentException, but got: " + e);
        }
    }

    @Test
    public void testParse_DefaultTokenWithoutData_UsesEmptyStringAsDefault() throws Exception {
        // Syntax: ${myVar:-}   (default token present but no following expression)
        Token start = Token.START_TOKEN;
        Token varName = new Token(Token.Type.LITERAL, "myVar");
        Token defaultSep = Token.DEFAULT_SEP_TOKEN;
        Token end = Token.CURLY_RIGHT_TOKEN;

        Parser parser = new Parser(Arrays.asList(start, varName, defaultSep, end));

        Node result = parser.parse();
        assertNotNull("Variable node must not be null", result);

        // Verify default part is present and its payload is CoreConstants.EMPTY_STRING
        Node defaultPart = getDefaultPart(result);
        assertNotNull("Default part must be created when no expression follows ':-'", defaultPart);
        assertEquals("Default part payload should be empty string",
                CoreConstants.EMPTY_STRING, getPayload(defaultPart));
    }

    /* ---------------------------------------------------------------------- */
    /*  3. Edge‑case / exception test cases                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testParse_CurlyDefaultWithoutInnerData_ThrowsScanException() {
        // Syntax: {:-}   (inside a ${...} the C rule is exercised)
        Token leftCurly = Token.CURLY_LEFT_TOKEN;    // '{'
        Token defaultSep = Token.DEFAULT_SEP_TOKEN; // ':-'
        Token rightCurly = Token.CURLY_RIGHT_TOKEN; // '}'

        // Wrap it inside a variable so that C() gets called
        Token start = Token.START_TOKEN;            // '${'
        Token end = Token.CURLY_RIGHT_TOKEN;        // '}'

        List<Token> tokens = Arrays.asList(start, leftCurly, defaultSep, rightCurly, end);

        Parser parser = new Parser(tokens);
        try {
            parser.parse();
            fail("Expected ScanException due to missing data after left accolade");
        } catch (ScanException e) {
            assertEquals(Parser.EXPECTING_DATA_AFTER_LEFT_ACCOLADE, e.getMessage());
        } catch (Exception e) {
            fail("Expected ScanException, but got: " + e);
        }
    }

    @Test
    public void testParse_UnrecognisedToken_ReturnsNullNode() throws Exception {
        // Token type that is not handled by T(): we use a literal with a type that
        // is not LITERAL, START or CURLY_LEFT – for the purpose of the test we
        // create a token of type DEFAULT (which is only meaningful after a
        // variable). The parser should return null for the top‑level parse.
        Token unknown = Token.DEFAULT_SEP_TOKEN; // type DEFAULT, not a start token

        Parser parser = new Parser(Arrays.asList(unknown));

        Node result = parser.parse();
        assertNull("Parser should return null when the first token is not a valid start", result);
    }

    /* ---------------------------------------------------------------------- */
    /*  4. Additional sanity checks                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testParse_MultipleLiterals_ProducesChain() throws Exception {
        // Tokens: "a" "b" "c"
        Token a = new Token(Token.Type.LITERAL, "a");
        Token b = new Token(Token.Type.LITERAL, "b");
        Token c = new Token(Token.Type.LITERAL, "c");

        Parser parser = new Parser(Arrays.asList(a, b, c));
        Node result = parser.parse();

        assertNotNull(result);
        // Walk the chain using reflection on the "next" field (Node has setNext)
        // Since the API does not expose getNext, we use reflection.
        Field nextField = Node.class.getDeclaredField("next");
        nextField.setAccessible(true);

        Node second = (Node) nextField.get(result);
        Node third = (Node) nextField.get(second);

        assertEquals("first payload", "a", getPayload(result));
        assertEquals("second payload", "b", getPayload(second));
        assertEquals("third payload", "c", getPayload(third));
        assertNull("There should be no fourth node", nextField.get(third));
    }
}
