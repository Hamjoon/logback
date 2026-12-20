package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BlueCompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class BlueCompositeConverter_getForegroundColorCode_1_STest {

    // Helper subclass to expose the protected method as public for testing
    private static class TestableBlueCompositeConverter extends BlueCompositeConverter<Object> {
        public String getCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestableBlueCompositeConverter converter = new TestableBlueCompositeConverter();
        // The method returns only the numeric part of the ANSI code (without the ESC character and trailing 'm')
        String expected = "34";
        String actual = converter.getCode(new Object());
        assertEquals(expected, actual);
    }
}
