package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Parser;
import org.junit.Test;
import static org.junit.Assert.*;

public class Parser_getCurentToken_10_STest {

    @Test
    public void testGetCurentToken() {
        // Create a parser for a simple pattern containing a literal and a converter
        Parser parser = new Parser("Hello %msg");

        // First token should be the literal "Hello "
        Parser.Token firstToken = parser.nextToken();
        assertNotNull("First token must not be null", firstToken);
        assertEquals("First token should be a LITERAL", Parser.Token.Type.LITERAL, firstToken.getType());
        assertEquals("Literal value should match", "Hello ", firstToken.getValue());

        // getCurentToken must return the same token that was just read
        Parser.Token currentAfterFirst = parser.getCurentToken();
        assertSame("getCurentToken should return the token just read (first token)", firstToken, currentAfterFirst);

        // Second token should be the converter "msg"
        Parser.Token secondToken = parser.nextToken();
        assertNotNull("Second token must not be null", secondToken);
        assertEquals("Second token should be a CONVERTER", Parser.Token.Type.CONVERTER, secondToken.getType());
        assertEquals("Converter name should be 'msg'", "msg", secondToken.getValue());

        // getCurentToken must now return the second token
        Parser.Token currentAfterSecond = parser.getCurentToken();
        assertSame("getCurentToken should return the token just read (second token)", secondToken, currentAfterSecond);

        // Third token should be EOF
        Parser.Token eofToken = parser.nextToken();
        assertNotNull("EOF token must not be null", eofToken);
        assertEquals("Third token should be EOF", Parser.Token.Type.EOF, eofToken.getType());

        // getCurentToken must now return the EOF token
        Parser.Token currentAfterEof = parser.getCurentToken();
        assertSame("getCurentToken should return the EOF token after end of input", eofToken, currentAfterEof);
    }
}
