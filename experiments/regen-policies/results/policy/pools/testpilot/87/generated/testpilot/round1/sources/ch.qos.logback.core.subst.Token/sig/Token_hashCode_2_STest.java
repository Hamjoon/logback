package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Token;
import org.junit.Test;
import static org.junit.Assert.*;

public class Token_hashCode_2_STest {

    @Test
    public void testHashCode() {
        // two tokens with identical state must have identical hash codes
        Token t1 = new Token(Token.LITERAL_TOKEN, "test");
        Token t2 = new Token(Token.LITERAL_TOKEN, "test");
        assertEquals("Identical tokens should have the same hashCode", t1.hashCode(), t2.hashCode());

        // tokens that differ only by the token string should (normally) have different hash codes
        Token t3 = new Token(Token.LITERAL_TOKEN, "different");
        assertNotEquals("Tokens with different strings should have different hashCodes", t1.hashCode(), t3.hashCode());

        // tokens that differ only by the type should have different hash codes
        Token t4 = new Token(Token.START_TOKEN, "test");
        assertNotEquals("Tokens with different types should have different hashCodes", t1.hashCode(), t4.hashCode());

        // null token handling – two tokens with null string and same type must have the same hash code
        Token t5 = new Token(Token.LITERAL_TOKEN, null);
        Token t6 = new Token(Token.LITERAL_TOKEN, null);
        assertEquals("Tokens with null strings should have the same hashCode", t5.hashCode(), t6.hashCode());

        // hashCode must be consistent across multiple invocations
        int firstHash = t1.hashCode();
        assertEquals("hashCode must be consistent (first call)", firstHash, t1.hashCode());
        assertEquals("hashCode must be consistent (second call)", firstHash, t1.hashCode());
    }
}
