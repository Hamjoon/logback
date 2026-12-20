package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.*;

public class RedCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() {
        // RedCompositeConverter is a concrete class; we can instantiate it directly.
        RedCompositeConverter<Object> converter = new RedCompositeConverter<>();

        // The method is protected, but we are in the same package, so we can call it.
        String result = converter.getForegroundColorCode(null);

        // According to Logback's AnsiConstants, the red foreground code is "\u001b[31m".
        assertEquals("\u001b[31m", result);
    }
}
