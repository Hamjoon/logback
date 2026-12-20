package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.*;

public class RedCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() {
        // RedCompositeConverter is generic; we can use Object as the type argument.
        RedCompositeConverter<Object> converter = new RedCompositeConverter<>();

        // The protected method is accessible because the test resides in the same package.
        String fgCode = converter.getForegroundColorCode(null);

        // According to Logback's AnsiConstants, the red foreground code is "31".
        assertEquals("31", fgCode);
    }
}
