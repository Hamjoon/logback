package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Token_equals_6_STest {

    @Test
    public void testEquals() {
        // Tokens with identical type and value should be equal
        Token tokenA = new Token(1, "value");
        Token tokenB = new Token(1, "value");
        assertTrue("Tokens with same type and value must be equal", tokenA.equals(tokenB));
        assertTrue("Equality must be symmetric", tokenB.equals(tokenA));

        // Token compared with null must return false
        assertFalse("Token should not be equal to null", tokenA.equals(null));

        // Token compared with an object of another class must return false
        assertFalse("Token should not be equal to an unrelated object", tokenA.equals(new Object()));

        // Tokens with different values must not be equal
        Token tokenDiffValue = new Token(1, "different");
        assertFalse("Tokens with different values must not be equal", tokenA.equals(tokenDiffValue));

        // Tokens with different types must not be equal
        Token tokenDiffType = new Token(2, "value");
        assertFalse("Tokens with different types must not be equal", tokenA.equals(tokenDiffType));
    }
}
