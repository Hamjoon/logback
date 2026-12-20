package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionTokenizer_tokenize_1_STest {

    @Test
    public void testTokenize() throws ScanException {
        // Arrange: create a TokenStream and the tokenizer that will fill it
        TokenStream tokenStream = new TokenStream();
        OptionTokenizer tokenizer = new OptionTokenizer(tokenStream);

        // Act: tokenize a single literal character
        tokenizer.tokenize('x');

        // Assert: exactly one token is produced, it is a LITERAL with the correct value
        List<TokenStream.Token> tokenList = tokenStream.getTokens();
        assertEquals("Exactly one token should be produced", 1, tokenList.size());

        TokenStream.Token token = tokenList.get(0);
        assertEquals("Token type should be LITERAL",
                TokenStream.Token.Type.LITERAL, token.getType());
        assertEquals("Token value should match the input character",
                "x", token.getValue());
    }
}
