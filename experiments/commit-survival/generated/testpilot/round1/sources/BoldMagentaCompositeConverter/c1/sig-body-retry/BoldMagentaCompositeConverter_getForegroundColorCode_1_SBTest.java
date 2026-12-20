package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldMagentaCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BoldMagentaCompositeConverter_getForegroundColorCode_1_SBTest {

    /**
     * A concrete subclass that makes the protected {@code getForegroundColorCode}
     * method visible for testing.
     */
    private static class TestConverter extends BoldMagentaCompositeConverter<Object> {
        public String exposeGetForegroundColorCode(Object event) {
            return getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        // Arrange
        TestConverter converter = new TestConverter();

        // Act
        String actual = converter.exposeGetForegroundColorCode(new Object());

        // Assert
        String expected = ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG;
        assertEquals("The foreground color code should be BOLD + MAGENTA_FG", expected, actual);
    }
}
