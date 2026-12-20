package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;

public class Token_hashCode_2_STest {

    @Test
    public void testHashCode() {
        // Create tokens with identical state
        Token tokenA1 = new Token(Token.Type.LITERAL, "alpha");
        Token tokenA2 = new Token(Token.Type.LITERAL, "alpha");

        // Tokens that differ by type
        Token tokenB = new Token(Token.Type.START, "alpha");

        // Tokens that differ by token string
        Token tokenC = new Token(Token.Type.LITERAL, "beta");

        // Consistency: repeated calls return the same value
        int firstHash = tokenA1.hashCode();
        assertEquals(firstHash, tokenA1.hashCode());

        // Equality of hash codes for equal logical state
        assertEquals(tokenA1.hashCode(), tokenA2.hashCode());

        // Different type should produce a different hash code (very likely)
        assertNotEquals(tokenA1.hashCode(), tokenB.hashCode());

        // Different token string should produce a different hash code (very likely)
        assertNotEquals(tokenA1.hashCode(), tokenC.hashCode());
    }
}
