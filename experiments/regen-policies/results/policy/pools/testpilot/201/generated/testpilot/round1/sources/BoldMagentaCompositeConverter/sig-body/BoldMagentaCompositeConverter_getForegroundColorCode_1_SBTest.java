package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.*;

public class BoldMagentaCompositeConverter_getForegroundColorCode_1_SBTest {

    // Subclass that exposes the protected method for testing
    private static class TestConverter extends BoldMagentaCompositeConverter<Object> {
        public String callGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestConverter converter = new TestConverter();
        // The event is irrelevant for this converter, so we can pass null
        String actual = converter.callGetForegroundColorCode(null);
        String expected = ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG;
        assertEquals("The foreground color code should be BOLD + MAGENTA_FG", expected, actual);
    }
}
