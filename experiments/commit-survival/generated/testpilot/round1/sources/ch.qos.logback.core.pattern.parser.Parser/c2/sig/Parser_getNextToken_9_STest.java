package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Parser;
import org.junit.Test;
import static org.junit.Assert.*;

public class Parser_getNextToken_9_STest {

    @Test
    public void testGetNextToken() {
        // Simple pattern containing a literal part followed by a converter
        Parser parser = new Parser("abc%msg");

        // First token must be the literal "abc"
        Parser.Token token1 = parser.getNextToken();
        assertNotNull("First token should not be null", token1);
        assertEquals("First token type should be LITERAL", Parser.Token.Type.LITERAL, token1.type);
        assertEquals("Literal value should be \"abc\"", "abc", token1.value);

        // Second token must be the converter "msg"
        Parser.Token token2 = parser.getNextToken();
        assertNotNull("Second token should not be null", token2);
        assertEquals("Second token type should be CONVERTER", Parser.Token.Type.CONVERTER, token2.type);
        // The parser strips the leading '%' when creating a CONVERTER token
        assertEquals("Converter value should be \"msg\"", "msg", token2.value);

        // Third token must be EOF
        Parser.Token token3 = parser.getNextToken();
        assertNotNull("EOF token should not be null", token3);
        assertEquals("Third token type should be EOF", Parser.Token.Type.EOF, token3.type);
        assertEquals("EOF token value should be empty", "", token3.value);
    }
}
