package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Parser_getNextToken_9_STest {

    @Test
    public void testGetNextToken() {
        // a pattern containing a literal, a converter and another literal
        Parser parser = new Parser("Hello %msg world");

        // first token – literal "Hello "
        Token token1 = parser.getNextToken();
        assertNotNull("First token should not be null", token1);
        assertEquals("First token should be a literal",
                Token.LITERAL_TOKEN, token1.getType());
        assertEquals("Hello ", token1.getValue());

        // second token – converter "msg"
        Token token2 = parser.getNextToken();
        assertNotNull("Second token should not be null", token2);
        assertEquals("Second token should be a converter",
                Token.CONVERTER_TOKEN, token2.getType());
        assertEquals("msg", token2.getValue());

        // third token – literal " world"
        Token token3 = parser.getNextToken();
        assertNotNull("Third token should not be null", token3);
        assertEquals("Third token should be a literal",
                Token.LITERAL_TOKEN, token3.getType());
        assertEquals(" world", token3.getValue());

        // no more tokens – should return null
        Token token4 = parser.getNextToken();
        assertNull("There should be no more tokens", token4);
    }
}
