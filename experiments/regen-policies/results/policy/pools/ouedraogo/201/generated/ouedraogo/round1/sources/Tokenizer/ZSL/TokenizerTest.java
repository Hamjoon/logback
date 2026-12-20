package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class TokenizerTest {

    /** Helper to compare two token lists using equals defined in Token. */
    private void assertTokenListsEqual(List<Token> expected, List<Token> actual) {
        assertEquals("Token list size differs", expected.size(), actual.size());
        for (int i = 0; i < expected.size(); i++) {
            assertEquals("Token at index " + i + " differs", expected.get(i), actual.get(i));
        }
    }

    @Test
    public void testSimpleLiteral() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("abc");
        List<Token> tokens = tokenizer.tokenize();

        List<Token> expected = Arrays.asList(
                new Token(Token.Type.LITERAL, "abc")
        );

        assertTokenListsEqual(expected, tokens);
    }

    @Test
    public void testDollarStartToken() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("${");
        List<Token> tokens = tokenizer.tokenize();

        List<Token> expected = Arrays.asList(
                Token.START_TOKEN
        );

        assertTokenListsEqual(expected, tokens);
    }

    @Test
    public void testEscapedDollarLiteral() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("$a");
        List<Token> tokens = tokenizer.tokenize();

        List<Token> expected = Arrays.asList(
                new Token(Token.Type.LITERAL, "$a")
        );

        assertTokenListsEqual(expected, tokens);
    }

    @Test
    public void testCurlyLeftToken() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("a{b");
        List<Token> tokens = tokenizer.tokenize();

        List<Token> expected = Arrays.asList(
                new Token(Token.Type.LITERAL, "a"),
                Token.CURLY_LEFT_TOKEN,
                new Token(Token.Type.LITERAL, "b")
        );

        assertTokenListsEqual(expected, tokens);
    }

    @Test
    public void testCurlyRightToken() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("x}y");
        List<Token> tokens = tokenizer.tokenize();

        List<Token> expected = Arrays.asList(
                new Token(Token.Type.LITERAL, "x"),
                Token.CURLY_RIGHT_TOKEN,
                new Token(Token.Type.LITERAL, "y")
        );

        assertTokenListsEqual(expected, tokens);
    }

    @Test
    public void testDefaultSeparatorDash() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("a:-b");
        List<Token> tokens = tokenizer.tokenize();

        List<Token> expected = Arrays.asList(
                new Token(Token.Type.LITERAL, "a"),
                Token.DEFAULT_SEP_TOKEN,
                new Token(Token.Type.LITERAL, "b")
        );

        assertTokenListsEqual(expected, tokens);
    }

    @Test
    public void testDefaultValueWithDollarAfterColon() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("a:$x");
        List<Token> tokens = tokenizer.tokenize();

        List<Token> expected = Arrays.asList(
                new Token(Token.Type.LITERAL, "a"),
                new Token(Token.Type.LITERAL, ":"),   // colon becomes a literal
                new Token(Token.Type.LITERAL, "$x")
        );

        assertTokenListsEqual(expected, tokens);
    }

    @Test
    public void testDefaultValueWithCurlyLeftAfterColon() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("a:{");
        List<Token> tokens = tokenizer.tokenize();

        List<Token> expected = Arrays.asList(
                new Token(Token.Type.LITERAL, "a"),
                new Token(Token.Type.LITERAL, ":"),   // colon literal
                Token.CURLY_LEFT_TOKEN
        );

        assertTokenListsEqual(expected, tokens);
    }

    @Test
    public void testDefaultValueWithOtherChar() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("a:bc");
        List<Token> tokens = tokenizer.tokenize();

        List<Token> expected = Arrays.asList(
                new Token(Token.Type.LITERAL, "a"),
                new Token(Token.Type.LITERAL, ":bc")
        );

        assertTokenListsEqual(expected, tokens);
    }

    @Test
    public void testTrailingColon() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("abc:");
        List<Token> tokens = tokenizer.tokenize();

        List<Token> expected = Arrays.asList(
                new Token(Token.Type.LITERAL, "abc"),
                new Token(Token.Type.LITERAL, ":")
        );

        assertTokenListsEqual(expected, tokens);
    }

    @Test
    public void testTrailingDollar() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("abc$");
        List<Token> tokens = tokenizer.tokenize();

        List<Token> expected = Arrays.asList(
                new Token(Token.Type.LITERAL, "abc"),
                new Token(Token.Type.LITERAL, "$")
        );

        assertTokenListsEqual(expected, tokens);
    }

    @Test
    public void testComplexPattern() throws ScanException {
        // Pattern: pre${var:-default}mid:${suffix}
        Tokenizer tokenizer = new Tokenizer("pre${var:-default}mid:${suffix}");
        List<Token> tokens = tokenizer.tokenize();

        List<Token> expected = Arrays.asList(
                new Token(Token.Type.LITERAL, "pre"),
                Token.START_TOKEN,
                new Token(Token.Type.LITERAL, "var"),
                Token.DEFAULT_SEP_TOKEN,
                new Token(Token.Type.LITERAL, "default"),
                Token.CURLY_RIGHT_TOKEN,
                new Token(Token.Type.LITERAL, "mid"),
                new Token(Token.Type.LITERAL, ":"),          // colon before $ becomes literal
                Token.START_TOKEN,
                new Token(Token.Type.LITERAL, "suffix"),
                Token.CURLY_RIGHT_TOKEN
        );

        assertTokenListsEqual(expected, tokens);
    }

    @Test
    public void testMultipleConsecutiveLiteralsAndTokens() throws ScanException {
        // Pattern mixes literals, start token, default separator and curly tokens
        Tokenizer tokenizer = new Tokenizer("x${y}-${z}::${a:b}");
        List<Token> tokens = tokenizer.tokenize();

        List<Token> expected = Arrays.asList(
                new Token(Token.Type.LITERAL, "x"),
                Token.START_TOKEN,
                new Token(Token.Type.LITERAL, "y"),
                Token.CURLY_RIGHT_TOKEN,
                new Token(Token.Type.LITERAL, "-"),
                Token.CURLY_LEFT_TOKEN,
                new Token(Token.Type.LITERAL, "z"),
                Token.CURLY_RIGHT_TOKEN,
                new Token(Token.Type.LITERAL, ":"),
                new Token(Token.Type.LITERAL, ":"),          // second colon is a literal (default state with no special char)
                Token.START_TOKEN,
                new Token(Token.Type.LITERAL, "a"),
                new Token(Token.Type.LITERAL, ":b")        // ':' followed by 'b' becomes literal ":b"
        );

        assertTokenListsEqual(expected, tokens);
    }
}
