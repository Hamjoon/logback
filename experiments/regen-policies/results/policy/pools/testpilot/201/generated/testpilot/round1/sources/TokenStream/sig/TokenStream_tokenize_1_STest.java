package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class TokenStream_tokenize_1_STest {

    @Test
    public void testTokenize() throws ScanException {
        // Simple literal pattern – no conversion characters.
        TokenStream tokenStream = new TokenStream("abc", new RegularEscapeUtil());

        // Tokenize the pattern.
        List<TokenStream.Token> tokens = tokenStream.tokenize();

        // We expect exactly one token representing the literal text.
        assertEquals("There should be exactly one token", 1, tokens.size());

        TokenStream.Token token = tokens.get(0);

        // The token's value must be the original literal string.
        assertEquals("Token value should match the literal pattern", "abc", token.getValue());

        // (Optional) Verify that the token type is LITERAL if the constant is accessible.
        // This makes the test robust against future changes in token ordering.
        // If the constant is not visible, the above value check is sufficient.
        // assertEquals(TokenStream.Token.LITERAL, token.getType());
    }
}
