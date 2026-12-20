package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Token;
import org.junit.Test;
import static org.junit.Assert.*;

public class Token_toString_3_STest {

    @Test
    public void testToString() {
        // a normal token with a non‑empty value
        Token token = new Token(Token.LITERAL, "sampleValue");
        assertEquals("sampleValue", token.toString());

        // a token whose value is the empty string – toString should return the empty string as‑is
        Token emptyToken = new Token(Token.LITERAL, "");
        assertEquals("", emptyToken.toString());
    }
}
