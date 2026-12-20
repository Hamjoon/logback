package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.ScanException;
import org.junit.jupiter.api.*;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Parser_parse_2_Test {

    @Test
    void parseReturnsNullWhenTokenListIsEmpty() throws ScanException {
        // GIVEN an empty token list (the same situation that Tokenizer would
        // produce for an empty input string)
        List<Token> emptyList = new ArrayList<>();
        // WHEN a Parser is created with that list and parse() is invoked
        Parser parser = new Parser(emptyList);
        Node result = parser.parse();
        // THEN the result must be null (no nodes to produce)
        assertNull(result, "Parser should return null for an empty token list");
    }

    @Test
    void parseLiteralOnly() throws ScanException {
        // GIVEN a simple literal string without any special characters
        Tokenizer tokenizer = new Tokenizer("simple");
        List<Token> tokens = tokenizer.tokenize();
        // WHEN parsing
        Parser parser = new Parser(tokens);
        Node node = parser.parse();
        // THEN the node chain should consist of a single LITERAL node
        Node expected = new Node(Node.Type.LITERAL, "simple");
        assertEquals(expected, node);
    }

    @Test
    void parseVariableWithEmptyDefault() throws ScanException {
        // GIVEN a variable expression that contains an empty default part
        Tokenizer tokenizer = new Tokenizer("${var:-}");
        List<Token> tokens = tokenizer.tokenize();
        // WHEN parsing
        Parser parser = new Parser(tokens);
        Node node = parser.parse();
        // THEN the resulting node should represent a VARIABLE whose
        // defaultPart is an empty literal
        Node expected = new Node(Node.Type.VARIABLE, new Node(Node.Type.LITERAL, "var"));
        expected.defaultPart = new Node(Node.Type.LITERAL, "");
        assertEquals(expected, node);
    }

    @Test
    void parseDefaultSeparatorOutsideVariableIsTreatedAsLiteral() throws ScanException {
        // GIVEN a string where the default separator ":-" appears outside a variable
        Tokenizer tokenizer = new Tokenizer("{a:-b}");
        List<Token> tokens = tokenizer.tokenize();
        // WHEN parsing
        Parser parser = new Parser(tokens);
        Node node = parser.parse();
        // THEN the whole input is interpreted as a sequence of literal nodes
        Node expected = new Node(Node.Type.LITERAL, "{");
        Node t = expected.next = new Node(Node.Type.LITERAL, "a");
        t = t.next = new Node(Node.Type.LITERAL, ":-");
        t = t.next = new Node(Node.Type.LITERAL, "b");
        t = t.next = new Node(Node.Type.LITERAL, "}");
        assertEquals(expected, node);
    }

    @Test
    void parseLiteralContainingAccolades() throws ScanException {
        // GIVEN a literal that contains curly braces which are not part of a variable
        Tokenizer tokenizer = new Tokenizer("%x{a}");
        List<Token> tokens = tokenizer.tokenize();
        // WHEN parsing
        Parser parser = new Parser(tokens);
        Node node = parser.parse();
        // THEN each character segment that is not a variable is emitted as a LITERAL node
        Node expected = new Node(Node.Type.LITERAL, "%x");
        Node t = expected.next = new Node(Node.Type.LITERAL, "{");
        t = t.next = new Node(Node.Type.LITERAL, "a");
        t = t.next = new Node(Node.Type.LITERAL, "}");
        assertEquals(expected, node);
    }

    @Test
    void parseReturnsNullWhenTokenListIsNull() throws ScanException {
        // GIVEN a Parser constructed with a null token list
        Parser parser = new Parser(null);
        // WHEN parse() is invoked
        Node result = parser.parse();
        // THEN the result must be null (the parser should handle a null list gracefully)
        assertNull(result, "Parser should return null when its tokenList field is null");
    }
}
