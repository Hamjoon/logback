package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;

public class Parser_getNextToken_9_SBTest {

    @Test
    public void testGetNextToken() throws ScanException {
        // A simple literal pattern – it should produce exactly one token.
        Parser parser = new Parser("abc");
        // Trigger the parsing so that the internal token list is populated.
        parser.parse();

        // First call should return the only token.
        Parser.Token first = parser.getNextToken();
        assertNotNull("First token should not be null", first);
        // The token type for a literal is LITERAL_TOKEN (value 0 in Logback source).
        assertEquals("Token type should be LITERAL_TOKEN",
                Parser.LITERAL_TOKEN, first.getType());

        // Subsequent call should return null because the token list is exhausted.
        Parser.Token second = parser.getNextToken();
        assertNull("Second token should be null after list is exhausted", second);
    }
}
