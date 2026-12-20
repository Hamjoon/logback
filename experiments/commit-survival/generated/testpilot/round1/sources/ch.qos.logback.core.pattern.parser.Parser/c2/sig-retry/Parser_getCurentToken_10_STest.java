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
        Token firstToken = parser.nextToken();
        // Verify that the parser reports a conversion word token (type > 0).
        assertNotNull("First token should not be null", firstToken);
        assertTrue("First token type should be a valid token", firstToken.getType() > 0);

        // getCurentToken() must now return the same token instance.
        Token currentToken = parser.getCurentToken();
        assertNotNull("Current token after first nextToken() should not be null", currentToken);
        assertEquals("%msg", currentToken.getValue());

        // Advance to the next token – the literal newline character.
        Token secondToken = parser.nextToken();
        assertNotNull("Second token should not be null", secondToken);
        assertTrue("Second token type should be a valid token", secondToken.getType() > 0);
        Token secondCurrent = parser.getCurentToken();
        assertNotNull("Current token after second nextToken() should not be null", secondCurrent);
        // The literal token for "%n" is represented as a newline character in the token string.
        assertEquals("\n", secondCurrent.getValue());

        // Advance past the end of the pattern. The parser should now be at EOF.
        Token eofToken = parser.nextToken();
        assertNotNull("EOF token should not be null", eofToken);
        // In Logback the EOF token type is -1 (Token.EOF).
        assertEquals(Token.EOF, eofToken.getType());

        // At EOF there is no current token.
        assertNull("Current token should be null after EOF", parser.getCurentToken());
    }
}
