package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.*;

public class CyanCompositeConverter_getForegroundColorCode_1_SBTest {

    /**
     * A concrete subclass that exposes the protected {@code getForegroundColorCode}
     * method for testing purposes.
     */
    private static class TestCyanCompositeConverter extends CyanCompositeConverter<Object> {
        public String callGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        // Arrange
        TestCyanCompositeConverter converter = new TestCyanCompositeConverter();

        // Act
        String result = converter.callGetForegroundColorCode(null); // event is irrelevant

        // Assert
        assertEquals(ANSIConstants.CYAN_FG, result);
    }
}
