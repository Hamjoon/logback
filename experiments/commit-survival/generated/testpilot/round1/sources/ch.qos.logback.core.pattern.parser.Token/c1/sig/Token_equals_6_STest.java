package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Token;
import org.junit.Test;
import static org.junit.Assert.*;

public class Token_equals_6_STest {

    @Test
    public void testEquals() {
        // same type and same value -> equal
        Token t1 = new Token(Token.LITERAL, "abc");
        Token t2 = new Token(Token.LITERAL, "abc");
        assertTrue(t1.equals(t2));
        assertTrue(t2.equals(t1));

        // reflexive
        assertTrue(t1.equals(t1));

        // different type, same value -> not equal
        Token t3 = new Token(Token.FORMAT_MODIFIER, "abc");
        assertFalse(t1.equals(t3));

        // same type, different value -> not equal
        Token t4 = new Token(Token.LITERAL, "def");
        assertFalse(t1.equals(t4));

        // compare with null -> not equal
        assertFalse(t1.equals(null));

        // compare with an object of another class -> not equal
        assertFalse(t1.equals("some string"));
    }
}
