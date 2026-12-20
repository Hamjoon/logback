package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldMagentaCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BoldMagentaCompositeConverter_getForegroundColorCode_1_STest {

    /**
     * Helper subclass that makes the protected {@code getForegroundColorCode}
     * method accessible for testing.
     */
    private static class TestableBoldMagentaCompositeConverter extends BoldMagentaCompositeConverter<Object> {
        public String callGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        // Arrange
        TestableBoldMagentaCompositeConverter converter = new TestableBoldMagentaCompositeConverter();

        // Act
        String result = converter.callGetForegroundColorCode(null); // the event is not used

        // Assert
        String expected = ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG;
        assertNotNull("The returned color code should not be null", result);
        assertEquals("BoldMagentaCompositeConverter should return the bold magenta ANSI code",
                expected, result);
    }
}
