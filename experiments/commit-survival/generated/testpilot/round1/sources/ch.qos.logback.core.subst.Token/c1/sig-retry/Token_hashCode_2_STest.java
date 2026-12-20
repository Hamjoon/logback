package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;

public class Token_hashCode_2_STest {

    @Test
    public void testHashCode() {
        // two tokens with identical state must have identical hash codes
        Token tokenA = new Token(Token.Type.LITERAL, "sample");
        Token tokenB = new Token(Token.Type.LITERAL, "sample");
        assertEquals("Hash codes should be equal for equal tokens",
                tokenA.hashCode(), tokenB.hashCode());

        // hash code must be stable across multiple invocations
        int firstHash = tokenA.hashCode();
        assertEquals("Hash code should be stable", firstHash, tokenA.hashCode());
        assertEquals("Hash code should be stable", firstHash, tokenA.hashCode());

        // tokens that differ in type should (very likely) produce different hash codes
        Token tokenC = new Token(Token.Type.START, "sample");
        assertNotEquals("Hash codes should differ when token type differs",
                tokenA.hashCode(), tokenC.hashCode());

        // tokens that differ in the token string should (very likely) produce different hash codes
        Token tokenD = new Token(Token.Type.LITERAL, "different");
        assertNotEquals("Hash codes should differ when token text differs",
                tokenA.hashCode(), tokenD.hashCode());
    }
}
