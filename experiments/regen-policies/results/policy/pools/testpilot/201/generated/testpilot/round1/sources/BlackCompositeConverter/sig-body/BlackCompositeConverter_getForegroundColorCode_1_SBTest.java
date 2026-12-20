package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.*;

public class BlackCompositeConverter_getForegroundColorCode_1_SBTest {

    // Subclass that makes the protected method accessible for testing
    private static class TestConverter extends BlackCompositeConverter<Object> {
        public String callGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestConverter converter = new TestConverter();
        // The method does not depend on the event, so any object (or null) works
        String colorCode = converter.callGetForegroundColorCode(new Object());
        assertEquals(ANSIConstants.BLACK_FG, colorCode);
    }
}
