package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldGreenCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BoldGreenCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() {
        // BoldGreenCompositeConverter does not depend on the event, so we can pass null.
        BoldGreenCompositeConverter<Object> converter = new BoldGreenCompositeConverter<>();
        String actualCode = converter.getForegroundColorCode(null);
        String expectedCode = ANSIConstants.BOLD + ANSIConstants.GREEN_FG;
        assertEquals("The foreground color code should be the ANSI bold‑green sequence",
                     expectedCode, actualCode);
    }
}
