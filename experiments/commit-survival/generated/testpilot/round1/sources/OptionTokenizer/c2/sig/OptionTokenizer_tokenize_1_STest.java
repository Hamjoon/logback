package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.OptionTokenizer;
import ch.qos.logback.core.pattern.parser.TokenStream.Token;
import ch.qos.logback.core.spi.ScanException;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionTokenizer_tokenize_1_STest {

    @Test
    public void testTokenize() throws ScanException {
        // Arrange: create the tokenizer and a list that will receive the tokens
        OptionTokenizer tokenizer = new OptionTokenizer();
        List<Token> tokenList = new ArrayList<>();

        // Act: tokenize a single literal character
        tokenizer.tokenize('x', tokenList);

        // Assert: exactly one token is produced, it is a LITERAL with the correct value
        assertEquals("Exactly one token should be produced", 1, tokenList.size());
        Token token = tokenList.get(0);
        assertEquals("Token type should be LITERAL", Token.Type.LITERAL, token.type);
        assertEquals("Token value should match the input character", "x", token.value);
    }
}
