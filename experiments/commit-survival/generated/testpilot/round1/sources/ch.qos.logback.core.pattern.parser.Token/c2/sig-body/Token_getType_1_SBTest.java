package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Token_getType_1_SBTest {

    @Test
    public void testGetType() {
        // Token with type LITERAL
        Token literalToken = new Token(Token.LITERAL, "sample", 0, 6);
        assertEquals("Token type should be LITERAL", Token.LITERAL, literalToken.getType());

        // Token with type EOF
        Token eofToken = new Token(Token.EOF, "", 7, 7);
        assertEquals("Token type should be EOF", Token.EOF, eofToken.getType());
    }
}
