package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;

public class Token_toString_3_SBTest {

    @Test
    public void testToString() {
        // Token without payload (payload is null)
        Token tokenNoPayload = new Token(Token.Type.LITERAL, null);
        String expectedNoPayload = "Token{type=LITERAL}";
        assertEquals("toString() should omit payload when it is null",
                expectedNoPayload, tokenNoPayload.toString());

        // Token with payload
        String payload = "myPayload";
        Token tokenWithPayload = new Token(Token.Type.LITERAL, payload);
        String expectedWithPayload = "Token{type=LITERAL, payload='myPayload'}";
        assertEquals("toString() should include payload when it is non‑null",
                expectedWithPayload, tokenWithPayload.toString());
    }
}
