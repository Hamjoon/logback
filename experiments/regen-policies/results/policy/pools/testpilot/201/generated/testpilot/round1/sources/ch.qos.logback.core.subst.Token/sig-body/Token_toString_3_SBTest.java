package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Token;
import ch.qos.logback.core.subst.Token.Type;
import org.junit.Test;
import static org.junit.Assert.*;

public class Token_toString_3_SBTest {

    @Test
    public void testToString() {
        // Token with a non‑null payload
        Token tokenWithPayload = new Token(Type.LITERAL, "myPayload");
        String expectedWithPayload = "Token{type=LITERAL, payload='myPayload'}";
        assertEquals("toString() should include type and payload when payload is not null",
                expectedWithPayload, tokenWithPayload.toString());

        // Token with a null payload
        Token tokenWithoutPayload = new Token(Type.LITERAL, null);
        String expectedWithoutPayload = "Token{type=LITERAL}";
        assertEquals("toString() should omit the payload part when payload is null",
                expectedWithoutPayload, tokenWithoutPayload.toString());
    }
}
