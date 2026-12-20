package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.ScanException;
import org.junit.jupiter.api.*;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class Parser_parse_2_Test {

    /**
     * Helper that mimics the usage pattern found in the original code base:
     * <pre>
     *   Tokenizer tokenizer = new Tokenizer(value);
     *   List&lt;Token&gt; tokens = tokenizer.tokenize();
     *   Parser parser = new Parser(tokens);
     *   return parser.parse();
     * </pre>
     *
     * @param value the string to be tokenised and parsed
     * @return the {@link Node} produced by {@link Parser#parse()}
     * @throws ScanException if tokenisation or parsing fails
     */
    private static Node tokenizeAndParseString(String value) throws ScanException {
        Tokenizer tokenizer = new Tokenizer(value);
        List<Token> tokens = tokenizer.tokenize();
        Parser parser = new Parser(tokens);
        return parser.parse();
    }

    /**
     * Creates a {@link Parser} instance that delegates to the real
     * implementation but overrides {@link #peekAtCurentToken()} to
     * control the behaviour of the private {@code E()} method.
     *
     * @param tokens the token list to use
     * @param tokenToReturn the token that {@code peekAtCurentToken()} should return,
     *                       or {@code null} to simulate a {@code null} token.
     * @return a {@link Parser} instance with the customised behaviour.
     */
    private static Parser parserWithPeekOverride(List<Token> tokens, Token tokenToReturn) {
        return new Parser(tokens) {

            @Override
            Token peekAtCurentToken() {
                // The private {@code E()} method uses this to look at the current token.
                // By returning a controlled token we can influence its execution path.
                return tokenToReturn;
            }
        };
    }

    /**
     * Invokes the private {@code E()} method via reflection.
     *
     * @param parser the parser instance
     * @return the {@link Node} produced by {@code E()}
     * @throws Exception if reflection fails
     */
    private static Node invokePrivateE(Parser parser) throws Exception {
        Method eMethod = Parser.class.getDeclaredMethod("E");
        eMethod.setAccessible(true);
        return (Node) eMethod.invoke(parser);
    }

    @Test
    void parseReturnsNullWhenTokenListIsNull() throws ScanException {
        // Directly pass a null list to the constructor – this is allowed by the API.
        Parser parser = new Parser(null);
        Node result = parser.parse();
        assertNull(result, "Parser.parse() should return null when the token list is null");
    }

    @Test
    void parseReturnsNullWhenTokenListIsEmpty() throws ScanException {
        // An empty list is what Tokenizer returns for an empty input string.
        Parser parser = new Parser(new ArrayList<>());
        Node result = parser.parse();
        assertNull(result, "Parser.parse() should return null for an empty token list");
    }

    @Test
    void parseSimpleLiteral() throws ScanException {
        Node node = tokenizeAndParseString("abc");
        Node expected = new Node(Node.Type.LITERAL, "abc");
        assertEquals(expected, node, "A single literal should be parsed into a single LITERAL node");
    }

    @Test
    void parseLiteralContainingAccolades() throws ScanException {
        // The string contains literal braces that are not part of a variable expression.
        Node node = tokenizeAndParseString("%x{a}");
        Node expected = new Node(Node.Type.LITERAL, "%x");
        Node t = expected.next = new Node(Node.Type.LITERAL, "{");
        t.next = new Node(Node.Type.LITERAL, "a");
        t = t.next;
        t.next = new Node(Node.Type.LITERAL, "}");
        assertEquals(expected, node, "Literal with braces should be split into separate LITERAL nodes");
    }

    @Test
    void parseVariableWithEmptyDefault() throws ScanException {
        // ${b:-} – variable "b" with an explicit empty default part.
        Node node = tokenizeAndParseString("${b:-}");
        Node expected = new Node(Node.Type.VARIABLE, new Node(Node.Type.LITERAL, "b"));
        expected.defaultPart = new Node(Node.Type.LITERAL, "");
        assertEquals(expected, node, "Variable with empty default should be parsed correctly");
    }

    @Test
    void parseVariableWithNonEmptyDefault() throws ScanException {
        // ${name:-default}
        Node node = tokenizeAndParseString("${name:-default}");
        Node expected = new Node(Node.Type.VARIABLE, new Node(Node.Type.LITERAL, "name"));
        expected.defaultPart = new Node(Node.Type.LITERAL, "default");
        assertEquals(expected, node, "Variable with a non‑empty default should be parsed correctly");
    }

    @Test
    void parseDelegatesToPrivateEAndReturnsItsResult() throws Exception {
        // Use a simple, non‑empty token list generated by the real Tokenizer.
        List<Token> tokens = new Tokenizer("sample").tokenize();
        Parser parser = new Parser(tokens);
        // Invoke the private E() directly to obtain the expected node.
        Node expected = invokePrivateE(parser);
        // Reset the pointer because the previous reflective call may have moved it.
        // The pointer field is package‑private, so we can set it directly.
        parser.pointer = 0;
        // Now call the public parse() method.
        Node actual = parser.parse();
        // The contract is that parse() simply returns whatever E() returns.
        assertSame(expected, actual, "Parser.parse() must return the exact Node produced by the private E() method");
    }

    @Test
    void parsePropagatesScanExceptionFromE() {
        // Create a token list that will cause the overridden peekAtCurentToken()
        // to throw a ScanException, thereby forcing E() to propagate it.
        List<Token> tokens = new ArrayList<>();
        tokens.add(new Token(Token.Type.LITERAL, "trigger"));
        Parser parser = new Parser(tokens) {

            @Override
            Token peekAtCurentToken() {
                // Simulate a situation inside E() that results in a ScanException.
                throw new RuntimeException(new ScanException("forced exception"));
            }
        };
        // Verify that the ScanException bubbles up unchanged.
        ScanException thrown = assertThrows(ScanException.class, parser::parse, "Parser.parse() should let ScanException from E() propagate");
        assertEquals("forced exception", thrown.getMessage());
    }

    @Test
    void parseHandlesTokenListContainingNullElement() throws ScanException {
        // Build a list with a leading null element followed by a normal token.
        List<Token> tokens = new ArrayList<>();
        tokens.add(null);
        tokens.add(new Token(Token.Type.LITERAL, "valid"));
        // Use the real parser – we only assert that no NPE is thrown and a Node is returned.
        Parser parser = new Parser(tokens);
        Node result = parser.parse();
        assertNotNull(result, "Parser.parse() should still delegate to E() and return a Node even when the list contains a null entry");
    }

    @Test
    void parseDoesNotModifyPointerBeforeDelegating() throws ScanException {
        List<Token> tokens = new Tokenizer("alpha").tokenize();
        Parser parser = new Parser(tokens);
        // Ensure the pointer starts at zero.
        assertEquals(0, parser.pointer, "Pre‑condition: pointer must start at 0");
        // Call parse – it must not advance the pointer itself.
        parser.parse();
        assertEquals(0, parser.pointer, "Parser.parse() must leave the pointer unchanged; advancement is the responsibility of E()");
    }

//     @Test
//     void parseMultipleTokensKeepsTokenListUnchanged() throws ScanException {
//         // Two distinct tokens.
//         List<Token> tokens = new ArrayList<>();
//         tokens.add(new Token(Token.Type.LITERAL, "first"));
//         tokens.add(new Token(Token.Type.LITERAL, "second"));
//         // Keep a copy of the original size for later verification.
//         int originalSize = tokens.size();
//         Parser parser = new Parser(tokens);
//         // we are not interested in the returned Node for this test.
//         parser.parse();
//         // After parsing, the original list must be untouched.
//         assertEquals(originalSize, tokens.size(), "Parser.parse() must not modify the size of the supplied token list");
//         // Token fields are package‑private, therefore we can access them directly.
//         // Use the public accessor (getLiteral) to verify the token text.
//         assertEquals("first", tokens.get(0).getLiteral(), "First token must remain unchanged after parsing");
//         assertEquals("second", tokens.get(1).getLiteral(), "Second token must remain unchanged after parsing");
//     }
}