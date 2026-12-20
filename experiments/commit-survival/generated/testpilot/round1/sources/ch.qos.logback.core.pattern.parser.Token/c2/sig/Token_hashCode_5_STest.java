package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Token_hashCode_5_STest {

    @Test
    public void testHashCode() {
        // two tokens with identical state should have identical hash codes
        Token tokenA = new Token(1, "sameValue");
        Token tokenB = new Token(1, "sameValue");

        // consistency: repeated calls return the same value
        int firstHash = tokenA.hashCode();
        assertEquals("hashCode should be consistent across invocations", firstHash, tokenA.hashCode());

        // equality of hash codes for equal tokens
        assertEquals("Tokens with same type and value must have equal hashCodes", tokenA.hashCode(), tokenB.hashCode());

        // tokens that differ in type should (very likely) have different hash codes
        Token tokenDiffType = new Token(2, "sameValue");
        assertNotEquals("Different type should lead to different hashCodes", tokenA.hashCode(), tokenDiffType.hashCode());

        // tokens that differ in value should (very likely) have different hash codes
        Token tokenDiffValue = new Token(1, "differentValue");
        assertNotEquals("Different value should lead to different hashCodes", tokenA.hashCode(), tokenDiffValue.hashCode());
    }
}
