package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldGreenCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BoldGreenCompositeConverter_getForegroundColorCode_1_SBTest {

    /**
     * Concrete subclass that exposes the protected {@code getForegroundColorCode}
     * method for testing.
     */
    private static class TestConverter extends BoldGreenCompositeConverter<Object> {
        public String callGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestConverter converter = new TestConverter();

        // The event is irrelevant for this converter; pass {@code null}
        String actual = converter.callGetForegroundColorCode(null);
        String expected = ANSIConstants.BOLD + ANSIConstants.GREEN_FG;

        assertEquals("The foreground color code should be BOLD + GREEN_FG", expected, actual);
    }
}
