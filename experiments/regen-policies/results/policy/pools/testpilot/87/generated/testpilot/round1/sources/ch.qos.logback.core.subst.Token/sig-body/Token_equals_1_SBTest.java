package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Token;
import ch.qos.logback.core.subst.Token.TokenType;
import org.junit.Test;

import static org.junit.Assert.*;

public class Token_equals_1_SBTest {

    @Test
    public void testEquals() {
        // same instance – should be true
        Token t1 = new Token(TokenType.LITERAL, "payload");
        assertTrue(t1.equals(t1));

        // equal objects – same type and same payload
        Token t2 = new Token(TokenType.LITERAL, "payload");
        assertTrue(t1.equals(t2));
        assertTrue(t2.equals(t1));

        // different type – should be false
        Token t3 = new Token(TokenType.START_TOKEN, "payload");
        assertFalse(t1.equals(t3));

        // different payload – should be false
        Token t4 = new Token(TokenType.LITERAL, "different");
        assertFalse(t1.equals(t4));

        // both payloads null – should be true if types match
        Token t5 = new Token(TokenType.LITERAL, null);
        Token t6 = new Token(TokenType.LITERAL, null);
        assertTrue(t5.equals(t6));

        // one payload null, the other non‑null – should be false
        Token t7 = new Token(TokenType.LITERAL, null);
        Token t8 = new Token(TokenType.LITERAL, "not null");
        assertFalse(t7.equals(t8));

        // compare with null – should be false
        assertFalse(t1.equals(null));

        // compare with different class – should be false
        assertFalse(t1.equals("some string"));
    }
}
