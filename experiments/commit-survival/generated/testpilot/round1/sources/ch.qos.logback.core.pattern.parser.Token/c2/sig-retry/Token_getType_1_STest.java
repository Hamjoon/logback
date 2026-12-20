package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Token_getType_1_STest {

    @Test
    public void testGetType() {
        // Test a regular literal token
        Token literalToken = new Token(Token.LITERAL, "abc");
        assertEquals("Token type should be LITERAL", Token.LITERAL, literalToken.getType());

        // Test the EOF token (edge case)
        // Cast null to String to disambiguate the constructor overload
        Token eofToken = new Token(Token.EOF, (String) null);
        assertEquals("Token type should be EOF", Token.EOF, eofToken.getType());
    }
}
