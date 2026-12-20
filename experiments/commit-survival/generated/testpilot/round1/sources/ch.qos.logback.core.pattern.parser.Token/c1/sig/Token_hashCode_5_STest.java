package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Token;
import org.junit.Test;
import static org.junit.Assert.*;

public class Token_hashCode_5_STest {

    @Test
    public void testHashCode() {
        // two tokens with same type and same non‑null value must have identical hash codes
        Token t1 = new Token(Token.LITERAL, "abc");
        Token t2 = new Token(Token.LITERAL, "abc");
        assertEquals("Equal tokens must have the same hashCode", t1.hashCode(), t2.hashCode());

        // a token with a different type should (very likely) produce a different hash code
        Token t3 = new Token(Token.FORMAT_MODIFIER, "abc");
        assertNotEquals("Different type should change hashCode", t1.hashCode(), t3.hashCode());

        // tokens with null values should also respect the contract
        Token t4 = new Token(Token.LITERAL, null);
        Token t5 = new Token(Token.LITERAL, null);
        assertEquals("Tokens with null value must have the same hashCode", t4.hashCode(), t5.hashCode());

        // hashCode must be consistent across multiple invocations
        int repeated = t1.hashCode();
        assertEquals(repeated, t1.hashCode());
        assertEquals(repeated, t1.hashCode());
    }
}
