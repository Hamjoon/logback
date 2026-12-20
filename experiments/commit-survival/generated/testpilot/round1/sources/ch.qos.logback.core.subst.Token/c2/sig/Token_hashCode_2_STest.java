package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Token;
import org.junit.Test;
import static org.junit.Assert.*;

public class Token_hashCode_2_STest {

    @Test
    public void testHashCode() {
        // Create tokens with identical state
        Token tokenA1 = new Token(1, "alpha");
        Token tokenA2 = new Token(1, "alpha");

        // Tokens that differ by type
        Token tokenB = new Token(2, "alpha");

        // Tokens that differ by token string
        Token tokenC = new Token(1, "beta");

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
