package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Token_equals_6_SBTest {

    @Test
    public void testEquals() {
        // equal tokens (same type, same non‑null value)
        Token t1 = new Token(Token.LITERAL, "value");
        Token t2 = new Token(Token.LITERAL, "value");

        // different value, same type
        Token t3 = new Token(Token.LITERAL, "different");

        // different type, same value (use another existing token type)
        Token t4 = new Token(Token.FORMAT_MODIFIER, "value");

        // tokens with null values – cast null to String to avoid constructor ambiguity
        Token t5 = new Token(Token.LITERAL, (String) null);
        Token t6 = new Token(Token.LITERAL, (String) null);

        // reflexivity
        assertTrue(t1.equals(t1));

        // symmetry & equality
        assertTrue(t1.equals(t2));
        assertTrue(t2.equals(t1));

        // null comparison
        assertFalse(t1.equals(null));

        // different class comparison
        assertFalse(t1.equals("some string"));

        // different type
        assertFalse(t1.equals(t4));

        // different value
        assertFalse(t1.equals(t3));

        // both values null and same type
        assertTrue(t5.equals(t6));

        // null vs non‑null value
        assertFalse(t1.equals(t5));
    }
}
