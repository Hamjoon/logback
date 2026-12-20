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
        assertEquals(
                "Token{type=LITERAL, payload='myPayload'}",
                tokenWithPayload.toString()
        );

        // Token with a null payload (using the constructor that accepts a payload)
        Token tokenWithoutPayload = new Token(Type.LITERAL, null);
        assertEquals(
                "Token{type=LITERAL}",
                tokenWithoutPayload.toString()
        );
    }
}
