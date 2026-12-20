package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Token_getValue_2_SBTest {

    @Test
    public void testGetValue() {
        // Test with a regular non‑null value
        Token tokenWithValue = new Token(Token.LITERAL, "sampleValue");
        assertEquals("sampleValue", tokenWithValue.getValue());

        // Test with a null value to ensure the getter returns null unchanged.
        // Cast null to String to disambiguate the constructor overload.
        Token tokenWithNull = new Token(Token.LITERAL, (String) null);
        assertNull(tokenWithNull.getValue());
    }
}
