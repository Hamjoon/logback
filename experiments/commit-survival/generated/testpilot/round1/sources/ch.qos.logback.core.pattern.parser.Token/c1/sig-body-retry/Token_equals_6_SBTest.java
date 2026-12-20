package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Token_equals_6_SBTest {

    @Test
    public void testEquals() {
        // equal tokens (same type and same non‑null value)
        Token t1 = new Token(1, "foo");
        Token t2 = new Token(1, "foo");
        assertTrue(t1.equals(t2));
        assertTrue(t2.equals(t1));

        // same reference
        assertTrue(t1.equals(t1));

        // different type
        Token t3 = new Token(2, "foo");
        assertFalse(t1.equals(t3));

        // different value
        Token t4 = new Token(1, "bar");
        assertFalse(t1.equals(t4));

        // both values null – should be equal if types match
        Token t5 = new Token(1, (String) null);
        Token t6 = new Token(1, (String) null);
        assertTrue(t5.equals(t6));

        // one null value, the other non‑null – not equal
        assertFalse(t5.equals(t1));

        // null value but different type – not equal
        Token t7 = new Token(2, (String) null);
        assertFalse(t5.equals(t7));

        // comparison with null – must be false
        assertFalse(t1.equals(null));

        // comparison with an unrelated class – must be false
        assertFalse(t1.equals("not a token"));
    }
}
