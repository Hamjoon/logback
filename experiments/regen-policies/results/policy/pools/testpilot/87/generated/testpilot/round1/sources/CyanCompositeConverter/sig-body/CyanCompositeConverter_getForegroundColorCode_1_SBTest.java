package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.CyanCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyanCompositeConverter_getForegroundColorCode_1_SBTest {

    // Simple concrete subclass that exposes the protected method for testing
    private static class TestCyanCompositeConverter extends CyanCompositeConverter<Object> {
        String invokeGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestCyanCompositeConverter converter = new TestCyanCompositeConverter();
        // The method does not depend on the event, so we can pass null
        String result = converter.invokeGetForegroundColorCode(null);
        assertEquals("The foreground color code should be the cyan ANSI constant",
                ANSIConstants.CYAN_FG, result);
    }
}
