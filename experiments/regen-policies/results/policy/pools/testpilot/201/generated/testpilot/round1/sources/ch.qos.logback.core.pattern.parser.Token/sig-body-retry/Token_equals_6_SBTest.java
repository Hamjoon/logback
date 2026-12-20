package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Token_equals_6_SBTest {

    @Test
    public void testEquals() {
        // same instance – should be true (reflexive)
        Token t1 = new Token(1, "value");
        assertTrue("Token should be equal to itself", t1.equals(t1));

        // equal content – same type and same non‑null value
        Token t2 = new Token(1, "value");
        assertTrue("Tokens with same type and value must be equal", t1.equals(t2));
        assertTrue("Equality must be symmetric", t2.equals(t1));

        // different type – must be false
        Token tDiffType = new Token(2, "value");
        assertFalse("Tokens with different type must not be equal", t1.equals(tDiffType));

        // different value – must be false
        Token tDiffValue = new Token(1, "other");
        assertFalse("Tokens with different value must not be equal", t1.equals(tDiffValue));

        // both values null – should be equal if type matches
        Token tNull1 = new Token(3, (String) null);
        Token tNull2 = new Token(3, (String) null);
        assertTrue("Tokens with same type and both null values must be equal", tNull1.equals(tNull2));

        // one null value, one non‑null – must be false
        Token tNullVsNonNull = new Token(3, "notNull");
        assertFalse("Token with null value must not equal token with non‑null value", tNull1.equals(tNullVsNonNull));

        // compare with null – must be false
        assertFalse("Token must not be equal to null", t1.equals(null));

        // compare with different class – must be false
        assertFalse("Token must not be equal to an object of another class", t1.equals("some string"));
    }
}
