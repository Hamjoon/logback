package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;

public class Token_equals_1_STest {

    @Test
    public void testEquals() {
        // same instance – should be true (reflexive)
        Token tokenA = new Token(Token.Type.LITERAL, "myToken");
        assertTrue(tokenA.equals(tokenA));

        // different instances with identical state – should be true (symmetry)
        Token tokenB = new Token(Token.Type.LITERAL, "myToken");
        assertTrue(tokenA.equals(tokenB));
        assertTrue(tokenB.equals(tokenA));

        // different type – should be false
        Token tokenDiffType = new Token(Token.Type.START_TOKEN, "myToken");
        assertFalse(tokenA.equals(tokenDiffType));

        // different token string – should be false
        Token tokenDiffString = new Token(Token.Type.LITERAL, "otherToken");
        assertFalse(tokenA.equals(tokenDiffString));

        // comparison with null – should be false
        assertFalse(tokenA.equals(null));

        // comparison with an unrelated type – should be false
        assertFalse(tokenA.equals("not a Token"));
    }
}
