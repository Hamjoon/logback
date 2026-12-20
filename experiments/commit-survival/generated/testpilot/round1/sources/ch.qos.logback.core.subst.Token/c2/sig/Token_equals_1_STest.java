package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Token;
import org.junit.Test;
import static org.junit.Assert.*;

public class Token_equals_1_STest {

    @Test
    public void testEquals() {
        // same instance – should be true (reflexive)
        Token tokenA = new Token(Token.LITERAL_TOKEN, "abc");
        assertTrue(tokenA.equals(tokenA));

        // different instances with same state – should be true (symmetry)
        Token tokenB = new Token(Token.LITERAL_TOKEN, "abc");
        assertTrue(tokenA.equals(tokenB));
        assertTrue(tokenB.equals(tokenA));

        // different token string – should be false
        Token tokenC = new Token(Token.LITERAL_TOKEN, "def");
        assertFalse(tokenA.equals(tokenC));

        // different token type – should be false
        Token tokenD = new Token(Token.START_TOKEN, "abc");
        assertFalse(tokenA.equals(tokenD));

        // comparison with null – should be false
        assertFalse(tokenA.equals(null));

        // comparison with an unrelated type – should be false
        assertFalse(tokenA.equals("some string"));
    }
}
