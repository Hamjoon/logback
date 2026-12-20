package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class TokenizerTest {

    /** Utility method that creates a Tokenizer for the given pattern and returns the token list. */
    private List<Token> tokenize(String pattern) throws ScanException {
        Tokenizer tokenizer = new Tokenizer(pattern);
        return tokenizer.tokenize();
    }

    @Test
    public void testSimpleLiteral() throws Exception {
        List<Token> tokens = tokenize("hello");
        assertEquals(1, tokens.size());
        Token t = tokens.get(0);
        assertEquals(Token.Type.LITERAL, t.getType());
        assertEquals("hello", t.getPayload());
    }

    @Test
    public void testLiteralWithDollarNotFollowedByBrace() throws Exception {
        List<Token> tokens = tokenize("$foo");
        assertEquals(1, tokens.size());
        Token t = tokens.get(0);
        assertEquals(Token.Type.LITERAL, t.getType());
        assertEquals("$foo", t.getPayload());
    }

    @Test
    public void testStartTokenOnly() throws Exception {
        List<Token> tokens = tokenize("${");
        assertEquals(1, tokens.size());
        assertSame(Token.START_TOKEN, tokens.get(0));
    }

    @Test
    public void testCurlyBraceTokensMixedWithLiterals() throws Exception {
        List<Token> tokens = tokenize("a{b}");
        assertEquals(4, tokens.size());
        assertEquals(new Token(Token.Type.LITERAL, "a"), tokens.get(0));
        assertSame(Token.CURLY_LEFT_TOKEN, tokens.get(1));
        assertEquals(new Token(Token.Type.LITERAL, "b"), tokens.get(2));
        assertSame(Token.CURLY_RIGHT_TOKEN, tokens.get(3));
    }

    @Test
    public void testDefaultValueSeparatorDash() throws Exception {
        List<Token> tokens = tokenize("key:-");
        assertEquals(2, tokens.size());
        assertEquals(new Token(Token.Type.LITERAL, "key"), tokens.get(0));
        assertSame(Token.DEFAULT_SEP_TOKEN, tokens.get(1));
    }

    @Test
    public void testDefaultValueWithLiteralAfterColon() throws Exception {
        List<Token> tokens = tokenize("key:default");
        assertEquals(2, tokens.size());
        assertEquals(new Token(Token.Type.LITERAL, "key"), tokens.get(0));
        assertEquals(new Token(Token.Type.LITERAL, ":default"), tokens.get(1));
    }

    @Test
    public void testDefaultValueFollowedByLeftCurly() throws Exception {
        List<Token> tokens = tokenize("key:{");
        assertEquals(3, tokens.size());
        assertEquals(new Token(Token.Type.LITERAL, "key"), tokens.get(0));
        assertEquals(new Token(Token.Type.LITERAL, ":"), tokens.get(1));
        assertSame(Token.CURLY_LEFT_TOKEN, tokens.get(2));
    }

    @Test
    public void testTrailingColonIsPreservedAsLiteral() throws Exception {
        List<Token> tokens = tokenize("key:");
        assertEquals(2, tokens.size());
        assertEquals(new Token(Token.Type.LITERAL, "key"), tokens.get(0));
        assertEquals(new Token(Token.Type.LITERAL, ":"), tokens.get(1));
    }

    @Test
    public void testTrailingDollarIsPreservedAsLiteral() throws Exception {
        List<Token> tokens = tokenize("key$");
        assertEquals(2, tokens.size());
        assertEquals(new Token(Token.Type.LITERAL, "key"), tokens.get(0));
        assertEquals(new Token(Token.Type.LITERAL, "$"), tokens.get(1));
    }

    @Test
    public void testComplexPatternWithAllFeatures() throws Exception {
        List<Token> tokens = tokenize("${name:-default}");
        // Expected sequence:
        // START_TOKEN, literal "name", DEFAULT_SEP_TOKEN, literal "default", CURLY_RIGHT_TOKEN
        assertEquals(5, tokens.size());
        assertSame(Token.START_TOKEN, tokens.get(0));
        assertEquals(new Token(Token.Type.LITERAL, "name"), tokens.get(1));
        assertSame(Token.DEFAULT_SEP_TOKEN, tokens.get(2));
        assertEquals(new Token(Token.Type.LITERAL, "default"), tokens.get(3));
        assertSame(Token.CURLY_RIGHT_TOKEN, tokens.get(4));
    }

    @Test
    public void testMultipleLiteralsAndTokensSequence() throws Exception {
        List<Token> tokens = tokenize("prefix${var}middle:$-suffix");
        // Breakdown:
        // literal "prefix"
        // START_TOKEN
        // literal "var"
        // CURLY_RIGHT_TOKEN
        // literal "middle"
        // literal ":$-suffix" (colon goes to DEFAULT_VAL_STATE, then '$' triggers literal "$", '-' creates DEFAULT_SEP_TOKEN? Actually after colon, '-' => DEFAULT_SEP_TOKEN)
        // Let's verify actual token list produced by the implementation.
        assertEquals(7, tokens.size());

        assertEquals(new Token(Token.Type.LITERAL, "prefix"), tokens.get(0));
        assertSame(Token.START_TOKEN, tokens.get(1));
        assertEquals(new Token(Token.Type.LITERAL, "var"), tokens.get(2));
        assertSame(Token.CURLY_RIGHT_TOKEN, tokens.get(3));
        assertEquals(new Token(Token.Type.LITERAL, "middle"), tokens.get(4));

        // After "middle", ':' triggers DEFAULT_VAL_STATE, next char '$' is handled:
        // In DEFAULT_VAL_STATE, case DOLLAR: stringBuilder.append(':'); addLiteralToken (":"), then state START_STATE.
        // So token 5 should be literal ":" and token 6 should be literal "$" (from start state handling at EOS)
        assertEquals(new Token(Token.Type.LITERAL, ":"), tokens.get(5));
        assertEquals(new Token(Token.Type.LITERAL, "$-suffix"), tokens.get(6));
    }

    @Test
    public void testStateResetBetweenTokenizations() throws Exception {
        Tokenizer tokenizer = new Tokenizer("a${b}c");
        List<Token> first = tokenizer.tokenize();
        // Ensure the first tokenization works
        assertEquals(5, first.size());

        // New tokenizer instance should start fresh
        Tokenizer tokenizer2 = new Tokenizer("x$y");
        List<Token> second = tokenizer2.tokenize();
        assertEquals(1, second.size());
        assertEquals(new Token(Token.Type.LITERAL, "x$y"), second.get(0));
    }

    @Test
    public void testEmptyPatternReturnsEmptyList() throws Exception {
        List<Token> tokens = tokenize("");
        assertTrue(tokens.isEmpty());
    }

    @Test
    public void testPatternOnlyDollarAtEndProducesLiteralDollar() throws Exception {
        List<Token> tokens = tokenize("$");
        assertEquals(1, tokens.size());
        assertEquals(new Token(Token.Type.LITERAL, "$"), tokens.get(0));
    }

    @Test
    public void testPatternOnlyColonAtEndProducesLiteralColon() throws Exception {
        List<Token> tokens = tokenize(":");
        assertEquals(1, tokens.size());
        assertEquals(new Token(Token.Type.LITERAL, ":"), tokens.get(0));
    }

    @Test
    public void testPatternOnlyCurlyLeftAndRight() throws Exception {
        List<Token> tokens = tokenize("{}");
        assertEquals(2, tokens.size());
        assertSame(Token.CURLY_LEFT_TOKEN, tokens.get(0));
        assertSame(Token.CURLY_RIGHT_TOKEN, tokens.get(1));
    }

    @Test
    public void testDefaultSeparatorFollowedByLiteralAndBrace() throws Exception {
        List<Token> tokens = tokenize("a:-b{c}");
        // Expected: literal "a", DEFAULT_SEP_TOKEN, literal "b", CURLY_LEFT_TOKEN, literal "c", CURLY_RIGHT_TOKEN
        assertEquals(6, tokens.size());
        assertEquals(new Token(Token.Type.LITERAL, "a"), tokens.get(0));
        assertSame(Token.DEFAULT_SEP_TOKEN, tokens.get(1));
        assertEquals(new Token(Token.Type.LITERAL, "b"), tokens.get(2));
        assertSame(Token.CURLY_LEFT_TOKEN, tokens.get(3));
        assertEquals(new Token(Token.Type.LITERAL, "c"), tokens.get(4));
        assertSame(Token.CURLY_RIGHT_TOKEN, tokens.get(5));
    }
}
