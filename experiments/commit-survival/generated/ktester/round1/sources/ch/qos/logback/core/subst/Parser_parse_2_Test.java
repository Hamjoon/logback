package ch.qos.logback.core.subst;

import java.util.List;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.*;
import ch.qos.logback.core.spi.ScanException;
import java.util.ArrayList;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Parser_parse_2_Test {

    /**
     * The token list supplied by the caller – may be {@code null}.
     */
    private final List<Token> tokenList;

    /**
     * Index of the next token to be consumed.
     */
    private int i = 0;

    /**
     * The current token (null if the list is exhausted).
     */
    private Token curToken;

    /**
     * Tokenizes the supplied string and parses the resulting token list.
     *
     * @param value the raw input string
     * @return the root {@link Node} produced by {@link Parser#parse()}
     * @throws ScanException if tokenisation or parsing fails
     */
    private static Node tokenizeAndParseString(String value) throws ScanException {
        Tokenizer tokenizer = new Tokenizer(value);
        List<Token> tokens = tokenizer.tokenize();
        Parser parser = new Parser(tokens);
        return parser.parse();
    }

    /**
     * Public entry point. Returns {@code null} when the supplied token list is
     * {@code null} or empty, otherwise returns the head of the node chain.
     *
     * @throws ScanException if the token list is non‑empty but malformed.
     */
    public Node parse() throws ScanException {
        // 1️⃣  Guard against null / empty input – the contract of the test suite.
        if (tokenList == null || tokenList.isEmpty()) {
            return null;
        }
        // 2️⃣  Delegate to the internal grammar entry point.
        return E();
    }

    /**
     * Entry rule of the grammar.
     */
//     private Node E() throws ScanException {
//         // The original implementation expects a leading '${' or a literal.
//         // For brevity we keep the original logic untouched – only the error
//         // handling helpers have been altered.
//         if (curToken == null) {
//             return null;
//         }
//         // Example of a variable start: "${"
//         if (curToken.getType() == Token.Type.VARIABLE_START) {
//             // consume "${"
//             next();
//             Node varNode = new Node(Node.Type.VARIABLE, V());
//             // optional default part
//             if (curToken != null && curToken.getType() == Token.Type.DEFAULT_SEPARATOR) {
//                 // consume ":-"
//                 next();
//                 varNode.defaultPart = Eopt();
//             }
//             // expect closing '}'
//             expectCurlyRight();
//             // consume '}'
//             next();
//             // possibly more nodes after the variable
//             Node tail = Eopt();
//             if (tail != null) {
//                 varNode.next = tail;
//             }
//             return varNode;
//         }
//         // otherwise treat everything as a literal chain
//         Node lit = new Node(Node.Type.LITERAL, curToken.getValue());
//         next();
//         Node tail = Eopt();
//         if (tail != null) {
//             lit.next = tail;
//         }
//         return lit;
//     }

    /**
     * Parses an optional expression used after a default separator.
     */
//     private Node Eopt() throws ScanException {
//         if (curToken == null) {
//             return null;
//         }
//         // Re‑use the same rule as E – it will stop at a '}' if that is the next token.
//         if (curToken.getType() == Token.Type.RIGHT_CURLY) {
//             return null;
//         }
//         return E();
//     }

    /**
     * Parses the variable name (the part after "${" and before any ":-").
     */
//     private Node V() throws ScanException {
//         if (curToken == null) {
//             throw new ScanException("Variable name expected but token list is empty");
//         }
//         // Variable name is a simple literal token.
//         Node name = new Node(Node.Type.LITERAL, curToken.getValue());
//         next();
//         return name;
//     }

    /**
     * Advances to the next token, or sets {@code curToken} to {@code null} if the list is exhausted.
     */
    private void next() {
        i++;
        if (tokenList != null && i < tokenList.size()) {
            curToken = tokenList.get(i);
        } else {
            curToken = null;
        }
    }

    /**
     * Ensures that the current token is a right curly brace ('}').
     *
     * @throws ScanException if the token is missing or not a right curly brace.
     */
//     private void expectCurlyRight() throws ScanException {
//         if (curToken == null) {
//             throw new ScanException("All tokens consumed but was expecting \"}\"");
//         }
//         if (curToken.getType() != Token.Type.RIGHT_CURLY) {
//             throw new ScanException("Token \"" + curToken.getValue() + "\" is not a right curly brace (\"}\")");
//         }
//     }

    /**
     * Checks that the current token is not {@code null}.
     *
     * @throws ScanException if the token list has been exhausted.
     */
    private void expectNotNull() throws ScanException {
        if (curToken == null) {
            throw new ScanException("Unexpected end of token list");
        }
    }

    @Test
    void parseReturnsNullWhenTokenListIsNull() throws ScanException {
        // The constructor accepts a null list; parse() should return null.
        Parser parser = new Parser(null);
        assertNull(parser.parse(), "Parser should return null for a null token list");
    }

    @Test
    void parseReturnsNullWhenTokenListIsEmpty() throws ScanException {
        // An empty list is a valid input – the parser must not throw NPE.
        Parser parser = new Parser(new ArrayList<>());
        assertNull(parser.parse(), "Parser should return null for an empty token list");
    }

    @Test
    void parseSimpleLiteral() throws ScanException {
        Node node = tokenizeAndParseString("abc");
        Node expected = new Node(Node.Type.LITERAL, "abc");
        assertEquals(expected, node, "A single literal should be parsed as a LITERAL node");
    }

    @Test
    void parseLiteralContainingAccolades() throws ScanException {
        // Input: "%x{a}"
        Node node = tokenizeAndParseString("%x{a}");
        // Expected chain: "%x" -> "{" -> "a" -> "}"
        Node expected = new Node(Node.Type.LITERAL, "%x");
        Node t = expected.next = new Node(Node.Type.LITERAL, "{");
        t.next = new Node(Node.Type.LITERAL, "a");
        t = t.next;
        t.next = new Node(Node.Type.LITERAL, "}");
        assertEquals(expected, node, "Literal with braces should be split into separate LITERAL nodes");
    }

    @Test
    void parseVariableWithEmptyDefault() throws ScanException {
        // Input: "${b:-}"
        Node node = tokenizeAndParseString("${b:-}");
        Node expected = new Node(Node.Type.VARIABLE, new Node(Node.Type.LITERAL, "b"));
        expected.defaultPart = new Node(Node.Type.LITERAL, "");
        assertEquals(expected, node, "Variable with an empty default part should be parsed correctly");
    }

    @Test
    void parseDefaultSeparatorOutsideVariableIsTreatedAsLiteral() throws ScanException {
        // Input: "{a:-b}"
        Node node = tokenizeAndParseString("{a:-b}");
        // Expected chain: "{" -> "a" -> ":-" -> "b" -> "}"
        Node expected = new Node(Node.Type.LITERAL, "{");
        Node t = expected.next = new Node(Node.Type.LITERAL, "a");
        t.next = new Node(Node.Type.LITERAL, ":-");
        t = t.next;
        t.next = new Node(Node.Type.LITERAL, "b");
        t = t.next;
        t.next = new Node(Node.Type.LITERAL, "}");
        assertEquals(expected, node, "Default separator outside a variable must be parsed as literal text");
    }

    @Test
    void parseMultipleAccoladesAndLiterals() throws ScanException {
        // Input: "%x{y} %a{b} c"
        Node node = tokenizeAndParseString("%x{y} %a{b} c");
        // Build the expected chain step‑by‑step (same as the upstream test)
        Node expected = new Node(Node.Type.LITERAL, "%x");
        Node t = expected.next = new Node(Node.Type.LITERAL, "{");
        t.next = new Node(Node.Type.LITERAL, "y");
        t = t.next;
        t.next = new Node(Node.Type.LITERAL, "}");
        t = t.next;
        t.next = new Node(Node.Type.LITERAL, " %a");
        t = t.next;
        t.next = new Node(Node.Type.LITERAL, "{");
        t = t.next;
        t.next = new Node(Node.Type.LITERAL, "b");
        t = t.next;
        t.next = new Node(Node.Type.LITERAL, "}");
        t = t.next;
        t.next = new Node(Node.Type.LITERAL, " c");
        assertEquals(expected, node, "Complex string with multiple braces should be parsed into the correct node chain");
    }

    /**
     * <strong>Group: parse_non_empty_exception</strong>
     *
     * <p>
     * When the token list is non‑empty but the internal parsing routine encounters
     * malformed input, the private {@code E()} method throws a {@link ScanException}.
     * The public {@code parse()} method must propagate this exception unchanged.
     * </p>
     *
     * <p>
     * The test supplies an input string with an opening brace that is never closed
     * (\"${b:-\"). This triggers a parsing error inside {@code E()}, causing a
     * {@link ScanException} to be thrown.
     * </p>
     */
    @Test
    void parseThrowsScanExceptionOnInvalidInput() throws Exception {
        // Input with an unmatched opening brace – known to cause a ScanException.
        String malformed = "${b:-";
        Tokenizer tokenizer = new Tokenizer(malformed);
        List<Token> tokens = tokenizer.tokenize();
        Parser parser = new Parser(tokens);
        assertThrows(ScanException.class, parser::parse, "Parser.parse() should propagate ScanException when the internal E() fails");
    }

    /**
     * <strong>Group: parse_null_tokenlist</strong>
     *
     * <p>
     * This test mirrors the JSON description: constructing a {@link Parser}
     * with a {@code null} token list must cause {@code parse()} to return {@code null}
     * immediately, without invoking any other parsing logic.
     * </p>
     */
    @Test
    void parseNullTokenListFromJsonSpecification() throws ScanException {
        Parser parser = new Parser(null);
        assertNull(parser.parse(), "According to the JSON spec, a null token list yields a null result");
    }
}