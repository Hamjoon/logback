package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;

public class Token_toString_3_STest {

    @Test
    public void testToString() {
        // Prepare token data
        Token.Type type = Token.Type.LITERAL;   // any valid enum constant
        String value = "testValue";
        int start = 10;
        int end = 20;

        // Create the token using the available constructor
        Token token = new Token(type, value);
        // Set the start/end indices (the Token class provides setters for these)
        token.setStart(start);
        token.setEnd(end);

        // Invoke toString()
        String result = token.toString();

        // Basic sanity checks
        assertNotNull("Token.toString() should never return null", result);
        assertTrue("Token.toString() should contain the token's value", result.contains(value));
        assertTrue("Token.toString() should contain the token's type", result.contains(type.name()));
        assertTrue("Token.toString() should contain the token's start index", result.contains(String.valueOf(start)));
        assertTrue("Token.toString() should contain the token's end index", result.contains(String.valueOf(end)));
    }
}
