package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.*;

public class MagentaCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() {
        // MagentaCompositeConverter is generic; we can use a raw type for the test.
        MagentaCompositeConverter<Object> converter = new MagentaCompositeConverter<>();

        // The protected method is accessible because this test class is in the same package.
        // According to Logback's ANSI color codes, magenta corresponds to "35".
        String colorCode = converter.getForegroundColorCode(null);

        assertNotNull("The color code should not be null", colorCode);
        assertEquals("Magenta foreground color code should be \"35\"", "35", colorCode);
    }
}
