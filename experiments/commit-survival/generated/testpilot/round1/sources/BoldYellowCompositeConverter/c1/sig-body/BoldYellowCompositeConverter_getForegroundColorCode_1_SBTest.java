package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldYellowCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BoldYellowCompositeConverter_getForegroundColorCode_1_SBTest {

    /**
     * Subclass that exposes the protected {@code getForegroundColorCode} method as public
     * for testing purposes.
     */
    private static class TestableBoldYellowCompositeConverter extends BoldYellowCompositeConverter<Object> {
        public String invokeGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        // Arrange
        TestableBoldYellowCompositeConverter converter = new TestableBoldYellowCompositeConverter();
        Object dummyEvent = new Object(); // the event is irrelevant for this converter

        // Act
        String result = converter.invokeGetForegroundColorCode(dummyEvent);

        // Assert
        String expected = ANSIConstants.BOLD + ANSIConstants.YELLOW_FG;
        assertEquals("The foreground color code should be BOLD + YELLOW_FG", expected, result);
    }
}
