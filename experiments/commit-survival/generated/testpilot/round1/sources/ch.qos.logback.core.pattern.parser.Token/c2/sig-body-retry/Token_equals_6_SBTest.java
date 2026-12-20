package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Token_equals_6_SBTest {

    @Test
    public void testEquals() {
        // Tokens with identical type and value
        Token t1 = new Token(Token.LITERAL, "value");
        Token t2 = new Token(Token.LITERAL, "value");

        // Token with a different type but same value
        Token t3 = new Token(Token.FORMAT_MODIFIER, "value");

        // Token with same type but different value
        Token t4 = new Token(Token.LITERAL, "different");

        // Tokens with null values – cast null to String to select the correct constructor
        Token t5 = new Token(Token.LITERAL, (String) null);
        Token t6 = new Token(Token.LITERAL, (String) null);

        // Reflexivity
        assertTrue(t1.equals(t1));

        // Symmetry and equality for identical content
        assertTrue(t1.equals(t2));
        assertTrue(t2.equals(t1));

        // Different type should not be equal
        assertFalse(t1.equals(t3));

        // Different value should not be equal
        assertFalse(t1.equals(t4));

        // Both null values – should be equal
        assertTrue(t5.equals(t6));

        // Null value vs non‑null value – should not be equal
        assertFalse(t5.equals(t1));

        // Comparison with an object of another class – should not be equal
        assertFalse(t1.equals("some string"));

        // Comparison with null – should not be equal
        assertFalse(t1.equals(null));
    }
}
