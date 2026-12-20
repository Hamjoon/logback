package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.GrayCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class GrayCompositeConverter_getForegroundColorCode_1_STest {

    /**
     * A thin wrapper that makes the protected {@code getForegroundColorCode}
     * method visible for testing.
     */
    private static class TestGrayCompositeConverter extends GrayCompositeConverter<Object> {
        String invokeGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestGrayCompositeConverter converter = new TestGrayCompositeConverter();

        // The method does not depend on the event, so we can pass any object (including null)
        String result = converter.invokeGetForegroundColorCode(null);

        // GrayCompositeConverter is expected to return the ANSI gray foreground code.
        assertEquals("The foreground color code should be the ANSI gray code",
                ANSIConstants.GRAY_FG, result);
    }
}
