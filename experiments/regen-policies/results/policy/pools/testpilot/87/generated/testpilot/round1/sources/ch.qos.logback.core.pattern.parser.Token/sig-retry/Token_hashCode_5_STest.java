package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Token_hashCode_5_STest {

    @Test
    public void testHashCode() {
        // two tokens with identical type and value must have identical hash codes
        Token t1 = new Token(Token.LITERAL, "sample");
        Token t2 = new Token(Token.LITERAL, "sample");
        assertEquals("Hash codes should be equal for equal tokens", t1.hashCode(), t2.hashCode());

        // hash code must be consistent across multiple invocations
        int firstHash = t1.hashCode();
        assertEquals("Hash code should be consistent", firstHash, t1.hashCode());

        // tokens differing only by type should produce different hash codes
        // Use a different, existing token type (e.g., PERCENT) instead of the non‑existent CONVERTER
        Token t3 = new Token(Token.PERCENT, "sample");
        assertNotEquals("Different type should yield different hash code", t1.hashCode(), t3.hashCode());

        // tokens differing only by value should produce different hash codes
        Token t4 = new Token(Token.LITERAL, "different");
        assertNotEquals("Different value should yield different hash code", t1.hashCode(), t4.hashCode());
    }
}
