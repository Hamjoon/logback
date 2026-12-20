package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Token;
import org.junit.Test;
import static org.junit.Assert.*;

public class Token_getValue_2_SBTest {

    @Test
    public void testGetValue() {
        // Normal non‑null value
        Token tokenWithValue = new Token(0, "sampleValue");
        assertEquals("sampleValue", tokenWithValue.getValue());

        // Null value should be returned as null
        Token tokenWithNull = new Token(1, null);
        assertNull(tokenWithNull.getValue());
    }
}
