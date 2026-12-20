package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Tests for {@link Parser#getNextToken()}.
 *
 * The test verifies that a simple pattern containing a literal,
 * a message converter (%msg) and a line separator converter (%n) is
 * tokenised correctly and that the EOF token is returned after the
 * last token.
 */
public class Parser_getNextToken_9_STest {

    @Test
    public void testGetNextToken() throws ScanException {
        // a pattern with a literal, a message converter and a line‑separator converter
        String pattern = "Hello %msg%n";

        Parser parser = new Parser(pattern);

        // ---- first token: literal "Hello "
        Parser.Token token1 = parser.getNextToken();
        assertNotNull("First token must not be null", token1);
        assertEquals("First token must be a literal", Parser.LITERAL_TOKEN, token1.getType());
        assertEquals("Literal value is wrong", "Hello ", token1.getValue());

        // ---- second token: %msg converter
        Parser.Token token2 = parser.getNextToken();
        assertNotNull("Second token must not be null", token2);
        assertEquals("Second token must be a converter", Parser.CONVERTER_TOKEN, token2.getType());
        assertEquals("Converter value is wrong", "%msg", token2.getValue());

        // ---- third token: %n line‑separator converter
        Parser.Token token3 = parser.getNextToken();
        assertNotNull("Third token must not be null", token3);
        assertEquals("Third token must be a converter", Parser.CONVERTER_TOKEN, token3.getType());
        assertEquals("Converter value is wrong", "%n", token3.getValue());

        // ---- fourth token: EOF
        Parser.Token token4 = parser.getNextToken();
        assertNotNull("EOF token must not be null", token4);
        assertEquals("EOF token type is wrong", Parser.EOF_TOKEN, token4.getType());
        assertEquals("EOF token value must be empty", "", token4.getValue());

        // Subsequent calls must keep returning the same EOF token instance
        Parser.Token token5 = parser.getNextToken();
        assertSame("Subsequent EOF calls must return the same token", token4, token5);
    }
}
