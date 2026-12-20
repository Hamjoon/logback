package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.*;

public class GreenCompositeConverter_getForegroundColorCode_1_STest {

    // A small concrete subclass that exposes the protected method for testing
    private static class TestableGreenCompositeConverter extends GreenCompositeConverter<Object> {
        String getCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestableGreenCompositeConverter converter = new TestableGreenCompositeConverter();

        // The method should return the ANSI foreground color code for green, which is "32"
        String result = converter.getCode(null); // event is irrelevant for this implementation
        assertEquals("32", result);
    }
}
