package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;

public class Token_hashCode_2_SBTest {

    @Test
    public void testHashCode() {
        // case 1: both type and payload are non‑null
        Token token1 = new Token(Token.Type.LITERAL, "payload1");
        int expected1 = Token.Type.LITERAL.hashCode();
        expected1 = 31 * expected1 + "payload1".hashCode();
        assertEquals("Hash code with non‑null type and payload should match manual calculation",
                expected1, token1.hashCode());

        // case 2: both type and payload are null
        Token token2 = new Token(null, null);
        int expected2 = 0; // (type == null ? 0 : type.hashCode()) -> 0, then 31*0 + 0
        assertEquals("Hash code with null type and null payload should be 0", expected2, token2.hashCode());

        // case 3: null type, non‑null payload
        Token token3 = new Token(null, "onlyPayload");
        int expected3 = 0; // type part
        expected3 = 31 * expected3 + "onlyPayload".hashCode();
        assertEquals("Hash code with null type and non‑null payload should match manual calculation",
                expected3, token3.hashCode());

        // case 4: non‑null type, null payload
        Token token4 = new Token(Token.Type.LITERAL, null);
        int expected4 = Token.Type.LITERAL.hashCode();
        expected4 = 31 * expected4 + 0;
        assertEquals("Hash code with non‑null type and null payload should match manual calculation",
                expected4, token4.hashCode());

        // case 5: verify that two equal tokens have the same hash code
        Token token5a = new Token(Token.Type.LITERAL, "value");
        Token token5b = new Token(Token.Type.LITERAL, "value");
        assertEquals("Equal tokens must have identical hash codes", token5a.hashCode(), token5b.hashCode());
    }
}
