package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;

public class Token_hashCode_2_STest {

    @Test
    public void testHashCode() {
        // two tokens with identical state must have identical hash codes
        Token t1 = new Token(Token.Type.LITERAL, "test");
        Token t2 = new Token(Token.Type.LITERAL, "test");
        assertEquals("Identical tokens should have the same hashCode", t1.hashCode(), t2.hashCode());

        // tokens that differ only by the token string should (normally) have different hash codes
        Token t3 = new Token(Token.Type.LITERAL, "different");
        assertNotEquals("Tokens with different strings should have different hashCodes", t1.hashCode(), t3.hashCode());

        // tokens that differ only by the type should have different hash codes
        Token t4 = new Token(Token.Type.START, "test");
        assertNotEquals("Tokens with different types should have different hashCodes", t1.hashCode(), t4.hashCode());

        // null token handling – two tokens with null string and same type must have the same hash code
        Token t5 = new Token(Token.Type.LITERAL, null);
        Token t6 = new Token(Token.Type.LITERAL, null);
        assertEquals("Tokens with null strings should have the same hashCode", t5.hashCode(), t6.hashCode());

        // hashCode must be consistent across multiple invocations
        int firstHash = t1.hashCode();
        assertEquals("hashCode must be consistent (first call)", firstHash, t1.hashCode());
        assertEquals("hashCode must be consistent (second call)", firstHash, t1.hashCode());
    }
}
