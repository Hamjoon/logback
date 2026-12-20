package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ParserTest {

    /** Helper to build a token list from var‑args. */
    private List<Token> tokens(Token... toks) {
        List<Token> list = new ArrayList<>();
        for (Token t : toks) {
            list.add(t);
        }
        return list;
    }

    /** Helper to flatten a chain of literal nodes into a list of their payload strings. */
    private List<String> flattenLiterals(Node node) {
        List<String> result = new ArrayList<>();
        Node cur = node;
        while (cur != null) {
            if (cur.type == Node.Type.LITERAL) {
                result.add((String) cur.payload);
            }
            // the parser uses the public `append` method, therefore a public accessor
            // for the next node must exist (it is called `next` in the original source).
            // Because the API does not expose a getter, we use reflection.
            try {
                java.lang.reflect.Field nextField = Node.class.getDeclaredField("next");
                nextField.setAccessible(true);
                cur = (Node) nextField.get(cur);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        return result;
    }

    @Test
    public void parse_nullOrEmpty_returnsNull() throws Exception {
        assertNull(new Parser(null).parse());
        assertNull(new Parser(new ArrayList<>()).parse());
    }

    @Test
    public void parse_simpleLiteral() throws Exception {
        List<Token> list = tokens(new Token(Token.Type.LITERAL, "hello"));
        Node result = new Parser(list).parse();

        Node expected = new Node(Node.Type.LITERAL, "hello");
        assertEquals(expected, result);
    }

    @Test
    public void parse_variableWithoutDefault() throws Exception {
        // sequence: ${ var }
        List<Token> list = tokens(
                Token.START_TOKEN,
                new Token(Token.Type.LITERAL, "myVar"),
                Token.CURLY_RIGHT_TOKEN
        );
        Node result = new Parser(list).parse();

        Node varPayload = new Node(Node.Type.LITERAL, "myVar");
        Node expected = new Node(Node.Type.VARIABLE, varPayload, null);
        assertEquals(expected, result);
    }

    @Test
    public void parse_variableWithDefault() throws Exception {
        // sequence: ${ myVar :- defaultVal }
        List<Token> list = tokens(
                Token.START_TOKEN,
                new Token(Token.Type.LITERAL, "myVar"),
                Token.DEFAULT_SEP_TOKEN,
                new Token(Token.Type.LITERAL, "defaultVal"),
                Token.CURLY_RIGHT_TOKEN
        );
        Node result = new Parser(list).parse();

        Node varPayload = new Node(Node.Type.LITERAL, "myVar");
        Node defPayload = new Node(Node.Type.LITERAL, "defaultVal");
        Node expected = new Node(Node.Type.VARIABLE, varPayload, defPayload);
        assertEquals(expected, result);
    }

    @Test
    public void parse_variableWithEmptyDefault() throws Exception {
        // sequence: ${ myVar :- }
        List<Token> list = tokens(
                Token.START_TOKEN,
                new Token(Token.Type.LITERAL, "myVar"),
                Token.DEFAULT_SEP_TOKEN,
                Token.CURLY_RIGHT_TOKEN
        );
        Node result = new Parser(list).parse();

        Node varPayload = new Node(Node.Type.LITERAL, "myVar");
        Node emptyPayload = new Node(Node.Type.LITERAL, CoreConstants.EMPTY_STRING);
        Node expected = new Node(Node.Type.VARIABLE, varPayload, emptyPayload);
        assertEquals(expected, result);
    }

    @Test
    public void parse_curlyWithDefaultSeparator() throws Exception {
        // sequence: { a :- b }
        List<Token> list = tokens(
                Token.CURLY_LEFT_TOKEN,
                new Token(Token.Type.LITERAL, "a"),
                Token.DEFAULT_SEP_TOKEN,
                new Token(Token.Type.LITERAL, "b"),
                Token.CURLY_RIGHT_TOKEN
        );
        Node result = new Parser(list).parse();

        // Expected chain: "{" "a" ":-" "b" "}"
        Node left = new Node(Node.Type.LITERAL, CoreConstants.LEFT_ACCOLADE);
        Node a = new Node(Node.Type.LITERAL, "a");
        Node sep = new Node(Node.Type.LITERAL, CoreConstants.DEFAULT_VALUE_SEPARATOR);
        Node b = new Node(Node.Type.LITERAL, "b");
        Node right = new Node(Node.Type.LITERAL, CoreConstants.RIGHT_ACCOLADE);

        left.append(a).append(sep).append(b).append(right);
        assertEquals(left, result);
    }

    @Test
    public void parse_nestedVariableAndLiteralChain() throws Exception {
        // sequence: ${ outer ${ inner } }
        List<Token> list = tokens(
                Token.START_TOKEN,
                new Token(Token.Type.LITERAL, "outer"),
                Token.START_TOKEN,
                new Token(Token.Type.LITERAL, "inner"),
                Token.CURLY_RIGHT_TOKEN,
                Token.CURLY_RIGHT_TOKEN
        );
        Node result = new Parser(list).parse();

        // inner variable
        Node innerPayload = new Node(Node.Type.LITERAL, "inner");
        Node innerVar = new Node(Node.Type.VARIABLE, innerPayload, null);

        // outer variable payload is a literal node "outer" appended with inner variable node
        Node outerPayload = new Node(Node.Type.LITERAL, "outer");
        outerPayload.append(innerVar);
        Node expected = new Node(Node.Type.VARIABLE, outerPayload, null);
        assertEquals(expected, result);
    }

    @Test
    public void expectCurlyRight_missingRightBrace_throwsScanException() {
        // sequence: ${ var   (no closing })
        List<Token> list = tokens(
                Token.START_TOKEN,
                new Token(Token.Type.LITERAL, "var")
                // note: no CURLY_RIGHT_TOKEN
        );
        Parser parser = new Parser(list);
        try {
            parser.parse();
            fail("Expected ScanException because right curly brace is missing");
        } catch (ScanException e) {
            assertEquals("Expecting }", e.getMessage());
        }
    }

    @Test
    public void defaultSeparatorWithoutLeftData_throwsScanException() {
        // sequence: { :- foo }
        List<Token> list = tokens(
                Token.CURLY_LEFT_TOKEN,
                Token.DEFAULT_SEP_TOKEN,
                new Token(Token.Type.LITERAL, "foo"),
                Token.CURLY_RIGHT_TOKEN
        );
        Parser parser = new Parser(list);
        try {
            parser.parse();
            fail("Expected ScanException because data before default separator is missing");
        } catch (ScanException e) {
            assertEquals(Parser.EXPECTING_DATA_AFTER_LEFT_ACCOLADE, e.getMessage());
        }
    }

    @Test
    public void isDefaultToken_behaviourThroughParsing() throws Exception {
        // Use a default token that is not followed by an expression – should create empty default.
        List<Token> list = tokens(
                Token.START_TOKEN,
                new Token(Token.Type.LITERAL, "var"),
                Token.DEFAULT_SEP_TOKEN,
                Token.CURLY_RIGHT_TOKEN
        );
        Node result = new Parser(list).parse();

        Node varPayload = new Node(Node.Type.LITERAL, "var");
        Node emptyPayload = new Node(Node.Type.LITERAL, CoreConstants.EMPTY_STRING);
        Node expected = new Node(Node.Type.VARIABLE, varPayload, emptyPayload);
        assertEquals(expected, result);
    }

    @Test
    public void advanceTokenPointer_and_peekAtCurrentToken() throws Exception {
        List<Token> list = tokens(
                new Token(Token.Type.LITERAL, "first"),
                new Token(Token.Type.LITERAL, "second")
        );
        Parser parser = new Parser(list);

        // peek at first token
        Token first = parser.peekAtCurentToken();
        assertNotNull(first);
        assertEquals(Token.Type.LITERAL, first.type);
        assertEquals("first", first.payload);

        // advance and peek again
        parser.advanceTokenPointer();
        Token second = parser.peekAtCurentToken();
        assertNotNull(second);
        assertEquals("second", second.payload);
    }

    @Test
    public void expectNotNull_nullToken_throwsIllegalArgumentException() {
        Parser parser = new Parser(tokens(new Token(Token.Type.LITERAL, "x")));
        try {
            parser.expectNotNull(null, "}");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), org.hamcrest.Matchers.containsString("Expecting \"}\""));
        }
    }
}
