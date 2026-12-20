package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;

public class Token_toString_3_SBTest {

    @Test
    public void testToString() {
        // Token without payload
        Token tokenNoPayload = new Token(Token.Type.LITERAL);
        String expectedNoPayload = "Token{type=" + Token.Type.LITERAL + '}';
        assertEquals(expectedNoPayload, tokenNoPayload.toString());

        // Token with payload
        Token tokenWithPayload = new Token(Token.Type.LITERAL, "value");
        String expectedWithPayload = "Token{type=" + Token.Type.LITERAL + ", payload='value'}";
        assertEquals(expectedWithPayload, tokenWithPayload.toString());
    }
}
