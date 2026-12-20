package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;

public class Token_equals_1_STest {

    @Test
    public void testEquals() {
        // two tokens with identical state should be equal
        Token tokenA = new Token(Token.Type.LITERAL, "value");
        Token tokenB = new Token(Token.Type.LITERAL, "value");
        assertTrue("Tokens with same type and value must be equal", tokenA.equals(tokenB));
        assertTrue("Equality must be symmetric", tokenB.equals(tokenA));

        // reflexivity
        assertTrue("Token must be equal to itself", tokenA.equals(tokenA));

        // comparison with null must return false
        assertFalse("Token must not be equal to null", tokenA.equals(null));

        // comparison with an object of a different class must return false
        assertFalse("Token must not be equal to an unrelated object", tokenA.equals("some string"));

        // different type
        Token tokenDiffType = new Token(Token.Type.START_TOKEN, "value");
        assertFalse("Tokens with different type must not be equal", tokenA.equals(tokenDiffType));

        // different value
        Token tokenDiffValue = new Token(Token.Type.LITERAL, "other");
        assertFalse("Tokens with different value must not be equal", tokenA.equals(tokenDiffValue));
    }
}
