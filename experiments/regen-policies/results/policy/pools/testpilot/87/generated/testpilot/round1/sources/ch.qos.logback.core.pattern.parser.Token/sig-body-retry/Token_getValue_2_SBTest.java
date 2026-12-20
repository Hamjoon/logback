package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Token_getValue_2_SBTest {

    @Test
    public void testGetValue() {
        // Normal non‑null value
        Token tokenWithValue = new Token(0, "sampleValue");
        assertEquals("sampleValue", tokenWithValue.getValue());

        // Null value should be returned as null – cast to String to avoid ambiguity
        Token tokenWithNull = new Token(1, (String) null);
        assertNull(tokenWithNull.getValue());
    }
}
