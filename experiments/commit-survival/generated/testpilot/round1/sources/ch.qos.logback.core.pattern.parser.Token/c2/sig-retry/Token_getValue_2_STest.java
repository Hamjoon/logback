package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Token_getValue_2_STest {

    @Test
    public void testGetValue() {
        // Normal (non‑null) value
        Token token = new Token(Token.LITERAL, "sampleValue");
        assertEquals("sampleValue", token.getValue());

        // Null value – the getter should simply return null without throwing
        // Cast null to String to disambiguate the constructor overload.
        Token nullToken = new Token(Token.LITERAL, (String) null);
        assertNull(nullToken.getValue());
    }
}
