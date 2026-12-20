package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Token_getValue_2_STest {

    @Test
    public void testGetValue() {
        // Token with a non‑null value
        Token token = new Token(Token.LITERAL, "testValue");
        assertEquals("testValue", token.getValue());

        // Token with a null value (allowed by the constructor)
        Token nullToken = new Token(Token.LITERAL, (String) null);
        assertNull(nullToken.getValue());
    }
}
