package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class TokenStream_tokenize_1_SBTest {

    @Test
    public void testTokenize() throws ScanException {
        // Pattern contains a literal part followed by a simple keyword (%msg)
        String pattern = "Hello %msg";

        // TokenStream has a public constructor that accepts the pattern string.
        TokenStream tokenStream = new TokenStream(pattern);

        // Invoke the method under test
        List<Token> tokens = tokenStream.tokenize();

        // The TokenStream implementation appends an EOF token at the end of the list.
        // Remove it (if present) so that the test focuses only on the meaningful tokens.
        if (!tokens.isEmpty() && tokens.get(tokens.size() - 1).getType() == Token.EOF) {
            tokens = tokens.subList(0, tokens.size() - 1);
        }

        // Verify that we get exactly two meaningful tokens: a literal and a simple keyword
        assertEquals("Expected exactly two tokens (excluding EOF)", 2, tokens.size());

        // First token – literal
        Token literalToken = tokens.get(0);
        assertEquals("First token should be a literal", Token.LITERAL, literalToken.getType());
        assertEquals("Literal token value is incorrect", "Hello ", literalToken.getValue());

        // Second token – simple keyword (msg)
        Token keywordToken = tokens.get(1);
        assertEquals("Second token should be a simple keyword", Token.SIMPLE_KEYWORD, keywordToken.getType());
        assertEquals("Keyword token value is incorrect", "msg", keywordToken.getValue());
    }
}
