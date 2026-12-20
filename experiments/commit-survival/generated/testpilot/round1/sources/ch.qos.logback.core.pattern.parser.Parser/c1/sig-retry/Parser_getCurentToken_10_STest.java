package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.pattern.parser.Token;
import org.junit.Test;

import static org.junit.Assert.*;

public class Parser_getCurentToken_10_STest {

    @Test
    public void testGetCurentToken() {
        // Create a parser for a simple pattern containing a literal and a converter
        Parser parser = new Parser("Hello %msg");

        // First token should be the literal "Hello "
        Token firstToken = parser.nextToken();
        assertNotNull("First token must not be null", firstToken);
        assertEquals("First token should be a LITERAL",
                Token.Type.LITERAL, firstToken.getType());
        assertEquals("Literal value should match", "Hello ", firstToken.getValue());

        // getCurrentToken must return the same token that was just read
        Token currentAfterFirst = parser.getCurrentToken();
        assertSame("getCurrentToken should return the token just read (first token)",
                firstToken, currentAfterFirst);

        // Second token should be the converter "msg"
        Token secondToken = parser.nextToken();
        assertNotNull("Second token must not be null", secondToken);
        assertEquals("Second token should be a CONVERTER",
                Token.Type.CONVERTER, secondToken.getType());
        assertEquals("Converter name should be 'msg'", "msg", secondToken.getValue());

        // getCurrentToken must now return the second token
        Token currentAfterSecond = parser.getCurrentToken();
        assertSame("getCurrentToken should return the token just read (second token)",
                secondToken, currentAfterSecond);

        // Third token should be EOF
        Token eofToken = parser.nextToken();
        assertNotNull("EOF token must not be null", eofToken);
        assertEquals("Third token should be EOF",
                Token.Type.EOF, eofToken.getType());

        // getCurrentToken must now return the EOF token
        Token currentAfterEof = parser.getCurrentToken();
        assertSame("getCurrentToken should return the EOF token after end of input",
                eofToken, currentAfterEof);
    }
}
