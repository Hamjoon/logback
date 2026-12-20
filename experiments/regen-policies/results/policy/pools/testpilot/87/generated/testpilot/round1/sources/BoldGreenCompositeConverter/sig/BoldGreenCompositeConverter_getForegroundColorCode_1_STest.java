package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldGreenCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BoldGreenCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() {
        // BoldGreenCompositeConverter does not use the event argument, so we can pass null.
        BoldGreenCompositeConverter<Object> converter = new BoldGreenCompositeConverter<>();

        String actual = converter.getForegroundColorCode(null);
        String expected = ANSIConstants.BOLD + ANSIConstants.GREEN;

        assertEquals("The foreground color code should be bold green (BOLD + GREEN).", expected, actual);
        assertNotNull("The returned color code must not be null.", actual);
        assertFalse("The returned color code should not be empty.", actual.isEmpty());
    }
}
