package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BlackCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BlackCompositeConverter_getForegroundColorCode_1_SBTest {

    // Simple concrete subclass to expose the protected method for testing
    private static class TestConverter extends BlackCompositeConverter<Object> {
        String invokeGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestConverter converter = new TestConverter();
        // The event argument is irrelevant for BlackCompositeConverter; pass null
        String result = converter.invokeGetForegroundColorCode(null);
        assertEquals("The foreground color code should be the ANSI black code",
                     ANSIConstants.BLACK_FG, result);
    }
}
