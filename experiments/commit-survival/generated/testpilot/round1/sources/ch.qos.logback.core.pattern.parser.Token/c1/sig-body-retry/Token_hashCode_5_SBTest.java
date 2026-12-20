package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Token_hashCode_5_SBTest {

    @Test
    public void testHashCode() {
        // Token with non‑null value
        Token tokenA = new Token(1, "abc");
        Token tokenB = new Token(1, "abc");
        // Token with different type but same value
        Token tokenC = new Token(2, "abc");
        // Token with null value – cast to String to disambiguate the constructor
        Token tokenD = new Token(1, (String) null);

        // Expected hashCode calculation as defined in Token#hashCode()
        int expectedA = 1;
        expectedA = 29 * expectedA + "abc".hashCode();

        int expectedC = 2;
        expectedC = 29 * expectedC + "abc".hashCode();

        int expectedD = 1;
        expectedD = 29 * expectedD + 0; // value is null

        // Verify hashCode matches the expected calculation
        assertEquals(expectedA, tokenA.hashCode());
        assertEquals(expectedA, tokenB.hashCode()); // same content → same hash
        assertEquals(expectedC, tokenC.hashCode());
        assertEquals(expectedD, tokenD.hashCode());

        // Verify that different contents produce different hash codes
        assertNotEquals(tokenA.hashCode(), tokenC.hashCode());
        assertNotEquals(tokenA.hashCode(), tokenD.hashCode());
    }
}
