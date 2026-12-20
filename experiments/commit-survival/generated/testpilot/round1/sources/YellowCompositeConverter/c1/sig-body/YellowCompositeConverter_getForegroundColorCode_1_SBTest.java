package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.YellowCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class YellowCompositeConverter_getForegroundColorCode_1_SBTest {

    // Subclass that exposes the protected method for testing
    private static class TestConverter extends YellowCompositeConverter<Object> {
        public String callGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestConverter converter = new TestConverter();
        // The event is irrelevant for YellowCompositeConverter; pass any object (including null)
        String result = converter.callGetForegroundColorCode(new Object());
        assertEquals(ANSIConstants.YELLOW_FG, result);
    }
}
