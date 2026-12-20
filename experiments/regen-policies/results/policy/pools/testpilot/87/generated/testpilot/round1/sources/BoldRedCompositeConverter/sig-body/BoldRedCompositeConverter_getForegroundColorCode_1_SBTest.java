package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldRedCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BoldRedCompositeConverter_getForegroundColorCode_1_SBTest {

    /**
     * Helper subclass that exposes the protected {@code getForegroundColorCode}
     * method as a public one so it can be invoked from the test.
     */
    private static class TestableBoldRedCompositeConverter extends BoldRedCompositeConverter<Object> {
        public String invokeGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        // Arrange
        TestableBoldRedCompositeConverter converter = new TestableBoldRedCompositeConverter();

        // Act
        String result = converter.invokeGetForegroundColorCode(null); // event is irrelevant

        // Assert
        String expected = ANSIConstants.BOLD + ANSIConstants.RED_FG;
        assertEquals("The foreground color code should be BOLD + RED_FG", expected, result);
    }
}
