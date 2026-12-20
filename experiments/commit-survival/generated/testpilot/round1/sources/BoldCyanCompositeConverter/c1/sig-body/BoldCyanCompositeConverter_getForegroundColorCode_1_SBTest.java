package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.*;

public class BoldCyanCompositeConverter_getForegroundColorCode_1_SBTest {

    // Subclass that exposes the protected method for testing
    private static class TestConverter extends BoldCyanCompositeConverter<Object> {
        public String callGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestConverter converter = new TestConverter();
        // The event is irrelevant for this converter, so we can pass null
        String result = converter.callGetForegroundColorCode(null);
        String expected = ANSIConstants.BOLD + ANSIConstants.CYAN_FG;
        assertEquals("The foreground color code should be BOLD + CYAN_FG", expected, result);
    }
}
