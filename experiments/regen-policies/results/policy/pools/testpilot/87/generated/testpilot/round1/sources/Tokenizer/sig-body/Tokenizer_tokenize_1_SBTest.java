package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class Tokenizer_tokenize_1_SBTest {

    @Test
    public void testTokenize() throws ScanException {
        // 1. Simple literal pattern – should yield a single LITERAL token
        Tokenizer literalTokenizer = new Tokenizer("abc");
        List<Tokenizer.Token> literalTokens = literalTokenizer.tokenize();

        assertEquals("Expected exactly one token for a pure literal pattern", 1, literalTokens.size());
        Tokenizer.Token literalToken = literalTokens.get(0);
        assertEquals("Token type should be LITERAL_TOKEN", Tokenizer.Token.LITERAL_TOKEN, literalToken.getType());
        assertEquals("Token value should match the input literal", "abc", literalToken.getValue());

        // 2. Mixed pattern with a variable – should yield literal, start, and literal tokens
        Tokenizer mixedTokenizer = new Tokenizer("x${y}z");
        List<Tokenizer.Token> mixedTokens = mixedTokenizer.tokenize();

        assertEquals("Expected three tokens for pattern with a variable", 3, mixedTokens.size());

        Tokenizer.Token first = mixedTokens.get(0);
        assertEquals("First token must be a literal", Tokenizer.Token.LITERAL_TOKEN, first.getType());
        assertEquals("First token value", "x", first.getValue());

        Tokenizer.Token second = mixedTokens.get(1);
        assertEquals("Second token must be a start token (variable)", Tokenizer.Token.START_TOKEN, second.getType());
        assertEquals("Second token value (variable name)", "y", second.getValue());

        Tokenizer.Token third = mixedTokens.get(2);
        assertEquals("Third token must be a literal", Tokenizer.Token.LITERAL_TOKEN, third.getType());
        assertEquals("Third token value", "z", third.getValue());

        // 3. Edge case – trailing '$' should be treated as a literal according to LOGBACK-1149
        Tokenizer trailingDollarTokenizer = new Tokenizer("foo$");
        List<Tokenizer.Token> trailingTokens = trailingDollarTokenizer.tokenize();

        assertEquals("Trailing '$' should result in a single literal token", 1, trailingTokens.size());
        Tokenizer.Token trailing = trailingTokens.get(0);
        assertEquals("Token type should be LITERAL_TOKEN", Tokenizer.Token.LITERAL_TOKEN, trailing.getType());
        assertEquals("Token value should contain the trailing dollar sign", "foo" + CoreConstants.DOLLAR, trailing.getValue());
    }
}
