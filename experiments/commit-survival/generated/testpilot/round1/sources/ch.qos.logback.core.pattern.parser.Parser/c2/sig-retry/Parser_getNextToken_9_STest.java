package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.pattern.parser.Token;
import org.junit.Test;
import static org.junit.Assert.*;

public class Parser_getNextToken_9_STest {

    @Test
    public void testGetNextToken() {
        // Simple pattern containing a literal part followed by a converter
        Parser parser = new Parser("abc%msg");

        // First token must be the literal "abc"
        Token token1 = parser.getNextToken();
        assertNotNull("First token should not be null", token1);
        assertEquals("First token type should be LITERAL",
                Token.Type.LITERAL, token1.type);
        assertEquals("Literal value should be \"abc\"", "abc", token1.value);

        // Second token must be the converter "msg"
        Token token2 = parser.getNextToken();
        assertNotNull("Second token should not be null", token2);
        assertEquals("Second token type should be CONVERTER",
                Token.Type.CONVERTER, token2.type);
        // The parser strips the leading '%' when creating a CONVERTER token
        assertEquals("Converter value should be \"msg\"", "msg", token2.value);

        // Third token must be EOF
        Token token3 = parser.getNextToken();
        assertNotNull("EOF token should not be null", token3);
        assertEquals("Third token type should be EOF",
                Token.Type.EOF, token3.type);
        assertEquals("EOF token value should be empty", "", token3.value);
    }
}
