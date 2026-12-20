package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.*;

public class CyanCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() {
        // CyanCompositeConverter is generic; we can use Object as the event type.
        CyanCompositeConverter<Object> converter = new CyanCompositeConverter<>();

        // The protected method is accessible because this test class is in the same package.
        String colorCode = converter.getForegroundColorCode(null);

        // In Logback's AnsiConstants the cyan foreground code is defined as "36"
        // (the surrounding escape sequence and trailing 'm' are added by the
        // surrounding pattern logic, not by this method itself).
        assertEquals("36", colorCode);
    }
}
