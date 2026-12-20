package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.GrayCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class GrayCompositeConverter_getForegroundColorCode_1_SBTest {

    /**
     * Subclass that exposes the protected {@code getForegroundColorCode} method as public
     * so it can be invoked from the test.
     */
    private static class TestGrayCompositeConverter extends GrayCompositeConverter<Object> {
        public String callGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        // Arrange
        TestGrayCompositeConverter converter = new TestGrayCompositeConverter();

        // Act
        String result = converter.callGetForegroundColorCode(null); // event is irrelevant for this implementation

        // Assert
        String expected = ANSIConstants.BOLD + ANSIConstants.BLACK_FG;
        assertEquals("GrayCompositeConverter should return BOLD + BLACK_FG as the foreground color code",
                     expected, result);
    }
}
