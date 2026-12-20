package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TokenizerTest {

    private void assertTokens(String pattern, Token... expected) throws ScanException {
        Tokenizer tokenizer = new Tokenizer(pattern);
        List<Token> actual = tokenizer.tokenize();
        assertThat("Token count for pattern \"" + pattern + "\"", actual, hasSize(expected.length));
        for (int i = 0; i < expected.length; i++) {
            assertEquals("Token " + i + " mismatch for pattern \"" + pattern + "\"",
                    expected[i], actual.get(i));
        }
    }

    @Test
    public void testEmptyPatternProducesNoTokens() throws ScanException {
        assertTokens("", new Token[0]);
    }

    @Test
    public void testLiteralOnly() throws ScanException {
        assertTokens("abc", new Token(Token.Type.LITERAL, "abc"));
    }

    @Test
    public void testStartToken() throws ScanException {
        assertTokens("${", Token.START_TOKEN);
    }

    @Test
    public void testDollarNonBraceIsLiteral() throws ScanException {
        assertTokens("$x", new Token(Token.Type.LITERAL, "$x"));
    }

    @Test
    public void testCurlyLeftLiteral() throws ScanException {
        assertTokens("a{b",
                new Token(Token.Type.LITERAL, "a"),
                Token.CURLY_LEFT_TOKEN,
                new Token(Token.Type.LITERAL, "b"));
    }

    @Test
    public void testCurlyRightLiteral() throws ScanException {
        assertTokens("a}b",
                new Token(Token.Type.LITERAL, "a"),
                Token.CURLY_RIGHT_TOKEN,
                new Token(Token.Type.LITERAL, "b"));
    }

    @Test
    public void testSingleColonIsLiteral() throws ScanException {
        assertTokens(":", new Token(Token.Type.LITERAL, ":"));
    }

    @Test
    public void testColonDashProducesDefaultSep() throws ScanException {
        assertTokens(":-", Token.DEFAULT_SEP_TOKEN);
    }

    @Test
    public void testColonDollarSequence() throws ScanException {
        assertTokens(":$",
                new Token(Token.Type.LITERAL, ":"),
                new Token(Token.Type.LITERAL, "$"));
    }

    @Test
    public void testColonCurlyLeftSequence() throws ScanException {
        assertTokens(":{",
                new Token(Token.Type.LITERAL, ":"),
                Token.CURLY_LEFT_TOKEN);
    }

    @Test
    public void testTrailingDollarIsLiteral() throws ScanException {
        assertTokens("$", new Token(Token.Type.LITERAL, "$"));
    }

    @Test
    public void testComplexPatternWithDefaultValue() throws ScanException {
        assertTokens("${name:-default}",
                Token.START_TOKEN,
                new Token(Token.Type.LITERAL, "name"),
                Token.DEFAULT_SEP_TOKEN,
                new Token(Token.Type.LITERAL, "default"),
                Token.CURLY_RIGHT_TOKEN);
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorRejectsNullPattern() {
        new Tokenizer(null);
    }
}
