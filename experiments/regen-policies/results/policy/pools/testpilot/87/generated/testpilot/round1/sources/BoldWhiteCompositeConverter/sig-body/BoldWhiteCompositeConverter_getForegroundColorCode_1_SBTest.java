package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldWhiteCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BoldWhiteCompositeConverter_getForegroundColorCode_1_SBTest {

    // Helper subclass to expose the protected method for testing
    private static class TestableBoldWhiteCompositeConverter extends BoldWhiteCompositeConverter<Object> {
        public String callGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestableBoldWhiteCompositeConverter converter = new TestableBoldWhiteCompositeConverter();

        // The event is irrelevant for this converter; pass null
        String result = converter.callGetForegroundColorCode(null);

        // Expected ANSI code is BOLD + WHITE_FG
        String expected = ANSIConstants.BOLD + ANSIConstants.WHITE_FG;

        assertEquals("The foreground color code should be BOLD + WHITE_FG", expected, result);
    }
}
