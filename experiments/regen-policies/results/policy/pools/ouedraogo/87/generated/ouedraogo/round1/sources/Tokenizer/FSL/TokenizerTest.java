package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class TokenizerTest {

    /** Helper to assert that two token lists are equal. */
    private void assertTokensEqual(List<Token> actual, Token... expected) {
        assertEquals("Token list size differs", expected.length, actual.size());
        for (int i = 0; i < expected.length; i++) {
            assertEquals("Token at index " + i + " differs", expected[i], actual.get(i));
        }
    }

    @Test
    public void testEmptyPatternProducesNoTokens() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("");
        List<Token> tokens = tokenizer.tokenize();
        assertTrue("Expected empty token list for empty pattern", tokens.isEmpty());
    }

    @Test
    public void testLiteralOnly() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("plainText");
        List<Token> tokens = tokenizer.tokenize();
        assertTokensEqual(tokens, new Token(Token.Type.LITERAL, "plainText"));
    }

    @Test
    public void testSimpleStartToken() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("${");
        List<Token> tokens = tokenizer.tokenize();
        assertTokensEqual(tokens, Token.START_TOKEN);
    }

    @Test
    public void testStartTokenWithLiteralInside() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("${foo}");
        List<Token> tokens = tokenizer.tokenize();
        assertTokensEqual(tokens,
                Token.START_TOKEN,
                new Token(Token.Type.LITERAL, "foo"),
                Token.CURLY_RIGHT_TOKEN);
    }

    @Test
    public void testEscapedDollarIsLiteral() throws ScanException {
        // "$f" should become a literal "$f"
        Tokenizer tokenizer = new Tokenizer("$f");
        List<Token> tokens = tokenizer.tokenize();
        assertTokensEqual(tokens, new Token(Token.Type.LITERAL, "$f"));
    }

    @Test
    public void testCurlyBraceTokensWithoutDefaultValue() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("a{b}");
        List<Token> tokens = tokenizer.tokenize();
        assertTokensEqual(tokens,
                new Token(Token.Type.LITERAL, "a"),
                Token.CURLY_LEFT_TOKEN,
                new Token(Token.Type.LITERAL, "b"),
                Token.CURLY_RIGHT_TOKEN);
    }

    @Test
    public void testDefaultValueSeparatorToken() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("foo:-");
        List<Token> tokens = tokenizer.tokenize();
        assertTokensEqual(tokens,
                new Token(Token.Type.LITERAL, "foo"),
                Token.DEFAULT_SEP_TOKEN);
    }

    @Test
    public void testDefaultValueWithLiteralAfterColon() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("foo:bar");
        List<Token> tokens = tokenizer.tokenize();
        // Expected: literal "foo" and literal ":bar"
        assertTokensEqual(tokens,
                new Token(Token.Type.LITERAL, "foo"),
                new Token(Token.Type.LITERAL, ":bar"));
    }

    @Test
    public void testDefaultValueTrailingColonBecomesLiteral() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("foo:");
        List<Token> tokens = tokenizer.tokenize();
        // The trailing colon is turned into a literal token.
        assertTokensEqual(tokens,
                new Token(Token.Type.LITERAL, "foo:"));
    }

    @Test
    public void testDefaultValueFollowedByDollar() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("foo:$");
        List<Token> tokens = tokenizer.tokenize();
        // After ':' we get a literal ':' token, then a literal '$' token.
        assertTokensEqual(tokens,
                new Token(Token.Type.LITERAL, "foo"),
                new Token(Token.Type.LITERAL, ":"),
                new Token(Token.Type.LITERAL, "$"));
    }

    @Test
    public void testDefaultValueFollowedByCurlyLeft() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("foo:{");
        List<Token> tokens = tokenizer.tokenize();
        // ':' becomes a literal, then a CURLY_LEFT_TOKEN.
        assertTokensEqual(tokens,
                new Token(Token.Type.LITERAL, "foo"),
                new Token(Token.Type.LITERAL, ":"),
                Token.CURLY_LEFT_TOKEN);
    }

    @Test
    public void testTrailingDollarBecomesLiteral() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("foo$");
        List<Token> tokens = tokenizer.tokenize();
        // "foo" literal and "$" literal.
        assertTokensEqual(tokens,
                new Token(Token.Type.LITERAL, "foo"),
                new Token(Token.Type.LITERAL, "$"));
    }

    @Test
    public void testComplexPatternMixingAllFeatures() throws ScanException {
        // Pattern: "pre${inner:default}mid:-post$"
        // Explanation:
        //  - "pre" literal
        //  - START_TOKEN, literal "inner", DEFAULT_SEP_TOKEN (because of ":default" after colon dash)
        //  - literal "mid"
        //  - DEFAULT_SEP_TOKEN (because of ":-")
        //  - literal "post"
        //  - trailing "$" literal
        String pattern = "pre${inner:default}mid:-post$";
        Tokenizer tokenizer = new Tokenizer(pattern);
        List<Token> tokens = tokenizer.tokenize();

        assertTokensEqual(tokens,
                new Token(Token.Type.LITERAL, "pre"),
                Token.START_TOKEN,
                new Token(Token.Type.LITERAL, "inner"),
                Token.DEFAULT_SEP_TOKEN,
                new Token(Token.Type.LITERAL, "default"),
                Token.CURLY_RIGHT_TOKEN,
                new Token(Token.Type.LITERAL, "mid"),
                Token.DEFAULT_SEP_TOKEN,
                new Token(Token.Type.LITERAL, "post"),
                new Token(Token.Type.LITERAL, "$"));
    }

    @Test
    public void testMultipleConsecutiveColonsAndDashes() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("a:b-c");
        List<Token> tokens = tokenizer.tokenize();
        // "a" literal, then default state on ':' with 'b' => literal ":b"
        // then '-' after that is just a normal character (since we are back in LITERAL_STATE)
        // finally "c" literal.
        assertTokensEqual(tokens,
                new Token(Token.Type.LITERAL, "a"),
                new Token(Token.Type.LITERAL, ":b-c"));
    }

    @Test
    public void testStateRecoveryAfterDefaultValue() throws ScanException {
        // After a default value separator, parser must return to LITERAL_STATE.
        Tokenizer tokenizer = new Tokenizer("x:-y");
        List<Token> tokens = tokenizer.tokenize();
        // Expected: literal "x", DEFAULT_SEP_TOKEN, literal "y"
        assertTokensEqual(tokens,
                new Token(Token.Type.LITERAL, "x"),
                Token.DEFAULT_SEP_TOKEN,
                new Token(Token.Type.LITERAL, "y"));
    }
}
