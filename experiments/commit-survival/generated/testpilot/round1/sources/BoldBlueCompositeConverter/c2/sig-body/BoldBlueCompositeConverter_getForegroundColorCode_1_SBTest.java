package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldBlueCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BoldBlueCompositeConverter_getForegroundColorCode_1_SBTest {

    /**
     * Exposes the protected {@code getForegroundColorCode} method via a public wrapper
     * so that it can be invoked from the test.
     */
    private static class TestableBoldBlueCompositeConverter<E> extends BoldBlueCompositeConverter<E> {
        public String invokeGetForegroundColorCode(E event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        // Arrange: create a converter instance (event is irrelevant for this implementation)
        TestableBoldBlueCompositeConverter<Object> converter = new TestableBoldBlueCompositeConverter<>();

        // Act: call the protected method through the public wrapper
        String result = converter.invokeGetForegroundColorCode(null);

        // Assert: the result must be the concatenation of BOLD and BLUE_FG constants
        String expected = ANSIConstants.BOLD + ANSIConstants.BLUE_FG;
        assertEquals("Foreground color code should be BOLD + BLUE_FG", expected, result);
    }
}
