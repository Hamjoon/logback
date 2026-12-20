package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldWhiteCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BoldWhiteCompositeConverter_getForegroundColorCode_1_SBTest {

    // Subclass that exposes the protected method for testing
    private static class TestConverter extends BoldWhiteCompositeConverter<Object> {
        public String callGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestConverter converter = new TestConverter();
        // The event is irrelevant for this converter; pass null
        String result = converter.callGetForegroundColorCode(null);
        String expected = ANSIConstants.BOLD + ANSIConstants.WHITE_FG;
        assertEquals("Foreground color code should be BOLD + WHITE_FG", expected, result);
    }
}
