package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.CyanCompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyanCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() {
        // CyanCompositeConverter is generic; we can use Object as the event type.
        CyanCompositeConverter<Object> converter = new CyanCompositeConverter<>();

        // The protected method is accessible because this test class is in the same package.
        String colorCode = converter.getForegroundColorCode(null);

        // According to Logback's AnsiConstants, cyan foreground is "\u001b[36m".
        assertEquals("\u001b[36m", colorCode);
    }
}
