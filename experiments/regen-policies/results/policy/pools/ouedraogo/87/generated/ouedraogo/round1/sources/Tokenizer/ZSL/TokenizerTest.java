package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class TokenizerTest {

    /** Helper that creates a Tokenizer and returns the token list. */
    private List<Token> tokenize(String pattern) throws ScanException {
        Tokenizer tokenizer = new Tokenizer(pattern);
        return tokenizer.tokenize();
    }

    /** Helper that creates a literal token. */
    private Token literal(String text) {
        return new Token(Token.Type.LITERAL, text);
    }

    @Test
    public void testEmptyPatternProducesNoTokens() throws ScanException {
        List<Token> tokens = tokenize("");
        assertTrue("Empty pattern should yield an empty token list", tokens.isEmpty());
    }

    @Test
    public void testSimpleLiteral() throws ScanException {
        List<Token> tokens = tokenize("abc");
        assertEquals(Arrays.asList(literal("abc")), tokens);
    }

    @Test
    public void testLiteralWithEscapedDollar() throws ScanException {
        // "$a" should be treated as a literal "$a" because the character after $ is not '{'
        List<Token> tokens = tokenize("$a");
        assertEquals(Arrays.asList(literal("$a")), tokens);
    }

    @Test
    public void testVariableStartToken() throws ScanException {
        // "${" should produce only the START_TOKEN
        List<Token> tokens = tokenize("${");
        assertEquals(Arrays.asList(Token.START_TOKEN), tokens);
    }

    @Test
    public void testCurlyLeftAndRightTokens() throws ScanException {
        List<Token> tokens = tokenize("{foo}");
        // Expected: CURLY_LEFT_TOKEN, literal "foo", CURLY_RIGHT_TOKEN
        List<Token> expected = Arrays.asList(
                Token.CURLY_LEFT_TOKEN,
                literal("foo"),
                Token.CURLY_RIGHT_TOKEN
        );
        assertEquals(expected, tokens);
    }

    @Test
    public void testTrailingDollarIsLiteral() throws ScanException {
        // "a$" -> literal "a", literal "$"
        List<Token> tokens = tokenize("a$");
        List<Token> expected = Arrays.asList(
                literal("a"),
                literal("$")
        );
        assertEquals(expected, tokens);
    }

    @Test
    public void testTrailingColonIsLiteral() throws ScanException {
        // "a:" -> literal "a", literal ":"
        List<Token> tokens = tokenize("a:");
        List<Token> expected = Arrays.asList(
                literal("a"),
                literal(":")
        );
        assertEquals(expected, tokens);
    }

    @Test
    public void testDefaultSeparatorToken() throws ScanException {
        // "a:-" -> literal "a", DEFAULT_SEP_TOKEN
        List<Token> tokens = tokenize("a:-");
        List<Token> expected = Arrays.asList(
                literal("a"),
                Token.DEFAULT_SEP_TOKEN
        );
        assertEquals(expected, tokens);
    }

    @Test
    public void testDefaultValueStateWithDollar() throws ScanException {
        // "a:$b" -> literal "a", literal ":", literal "$b"
        List<Token> tokens = tokenize("a:$b");
        List<Token> expected = Arrays.asList(
                literal("a"),
                literal(":"),
                literal("$b")
        );
        assertEquals(expected, tokens);
    }

    @Test
    public void testDefaultValueStateWithCurlyLeft() throws ScanException {
        // "a:{" -> literal "a", literal ":", CURLY_LEFT_TOKEN
        List<Token> tokens = tokenize("a:{");
        List<Token> expected = Arrays.asList(
                literal("a"),
                literal(":"),
                Token.CURLY_LEFT_TOKEN
        );
        assertEquals(expected, tokens);
    }

    @Test
    public void testComplexPatternWithDefaultSeparator() throws ScanException {
        // Pattern: "${name:-default}"
        // Expected token sequence:
        // START_TOKEN, literal "name", DEFAULT_SEP_TOKEN, literal "default", CURLY_RIGHT_TOKEN
        List<Token> tokens = tokenize("${name:-default}");
        List<Token> expected = Arrays.asList(
                Token.START_TOKEN,
                literal("name"),
                Token.DEFAULT_SEP_TOKEN,
                literal("default"),
                Token.CURLY_RIGHT_TOKEN
        );
        assertEquals(expected, tokens);
    }

    @Test
    public void testMixedLiteralsAndSpecialTokens() throws ScanException {
        // Pattern: "pre${var}mid:post"
        // Expected:
        // literal "pre", START_TOKEN, literal "var", CURLY_RIGHT_TOKEN,
        // literal "mid", literal ":", literal "post"
        List<Token> tokens = tokenize("pre${var}mid:post");
        List<Token> expected = Arrays.asList(
                literal("pre"),
                Token.START_TOKEN,
                literal("var"),
                Token.CURLY_RIGHT_TOKEN,
                literal("mid"),
                literal(":"),
                literal("post")
        );
        assertEquals(expected, tokens);
    }

    @Test
    public void testColonFollowedByNonSpecialCharacter() throws ScanException {
        // "a:b" -> literal "a", literal ":b"
        List<Token> tokens = tokenize("a:b");
        List<Token> expected = Arrays.asList(
                literal("a"),
                literal(":b")
        );
        assertEquals(expected, tokens);
    }

    @Test
    public void testMultipleConsecutiveLiteralsAndTokens() throws ScanException {
        // Pattern: "$${}:-"
        // Breakdown:
        // 1st '$' + next '$' => literal "$$"
        // '{' => CURLY_LEFT_TOKEN
        // '}' => CURLY_RIGHT_TOKEN
        // ':' => literal ":"
        // '-' => DEFAULT_SEP_TOKEN
        List<Token> tokens = tokenize("$${}:-");
        List<Token> expected = Arrays.asList(
                literal("$$"),
                Token.CURLY_LEFT_TOKEN,
                Token.CURLY_RIGHT_TOKEN,
                literal(":"),
                Token.DEFAULT_SEP_TOKEN
        );
        assertEquals(expected, tokens);
    }

    @Test
    public void testStateRecoveryAfterDefaultValueSeparator() throws ScanException {
        // "x:-y"
        // Expected: literal "x", DEFAULT_SEP_TOKEN, literal "y"
        List<Token> tokens = tokenize("x:-y");
        List<Token> expected = Arrays.asList(
                literal("x"),
                Token.DEFAULT_SEP_TOKEN,
                literal("y")
        );
        assertEquals(expected, tokens);
    }

    @Test
    public void testColonAtEndWithNoDefaultValue() throws ScanException {
        // "foo:" -> literal "foo", literal ":"
        List<Token> tokens = tokenize("foo:");
        List<Token> expected = Arrays.asList(
                literal("foo"),
                literal(":")
        );
        assertEquals(expected, tokens);
    }

    @Test
    public void testVariableStartFollowedByNonBrace() throws ScanException {
        // "$x" -> literal "$x"
        List<Token> tokens = tokenize("$x");
        List<Token> expected = Arrays.asList(literal("$x"));
        assertEquals(expected, tokens);
    }

    @Test
    public void testCurlyRightWithoutMatchingLeft() throws ScanException {
        // "}" -> CURLY_RIGHT_TOKEN
        List<Token> tokens = tokenize("}");
        List<Token> expected = Arrays.asList(Token.CURLY_RIGHT_TOKEN);
        assertEquals(expected, tokens);
    }

    @Test
    public void testMultipleDefaultSeparators() throws ScanException {
        // "a:-b:-c"
        // Expected: literal "a", DEFAULT_SEP_TOKEN, literal "b", DEFAULT_SEP_TOKEN, literal "c"
        List<Token> tokens = tokenize("a:-b:-c");
        List<Token> expected = Arrays.asList(
                literal("a"),
                Token.DEFAULT_SEP_TOKEN,
                literal("b"),
                Token.DEFAULT_SEP_TOKEN,
                literal("c")
        );
        assertEquals(expected, tokens);
    }
}
