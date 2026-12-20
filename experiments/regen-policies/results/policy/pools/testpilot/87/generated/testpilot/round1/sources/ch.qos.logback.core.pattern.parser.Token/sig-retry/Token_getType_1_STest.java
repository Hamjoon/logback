package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Token_getType_1_STest {

    @Test
    public void testGetType() {
        // Token with type LITERAL
        Token literalToken = new Token(Token.LITERAL, "some literal");
        assertEquals("Token type should be LITERAL", Token.LITERAL, literalToken.getType());

        // Token with a custom type (any integer value)
        final int CUSTOM_TYPE = 123;
        Token customToken = new Token(CUSTOM_TYPE, "custom");
        assertEquals("Token type should be the custom value", CUSTOM_TYPE, customToken.getType());

        // Token with type EOF (end‑of‑file)
        Token eofToken = new Token(Token.EOF, (String) null);
        assertEquals("Token type should be EOF", Token.EOF, eofToken.getType());
    }
}
