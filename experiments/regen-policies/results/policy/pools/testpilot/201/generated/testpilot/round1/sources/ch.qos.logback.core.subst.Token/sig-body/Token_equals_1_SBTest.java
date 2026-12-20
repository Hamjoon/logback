package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Token;
import org.junit.Test;
import static org.junit.Assert.*;

public class Token_equals_1_SBTest {

    @Test
    public void testEquals() {
        // same instance – should be true
        Token tokenA = new Token(Token.TokenType.LITERAL, "payload");
        assertTrue(tokenA.equals(tokenA));

        // equal type and payload – should be true
        Token tokenB = new Token(Token.TokenType.LITERAL, "payload");
        assertTrue(tokenA.equals(tokenB));
        assertTrue(tokenB.equals(tokenA));

        // different payload – should be false
        Token tokenC = new Token(Token.TokenType.LITERAL, "different");
        assertFalse(tokenA.equals(tokenC));

        // different type – should be false
        Token tokenD = new Token(Token.TokenType.START_TOKEN, "payload");
        assertFalse(tokenA.equals(tokenD));

        // null comparison – should be false
        assertFalse(tokenA.equals(null));

        // different class – should be false
        assertFalse(tokenA.equals("some string"));

        // both payloads null – should be true
        Token tokenE = new Token(Token.TokenType.LITERAL, null);
        Token tokenF = new Token(Token.TokenType.LITERAL, null);
        assertTrue(tokenE.equals(tokenF));

        // one payload null, the other not – should be false
        assertFalse(tokenE.equals(tokenA));
    }
}
