package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Token;
import org.junit.Test;
import static org.junit.Assert.*;

public class Token_toString_3_SBTest {

    @Test
    public void testToString() {
        // Token without payload
        Token tokenNoPayload = new Token(Token.TokenType.LITERAL);
        String expectedNoPayload = "Token{type=" + Token.TokenType.LITERAL + '}';
        assertEquals(expectedNoPayload, tokenNoPayload.toString());

        // Token with payload
        Token tokenWithPayload = new Token(Token.TokenType.LITERAL, "value");
        String expectedWithPayload = "Token{type=" + Token.TokenType.LITERAL + ", payload='value'}";
        assertEquals(expectedWithPayload, tokenWithPayload.toString());
    }
}
