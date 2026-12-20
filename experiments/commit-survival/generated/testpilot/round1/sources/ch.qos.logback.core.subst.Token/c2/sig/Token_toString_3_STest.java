package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Token;
import org.junit.Test;
import static org.junit.Assert.*;

public class Token_toString_3_STest {

    @Test
    public void testToString() {
        // Create a Token with known fields
        int type = 42;
        String value = "testValue";
        int start = 10;
        int end = 20;
        Token token = new Token(type, value, start, end);

        // Invoke toString()
        String result = token.toString();

        // Basic sanity checks
        assertNotNull("Token.toString() should never return null", result);
        assertTrue("Token.toString() should contain the token's value", result.contains(value));
        assertTrue("Token.toString() should contain the token's type", result.contains(String.valueOf(type)));
        assertTrue("Token.toString() should contain the token's start index", result.contains(String.valueOf(start)));
        assertTrue("Token.toString() should contain the token's end index", result.contains(String.valueOf(end)));
    }
}
