package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Token;
import org.junit.Test;
import static org.junit.Assert.*;

public class Token_equals_1_SBTest {

    @Test
    public void testEquals() {
        // same type and same payload -> equal
        Token t1 = new Token(Token.Type.LITERAL, "payload");
        Token t2 = new Token(Token.Type.LITERAL, "payload");
        assertTrue(t1.equals(t2));
        assertTrue(t2.equals(t1));

        // reflexive
        assertTrue(t1.equals(t1));

        // null comparison -> not equal
        assertFalse(t1.equals(null));

        // different class -> not equal
        assertFalse(t1.equals("some string"));

        // same type, different payload -> not equal
        Token t3 = new Token(Token.Type.LITERAL, "different");
        assertFalse(t1.equals(t3));

        // different type, same payload -> not equal
        Token t4 = new Token(Token.Type.START_TOKEN, "payload");
        assertFalse(t1.equals(t4));
    }
}
