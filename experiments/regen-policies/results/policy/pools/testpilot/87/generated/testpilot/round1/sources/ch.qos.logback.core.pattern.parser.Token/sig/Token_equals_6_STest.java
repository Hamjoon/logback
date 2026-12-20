package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Token;
import org.junit.Test;
import static org.junit.Assert.*;

public class Token_equals_6_STest {

    @Test
    public void testEquals() {
        // same instance – should be true (reflexive)
        Token t1 = new Token(Token.LITERAL, "abc");
        assertTrue("Token should be equal to itself", t1.equals(t1));

        // null – should be false
        assertFalse("Token should not be equal to null", t1.equals(null));

        // different class – should be false
        assertFalse("Token should not be equal to an object of another class", t1.equals("abc"));

        // same type and value – should be true
        Token t2 = new Token(Token.LITERAL, "abc");
        assertTrue("Tokens with same type and value should be equal", t1.equals(t2));
        assertTrue("Equality should be symmetric", t2.equals(t1));

        // same type, different value – should be false
        Token t3 = new Token(Token.LITERAL, "def");
        assertFalse("Tokens with same type but different value should not be equal", t1.equals(t3));

        // different type, same value – should be false
        Token t4 = new Token(Token.FORMAT_MODIFIER, "abc");
        assertFalse("Tokens with different type but same value should not be equal", t1.equals(t4));
    }
}
