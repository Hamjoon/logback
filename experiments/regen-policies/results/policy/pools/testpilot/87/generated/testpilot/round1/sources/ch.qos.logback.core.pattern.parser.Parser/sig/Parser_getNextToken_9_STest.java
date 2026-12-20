package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Parser_getNextToken_9_STest {

    @Test
    public void testGetNextToken() {
        // Pattern contains a literal followed by a simple converter (%msg)
        Parser parser = new Parser("abc%msg");

        // First token should be the literal "abc"
        Parser.Token token = parser.getNextToken();
        assertNotNull("First token must not be null", token);
        assertEquals("First token type should be LITERAL", Parser.Token.LITERAL, token.type);
        assertEquals("First token value should be the literal text", "abc", token.value);

        // Second token should be the start of a converter ('%')
        token = parser.getNextToken();
        assertNotNull("Second token must not be null", token);
        assertEquals("Second token type should be START_CONVERTER", Parser.Token.START_CONVERTER, token.type);
        assertEquals("Second token value should be the percent sign", "%", token.value);

        // Third token should be the converter identifier "msg"
        token = parser.getNextToken();
        assertNotNull("Third token must not be null", token);
        assertEquals("Third token type should be LITERAL (converter name)", Parser.Token.LITERAL, token.type);
        assertEquals("Third token value should be the converter name", "msg", token.value);

        // Fourth token should be EOF signalling the end of the pattern
        token = parser.getNextToken();
        assertNotNull("EOF token must not be null", token);
        assertEquals("EOF token type should be EOF", Parser.Token.EOF, token.type);
        // EOF token's value is typically null or empty; we just verify it's not a literal
        assertTrue("EOF token should not carry a value", token.value == null || token.value.isEmpty());
    }
}
