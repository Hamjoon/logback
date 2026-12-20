package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Token;
import org.junit.Test;
import static org.junit.Assert.*;

public class Token_hashCode_2_STest {

    @Test
    public void testHashCode() {
        // Create two tokens with the same textual content but different positions.
        Token tokenA = new Token(0, 5, "myToken");
        Token tokenB = new Token(10, 15, "myToken");

        // hashCode must be consistent: multiple invocations return the same value.
        int hashA1 = tokenA.hashCode();
        int hashA2 = tokenA.hashCode();
        assertEquals("hashCode should be consistent across calls", hashA1, hashA2);

        // Tokens that are equal in terms of their logical content should have the same hashCode.
        assertEquals("Tokens with identical token strings should have equal hashCodes", tokenA.hashCode(), tokenB.hashCode());

        // Tokens with different token strings should (very likely) have different hashCodes.
        Token tokenC = new Token(0, 5, "differentToken");
        assertNotEquals("Tokens with different token strings should have different hashCodes", tokenA.hashCode(), tokenC.hashCode());
    }
}
