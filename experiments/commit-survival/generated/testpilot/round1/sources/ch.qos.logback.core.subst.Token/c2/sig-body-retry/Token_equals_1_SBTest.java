package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Token;
import org.junit.Test;
import static org.junit.Assert.*;

public class Token_equals_1_SBTest {

    @Test
    public void testEquals() {
        // Tokens with identical type and payload
        Token t1 = new Token(Token.Type.LITERAL, "payload");
        Token t2 = new Token(Token.Type.LITERAL, "payload");

        // Token with same type but different payload
        Token t3 = new Token(Token.Type.LITERAL, "different");

        // Token with different type but same payload
        Token t4 = new Token(Token.Type.START, "payload");

        // Tokens with null payloads
        Token t5 = new Token(Token.Type.LITERAL, null);
        Token t6 = new Token(Token.Type.LITERAL, null);

        // Reflexive
        assertTrue(t1.equals(t1));

        // Symmetric equality (same type & payload)
        assertTrue(t1.equals(t2));
        assertTrue(t2.equals(t1));

        // Different payload → not equal
        assertFalse(t1.equals(t3));

        // Different type → not equal
        assertFalse(t1.equals(t4));

        // Both payloads null → equal
        assertTrue(t5.equals(t6));

        // One payload null, the other non‑null → not equal
        assertFalse(t1.equals(t5));

        // Comparison with null → not equal
        assertFalse(t1.equals(null));

        // Comparison with an object of another class → not equal
        assertFalse(t1.equals("not a token"));
    }
}
