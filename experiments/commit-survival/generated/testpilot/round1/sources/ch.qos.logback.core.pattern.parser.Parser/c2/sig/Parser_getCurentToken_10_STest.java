package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;

public class Parser_getCurentToken_10_STest {

    @Test
    public void testGetCurentToken() throws ScanException {
        // Initialise a parser with a simple pattern containing a conversion word and a literal newline.
        Parser parser = new Parser("%msg%n");

        // The first call to nextToken() should position the parser on the "%msg" conversion word.
        int firstTokenType = parser.nextToken();
        // Verify that the parser reports a conversion word token (type 37 is the constant used in Logback for CONVERTER_TOKEN).
        // The exact constant value is not part of the public API, so we only assert that the token type is positive.
        assertTrue("First token type should be a valid token", firstTokenType > 0);

        // getCurentToken() must now return the textual representation of the current token.
        String current = parser.getCurentToken();
        assertEquals("%msg", current);

        // Advance to the next token – the literal newline character.
        int secondTokenType = parser.nextToken();
        assertTrue("Second token type should be a valid token", secondTokenType > 0);
        String secondCurrent = parser.getCurentToken();
        // The literal token for "%n" is represented as a newline character in the token string.
        assertEquals("\n", secondCurrent);

        // Advance past the end of the pattern. The parser should now be at EOF.
        int eofTokenType = parser.nextToken();
        // In Logback the EOF token type is -1.
        assertEquals(-1, eofTokenType);
        // At EOF there is no current token.
        assertNull("Current token should be null after EOF", parser.getCurentToken());
    }
}
