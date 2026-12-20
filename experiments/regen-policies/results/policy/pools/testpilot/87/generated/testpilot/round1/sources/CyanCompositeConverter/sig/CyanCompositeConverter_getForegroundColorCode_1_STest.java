package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.CyanCompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyanCompositeConverter_getForegroundColorCode_1_STest {

    /**
     * Subclass that exposes the protected {@code getForegroundColorCode} method for testing.
     */
    private static class TestCyanCompositeConverter extends CyanCompositeConverter<Object> {
        public String callGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestCyanCompositeConverter converter = new TestCyanCompositeConverter();
        // The expected ANSI escape sequence for cyan foreground color.
        String expected = "\u001b[36m";
        String actual = converter.callGetForegroundColorCode(new Object());
        assertEquals("CyanCompositeConverter should return the ANSI cyan foreground code", expected, actual);
    }
}
