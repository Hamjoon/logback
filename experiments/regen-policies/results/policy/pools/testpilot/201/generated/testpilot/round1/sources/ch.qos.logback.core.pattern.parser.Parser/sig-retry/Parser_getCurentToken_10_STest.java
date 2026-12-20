package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import static org.junit.Assert.*;

public class Parser_getCurentToken_10_STest {

    @Test
    public void testGetCurrentToken() throws ScanException {
        // a simple literal pattern – the parser should produce a single LITERAL token
        String pattern = "Hello World";

        // Parser expects the pattern string and an IEscapeUtil implementation
        Parser parser = new Parser(pattern, new RegularEscapeUtil());

        // advance to the first token
        Token firstToken = parser.nextToken();

        // the token returned by getCurrentToken() must be the same instance
        Token currentToken = parser.getCurrentToken();

        // verify that both references point to the same object
        assertSame(
                "getCurrentToken should return the token produced by nextToken()",
                firstToken,
                currentToken);

        // sanity‑check the token's content
        assertNotNull("Token must not be null", currentToken);
        assertEquals("Token value must match the pattern literal", pattern, currentToken.getValue());
    }
}
