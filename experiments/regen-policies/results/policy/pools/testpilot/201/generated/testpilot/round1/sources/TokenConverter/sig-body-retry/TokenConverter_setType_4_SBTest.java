package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.TokenConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class TokenConverter_setType_4_SBTest {

    @Test
    public void testSetType() {
        // TokenConverter does not have a no‑arg constructor; it requires an initial type.
        // Initialise it with a neutral value (e.g., 0) before exercising the setter.
        TokenConverter tokenConverter = new TokenConverter(0);

        // initial type should be the default (usually 0). Verify that setting works.
        tokenConverter.setType(5);
        assertEquals("Type should be set to 5", 5, tokenConverter.getType());

        // Change to another positive value
        tokenConverter.setType(123);
        assertEquals("Type should be updated to 123", 123, tokenConverter.getType());

        // Change to a negative value (even if not typical, the setter should store it)
        tokenConverter.setType(-1);
        assertEquals("Type should be updated to -1", -1, tokenConverter.getType());

        // Finally, reset to zero
        tokenConverter.setType(0);
        assertEquals("Type should be reset to 0", 0, tokenConverter.getType());
    }
}
