package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Token;
import org.junit.Test;
import static org.junit.Assert.*;

public class Token_equals_1_STest {

    @Test
    public void testEquals() {
        // two tokens with same type and same value must be equal
        Token t1 = new Token(Token.LITERAL, "abc");
        Token t2 = new Token(Token.LITERAL, "abc");
        assertTrue("Tokens with identical type and value should be equal", t1.equals(t2));
        assertTrue("Equality must be symmetric", t2.equals(t1));

        // different value -> not equal
        Token tDiffValue = new Token(Token.LITERAL, "def");
        assertFalse("Tokens with same type but different value must not be equal", t1.equals(tDiffValue));

        // different type -> not equal
        Token tDiffType = new Token(Token.START_TOKEN, "abc");
        assertFalse("Tokens with different type but same value must not be equal", t1.equals(tDiffType));

        // comparison with null -> not equal
        assertFalse("Token must not be equal to null", t1.equals(null));

        // comparison with an unrelated class -> not equal
        assertFalse("Token must not be equal to an object of another class", t1.equals("some string"));
    }
}
