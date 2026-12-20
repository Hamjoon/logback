package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Token;
import org.junit.Test;
import static org.junit.Assert.*;

public class Token_equals_6_STest {

    @Test
    public void testEquals() {
        // two tokens with identical type and value
        Token t1 = new Token(Token.LITERAL, "abc");
        Token t2 = new Token(Token.LITERAL, "abc");

        // same value, different type
        Token t3 = new Token(Token.FORMAT_MODIFIER, "abc");

        // same type, different value
        Token t4 = new Token(Token.LITERAL, "def");

        // an object of a different class
        Object notAToken = "not a token";

        // reflexive
        assertTrue(t1.equals(t1));

        // symmetric and consistent for equal objects
        assertTrue(t1.equals(t2));
        assertTrue(t2.equals(t1));

        // different type -> not equal
        assertFalse(t1.equals(t3));

        // different value -> not equal
        assertFalse(t1.equals(t4));

        // null -> not equal
        assertFalse(t1.equals(null));

        // different class -> not equal
        assertFalse(t1.equals(notAToken));
    }
}
