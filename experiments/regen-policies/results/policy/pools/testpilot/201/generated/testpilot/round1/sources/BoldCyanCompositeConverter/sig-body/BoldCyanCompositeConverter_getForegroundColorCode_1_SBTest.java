package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldCyanCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BoldCyanCompositeConverter_getForegroundColorCode_1_SBTest {

    /**
     * Subclass that exposes the protected {@code getForegroundColorCode} method
     * as a public method for testing purposes.
     */
    private static class TestBoldCyanCompositeConverter extends BoldCyanCompositeConverter<Object> {
        public String callGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        // Arrange
        TestBoldCyanCompositeConverter converter = new TestBoldCyanCompositeConverter();
        Object dummyEvent = new Object(); // the event is irrelevant for this converter

        // Act
        String result = converter.callGetForegroundColorCode(dummyEvent);

        // Assert
        String expected = ANSIConstants.BOLD + ANSIConstants.CYAN_FG;
        assertEquals("The foreground color code should be BOLD + CYAN_FG", expected, result);
    }
}
