package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class TokenizerTest {

    /*** 1. Public methods extracted ***/
    // public Tokenizer(String pattern)
    // public List<Token> tokenize() throws ScanException

    /*** 2. Basic test for constructor and tokenize with a simple literal ***/
    @Test
    public void testTokenizeSimpleLiteral() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("plainText");
        List<Token> tokens = tokenizer.tokenize();

        assertEquals(1, tokens.size());
        Token expected = new Token(Token.Type.LITERAL, "plainText");
        assertEquals(expected, tokens.get(0));
    }

    /*** 3. Test handling of START_TOKEN (${) ***/
    @Test
    public void testStartToken() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("${");
        List<Token> tokens = tokenizer.tokenize();

        assertEquals(1, tokens.size());
        assertEquals(Token.START_TOKEN, tokens.get(0));
    }

    /*** 4. Test handling of literal dollar when not followed by '{' ***/
    @Test
    public void testLiteralDollar() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("$x");
        List<Token> tokens = tokenizer.tokenize();

        assertEquals(1, tokens.size());
        Token expected = new Token(Token.Type.LITERAL, "$x");
        assertEquals(expected, tokens.get(0));
    }

    /*** 5. Test handling of curly braces as separate tokens ***/
    @Test
    public void testCurlyBraceTokens() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("a{b}");
        List<Token> tokens = tokenizer.tokenize();

        assertEquals(4, tokens.size());
        assertEquals(new Token(Token.Type.LITERAL, "a"), tokens.get(0));
        assertEquals(Token.CURLY_LEFT_TOKEN, tokens.get(1));
        assertEquals(new Token(Token.Type.LITERAL, "b"), tokens.get(2));
        assertEquals(Token.CURLY_RIGHT_TOKEN, tokens.get(3));
    }

    /*** 6. Test default value separator (colon followed by dash) ***/
    @Test
    public void testDefaultSeparatorToken() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("prefix:-suffix");
        List<Token> tokens = tokenizer.tokenize();

        // Expected: literal "prefix", DEFAULT_SEP_TOKEN, literal "suffix"
        assertEquals(3, tokens.size());
        assertEquals(new Token(Token.Type.LITERAL, "prefix"), tokens.get(0));
        assertEquals(Token.DEFAULT_SEP_TOKEN, tokens.get(1));
        assertEquals(new Token(Token.Type.LITERAL, "suffix"), tokens.get(2));
    }

    /*** 7. Test colon not followed by dash (treated as literal) ***/
    @Test
    public void testColonWithoutDash() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("a:b");
        List<Token> tokens = tokenizer.tokenize();

        // Expected: literal "a", literal ":b"
        assertEquals(2, tokens.size());
        assertEquals(new Token(Token.Type.LITERAL, "a"), tokens.get(0));
        assertEquals(new Token(Token.Type.LITERAL, ":b"), tokens.get(1));
    }

    /*** 8. Test trailing colon (should become part of literal) ***/
    @Test
    public void testTrailingColon() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("abc:");
        List<Token> tokens = tokenizer.tokenize();

        assertEquals(1, tokens.size());
        assertEquals(new Token(Token.Type.LITERAL, "abc:"), tokens.get(0));
    }

    /*** 9. Test trailing dollar (should become part of literal) ***/
    @Test
    public void testTrailingDollar() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("xyz$");
        List<Token> tokens = tokenizer.tokenize();

        assertEquals(1, tokens.size());
        assertEquals(new Token(Token.Type.LITERAL, "xyz$"), tokens.get(0));
    }

    /*** 10. Test empty pattern (should return empty token list) ***/
    @Test
    public void testEmptyPattern() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("");
        List<Token> tokens = tokenizer.tokenize();

        assertTrue(tokens.isEmpty());
    }

    /*** 11. Test complex mixed pattern ***/
    @Test
    public void testComplexPattern() throws ScanException {
        // pattern: "pre${inner}: -${}post"
        // Expected token sequence:
        // literal "pre"
        // START_TOKEN
        // literal "inner"
        // CURLY_RIGHT_TOKEN (because after inner there is '}')
        // literal ":"
        // DEFAULT_SEP_TOKEN (because of ":-")
        // literal "${"
        // CURLY_LEFT_TOKEN
        // literal "post"
        Tokenizer tokenizer = new Tokenizer("pre${inner}:-${}post");
        List<Token> tokens = tokenizer.tokenize();

        // Build expected list manually
        Token[] expected = new Token[]{
                new Token(Token.Type.LITERAL, "pre"),
                Token.START_TOKEN,
                new Token(Token.Type.LITERAL, "inner"),
                Token.CURLY_RIGHT_TOKEN,
                // after '}' we have ':' which starts default state, then '-'
                Token.DEFAULT_SEP_TOKEN,
                // after default separator we encounter '${' -> literal "$" + "{"? Actually the pattern continues with "${"
                // Since after processing DEFAULT_SEP_TOKEN we are in LITERAL_STATE, the next chars are '$' '{'
                // This will yield START_TOKEN followed by CURLY_LEFT_TOKEN.
                Token.START_TOKEN,
                Token.CURLY_LEFT_TOKEN,
                new Token(Token.Type.LITERAL, "post")
        };

        assertEquals(expected.length, tokens.size());
        for (int i = 0; i < expected.length; i++) {
            assertEquals("Token at index " + i + " differs", expected[i], tokens.get(i));
        }
    }

    /*** 12. Edge case: null pattern should throw NullPointerException ***/
    @Test(expected = NullPointerException.class)
    public void testNullPattern() throws ScanException {
        new Tokenizer(null);
    }

    /*** 13. Edge case: pattern that causes no tokens but internal state switches correctly ***/
    @Test
    public void testOnlySpecialChars() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("$:{-}");
        List<Token> tokens = tokenizer.tokenize();

        // Expected sequence:
        // literal "$" (because after $ not '{')
        // literal ":" (colon becomes literal after being escaped by default state handling)
        // literal "{" (curly left literal)
        // DEFAULT_SEP_TOKEN (dash after colon)
        // CURLY_RIGHT_TOKEN
        assertEquals(5, tokens.size());
        assertEquals(new Token(Token.Type.LITERAL, "$"), tokens.get(0));
        assertEquals(new Token(Token.Type.LITERAL, ":"), tokens.get(1));
        assertEquals(new Token(Token.Type.LITERAL, "{"), tokens.get(2));
        assertEquals(Token.DEFAULT_SEP_TOKEN, tokens.get(3));
        assertEquals(Token.CURLY_RIGHT_TOKEN, tokens.get(4));
    }
}
