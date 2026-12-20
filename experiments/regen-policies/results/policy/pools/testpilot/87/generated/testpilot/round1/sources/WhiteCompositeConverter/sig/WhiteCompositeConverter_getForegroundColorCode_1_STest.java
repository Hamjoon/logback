package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.*;

public class WhiteCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() {
        // WhiteCompositeConverter does not depend on the event, so we can pass null.
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();
        String colorCode = converter.getForegroundColorCode(null);
        // According to Logback's implementation, white foreground color code should be "37".
        assertNotNull("Color code should not be null", colorCode);
        assertEquals("Foreground color code for white should be \"37\"", "37", colorCode);
    }
}
