package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldBlueCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BoldBlueCompositeConverter_getForegroundColorCode_1_STest {

    // Subclass that exposes the protected method for testing
    private static class TestBoldBlueCompositeConverter extends BoldBlueCompositeConverter<Object> {
        public String callGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestBoldBlueCompositeConverter converter = new TestBoldBlueCompositeConverter();
        // The event is not used by the implementation, so we can pass any object (including null)
        String result = converter.callGetForegroundColorCode(new Object());
        String expected = ANSIConstants.BOLD + ANSIConstants.BLUE_FG;
        assertEquals("The foreground color code should be bold blue", expected, result);
    }
}
