package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldWhiteCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BoldWhiteCompositeConverter_getForegroundColorCode_1_STest {

    /**
     * Subclass that exposes the protected {@code getForegroundColorCode} method for testing.
     */
    private static class TestableBoldWhiteCompositeConverter extends BoldWhiteCompositeConverter<Object> {
        public String callGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        // Arrange
        TestableBoldWhiteCompositeConverter converter = new TestableBoldWhiteCompositeConverter();
        Object dummyEvent = new Object(); // the implementation does not use the event

        // Act
        String actual = converter.callGetForegroundColorCode(dummyEvent);

        // Assert
        String expected = ANSIConstants.BOLD + ANSIConstants.WHITE_FG;
        assertEquals("The foreground color code should be bold white", expected, actual);
    }
}
