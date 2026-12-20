package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.*;

public class BlueCompositeConverter_getForegroundColorCode_1_SBTest {

    // Subclass that exposes the protected method for testing
    private static class TestBlueCompositeConverter extends BlueCompositeConverter<Object> {
        public String callGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestBlueCompositeConverter converter = new TestBlueCompositeConverter();
        String result = converter.callGetForegroundColorCode(new Object());
        assertEquals(ANSIConstants.BLUE_FG, result);
    }
}
