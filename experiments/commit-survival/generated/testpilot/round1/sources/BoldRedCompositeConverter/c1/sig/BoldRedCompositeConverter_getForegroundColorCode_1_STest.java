package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldRedCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BoldRedCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() {
        // BoldRedCompositeConverter is generic; we can use a raw type or specify a dummy type.
        BoldRedCompositeConverter<Object> converter = new BoldRedCompositeConverter<>();

        // The protected method is accessible because this test resides in the same package.
        String actualCode = converter.getForegroundColorCode(null);

        // Expected ANSI code for bold red: BOLD + RED foreground.
        String expectedCode = ANSIConstants.BOLD + ANSIConstants.RED_FG;

        assertEquals("The foreground color code should be bold red", expectedCode, actualCode);
    }
}
