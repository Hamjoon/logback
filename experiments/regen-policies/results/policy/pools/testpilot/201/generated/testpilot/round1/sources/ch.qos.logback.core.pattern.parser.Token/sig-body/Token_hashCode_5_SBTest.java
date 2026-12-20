package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Token;
import org.junit.Test;
import static org.junit.Assert.*;

public class Token_hashCode_5_SBTest {

    @Test
    public void testHashCode() {
        // Token with non‑null value
        Token token1 = new Token(1, "abc");
        int expected1 = 1;
        expected1 = 29 * expected1 + "abc".hashCode();
        assertEquals("Hash code with non‑null value should match manual calculation", expected1, token1.hashCode());

        // Token with null value
        Token token2 = new Token(2, null);
        int expected2 = 2;
        expected2 = 29 * expected2 + 0;
        assertEquals("Hash code with null value should match manual calculation", expected2, token2.hashCode());

        // Equality of hash codes for equal tokens
        Token token3 = new Token(1, "abc");
        assertEquals("Tokens with same type and value must have identical hash codes", token1.hashCode(), token3.hashCode());

        // Different type should produce different hash code (even if value is same)
        Token token4 = new Token(2, "abc");
        assertNotEquals("Different type should change hash code", token1.hashCode(), token4.hashCode());
    }
}
