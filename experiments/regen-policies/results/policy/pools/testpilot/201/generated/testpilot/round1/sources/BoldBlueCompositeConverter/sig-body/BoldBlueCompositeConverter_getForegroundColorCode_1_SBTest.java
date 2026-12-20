package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.*;

public class BoldBlueCompositeConverter_getForegroundColorCode_1_SBTest {

    /**
     * A concrete subclass that exposes the protected {@code getForegroundColorCode}
     * method for testing.
     */
    private static class TestableBoldBlueCompositeConverter extends BoldBlueCompositeConverter<Object> {
        @Override
        public String getForegroundColorCode(Object event) {
            // Call the original protected implementation
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        // Arrange
        TestableBoldBlueCompositeConverter converter = new TestableBoldBlueCompositeConverter();
        // The event is irrelevant for this converter; pass null.
        Object dummyEvent = null;

        // Act
        String result = converter.getForegroundColorCode(dummyEvent);

        // Assert
        String expected = ANSIConstants.BOLD + ANSIConstants.BLUE_FG;
        assertEquals("The foreground color code should be BOLD + BLUE_FG", expected, result);
    }
}
