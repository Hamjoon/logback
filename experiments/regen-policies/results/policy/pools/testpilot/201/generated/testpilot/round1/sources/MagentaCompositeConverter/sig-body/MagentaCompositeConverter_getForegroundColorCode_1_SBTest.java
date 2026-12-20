package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.MagentaCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class MagentaCompositeConverter_getForegroundColorCode_1_SBTest {

    // Simple concrete subclass to expose the protected method
    private static class TestConverter extends MagentaCompositeConverter<Object> {
        String invokeGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestConverter converter = new TestConverter();
        // The method does not use the event, so we can pass null
        String result = converter.invokeGetForegroundColorCode(null);
        assertEquals("The foreground color code should be the magenta ANSI code",
                ANSIConstants.MAGENTA_FG, result);
    }
}
