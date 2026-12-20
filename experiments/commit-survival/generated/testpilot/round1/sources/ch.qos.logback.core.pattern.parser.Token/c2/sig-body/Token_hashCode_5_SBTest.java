package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Token_hashCode_5_SBTest {

    @Test
    public void testHashCode() {
        // Tokens with same type and non‑null value should have identical hash codes
        Token t1 = new Token(1, "abc");
        Token t2 = new Token(1, "abc");
        int expected = 1;
        expected = 29 * expected + "abc".hashCode();
        assertEquals("Hash code should match manual calculation", expected, t1.hashCode());
        assertEquals("Identical tokens must have identical hash codes", t1.hashCode(), t2.hashCode());

        // Different type should change the hash code
        Token t3 = new Token(2, "abc");
        assertNotEquals("Different type must produce different hash code", t1.hashCode(), t3.hashCode());

        // Different non‑null value should change the hash code
        Token t4 = new Token(1, "def");
        assertNotEquals("Different value must produce different hash code", t1.hashCode(), t4.hashCode());

        // Tokens with null value: hash code uses 0 for the value part
        Token t5 = new Token(1, null);
        Token t6 = new Token(1, null);
        int expectedNull = 1;
        expectedNull = 29 * expectedNull + 0;
        assertEquals("Null value should be handled as 0 in hash code", expectedNull, t5.hashCode());
        assertEquals("Identical tokens with null value must have identical hash codes", t5.hashCode(), t6.hashCode());
    }
}
