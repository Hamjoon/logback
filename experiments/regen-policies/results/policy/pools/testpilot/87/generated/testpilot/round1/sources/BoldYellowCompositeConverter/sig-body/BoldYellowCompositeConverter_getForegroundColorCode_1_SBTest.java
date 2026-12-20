package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldYellowCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BoldYellowCompositeConverter_getForegroundColorCode_1_SBTest {

    /**
     * Subclass that exposes the protected {@code getForegroundColorCode} method as public
     * so it can be invoked from the test.
     */
    private static class TestableBoldYellowCompositeConverter extends BoldYellowCompositeConverter<Object> {
        @Override
        public String getForegroundColorCode(Object event) {
            // Call the original protected implementation
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        // Arrange
        TestableBoldYellowCompositeConverter converter = new TestableBoldYellowCompositeConverter();
        Object dummyEvent = new Object(); // the event is irrelevant for this converter

        // Act
        String actual = converter.getForegroundColorCode(dummyEvent);

        // Assert
        String expected = ANSIConstants.BOLD + ANSIConstants.YELLOW_FG;
        assertEquals("The foreground color code should be BOLD + YELLOW_FG", expected, actual);
    }
}
