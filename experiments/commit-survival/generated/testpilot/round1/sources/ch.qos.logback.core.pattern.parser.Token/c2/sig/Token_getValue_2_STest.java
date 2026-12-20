package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Token;
import org.junit.Test;
import static org.junit.Assert.*;

public class Token_getValue_2_STest {

    @Test
    public void testGetValue() {
        // Normal (non‑null) value
        Token token = new Token(Token.LITERAL, "sampleValue");
        assertEquals("sampleValue", token.getValue());

        // Null value – the getter should simply return null without throwing
        Token nullToken = new Token(Token.LITERAL, null);
        assertNull(nullToken.getValue());
    }
}
