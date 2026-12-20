package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.*;

public class CyanCompositeConverter_getForegroundColorCode_1_SBTest {

    /**
     * A concrete subclass that exposes the protected {@code getForegroundColorCode}
     * method for testing purposes.
     */
    private static class TestCyanCompositeConverter extends CyanCompositeConverter<Object> {
        public String invokeGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        // Arrange
        TestCyanCompositeConverter converter = new TestCyanCompositeConverter();
        Object dummyEvent = new Object(); // the event is irrelevant for this converter

        // Act
        String colorCode = converter.invokeGetForegroundColorCode(dummyEvent);

        // Assert
        assertEquals("The foreground color code should be the cyan ANSI constant",
                ANSIConstants.CYAN_FG, colorCode);
    }
}
