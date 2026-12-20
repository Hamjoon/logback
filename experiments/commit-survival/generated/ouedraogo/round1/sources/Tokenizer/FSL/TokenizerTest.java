package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class TokenizerTest {

    /** Helper that tokenizes a pattern and returns the list. */
    private List<Token> tokenize(String pattern) throws ScanException {
        Tokenizer tokenizer = new Tokenizer(pattern);
        return tokenizer.tokenize();
    }

    /** Helper that creates a literal token. */
    private Token lit(String payload) {
        return new Token(Token.Type.LITERAL, payload);
    }

    @Test
    public void testSimpleLiteral() throws Exception {
        List<Token> tokens = tokenize("plainText");
        List<Token> expected = new ArrayList<>();
        expected.add(lit("plainText"));
        assertEquals(expected, tokens);
    }

    @Test
    public void testStartToken() throws Exception {
        // pattern "${" should produce a START_TOKEN
        List<Token> tokens = tokenize("${");
        List<Token> expected = new ArrayList<>();
        expected.add(Token.START_TOKEN);
        assertEquals(expected, tokens);
    }

    @Test
    public void testEscapedDollarLiteral() throws Exception {
        // "$x" where x is not '{' should be treated as a literal "$x"
        List<Token> tokens = tokenize("$x");
        List<Token> expected = new ArrayList<>();
        expected.add(lit("$x"));
        assertEquals(expected, tokens);
    }

    @Test
    public void testLiteralCurlyLeftAndRight() throws Exception {
        List<Token> tokens = tokenize("a{b}c");
        List<Token> expected = new ArrayList<>();
        expected.add(lit("a"));
        expected.add(Token.CURLY_LEFT_TOKEN);
        expected.add(lit("b"));
        expected.add(Token.CURLY_RIGHT_TOKEN);
        expected.add(lit("c"));
        assertEquals(expected, tokens);
    }

    @Test
    public void testDefaultValueSeparator() throws Exception {
        // "foo:bar" => literal "foo", literal ":bar"
        List<Token> tokens = tokenize("foo:bar");
        List<Token> expected = new ArrayList<>();
        expected.add(lit("foo"));
        expected.add(lit(":bar"));
        assertEquals(expected, tokens);
    }

    @Test
    public void testDefaultValueWithDash() throws Exception {
        // "foo:-" => literal "foo", DEFAULT_SEP_TOKEN
        List<Token> tokens = tokenize("foo:-");
        List<Token> expected = new ArrayList<>();
        expected.add(lit("foo"));
        expected.add(Token.DEFAULT_SEP_TOKEN);
        assertEquals(expected, tokens);
    }

    @Test
    public void testDefaultValueFollowedByDollar() throws Exception {
        // "foo:$" => literal "foo", literal ":", literal "$"
        List<Token> tokens = tokenize("foo:$");
        List<Token> expected = new ArrayList<>();
        expected.add(lit("foo"));
        expected.add(lit(":"));
        expected.add(lit("$"));
        assertEquals(expected, tokens);
    }

    @Test
    public void testTrailingColonHandledAsLiteral() throws Exception {
        // "foo:" => literal "foo", literal ":"
        List<Token> tokens = tokenize("foo:");
        List<Token> expected = new ArrayList<>();
        expected.add(lit("foo"));
        expected.add(lit(":"));
        assertEquals(expected, tokens);
    }

    @Test
    public void testTrailingDollarHandledAsLiteral() throws Exception {
        // "$" => literal "$"
        List<Token> tokens = tokenize("$");
        List<Token> expected = new ArrayList<>();
        expected.add(lit("$"));
        assertEquals(expected, tokens);
    }

    @Test
    public void testComplexPatternMixingAllFeatures() throws Exception {
        // Pattern mixes literals, start token, default value, dash, and curly braces
        // Example: "pre${key:-${def}}post"
        // Expected token sequence:
        // LITERAL "pre"
        // START_TOKEN
        // LITERAL "key"
        // DEFAULT_SEP_TOKEN
        // START_TOKEN
        // LITERAL "def"
        // CURLY_RIGHT_TOKEN
        // LITERAL "post"
        List<Token> tokens = tokenize("pre${key:-${def}}post");
        List<Token> expected = new ArrayList<>();
        expected.add(lit("pre"));
        expected.add(Token.START_TOKEN);
        expected.add(lit("key"));
        expected.add(Token.DEFAULT_SEP_TOKEN);
        expected.add(Token.START_TOKEN);
        expected.add(lit("def"));
        expected.add(Token.CURLY_RIGHT_TOKEN);
        expected.add(lit("post"));
        assertEquals(expected, tokens);
    }

    @Test
    public void testMultipleConsecutiveLiteralsAndSpecials() throws Exception {
        // "a$${b:c}d"
        // Breakdown:
        // LITERAL "a"
        // LITERAL "$"
        // START_TOKEN (because of "${")
        // LITERAL "b"
        // LITERAL ":c"
        // CURLY_RIGHT_TOKEN
        // LITERAL "d"
        List<Token> tokens = tokenize("a$${b:c}d");
        List<Token> expected = new ArrayList<>();
        expected.add(lit("a"));
        expected.add(lit("$"));
        expected.add(Token.START_TOKEN);
        expected.add(lit("b"));
        expected.add(lit(":c"));
        expected.add(Token.CURLY_RIGHT_TOKEN);
        expected.add(lit("d"));
        assertEquals(expected, tokens);
    }
}
