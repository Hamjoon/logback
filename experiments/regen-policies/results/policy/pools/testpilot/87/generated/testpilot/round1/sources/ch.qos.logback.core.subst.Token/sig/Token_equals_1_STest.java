package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;

public class Token_equals_1_STest {

    @Test
    public void testEquals() {
        // same instance – should be true (reflexive)
        Token tokenA = new Token(1, 5, "myToken");
        assertTrue(tokenA.equals(tokenA));

        // different instances with identical state – should be true (symmetry)
        Token tokenB = new Token(1, 5, "myToken");
        assertTrue(tokenA.equals(tokenB));
        assertTrue(tokenB.equals(tokenA));

        // different start index – should be false
        Token tokenDiffStart = new Token(2, 5, "myToken");
        assertFalse(tokenA.equals(tokenDiffStart));

        // different end index – should be false
        Token tokenDiffEnd = new Token(1, 6, "myToken");
        assertFalse(tokenA.equals(tokenDiffEnd));

        // different token string – should be false
        Token tokenDiffString = new Token(1, 5, "otherToken");
        assertFalse(tokenA.equals(tokenDiffString));

        // comparison with null – should be false
        assertFalse(tokenA.equals(null));

        // comparison with an unrelated type – should be false
        assertFalse(tokenA.equals("not a Token"));
    }
}
