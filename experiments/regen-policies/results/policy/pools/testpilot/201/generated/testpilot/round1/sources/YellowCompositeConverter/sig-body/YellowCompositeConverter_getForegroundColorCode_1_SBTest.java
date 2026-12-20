package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.YellowCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class YellowCompositeConverter_getForegroundColorCode_1_SBTest {

    /**
     * A concrete subclass that exposes the protected {@code getForegroundColorCode}
     * method for testing.
     */
    private static class TestConverter extends YellowCompositeConverter<Object> {
        String invoke(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestConverter converter = new TestConverter();

        // The method does not depend on the event, so we can pass null.
        String result = converter.invoke(null);

        // Verify that the returned ANSI code matches the constant defined for yellow.
        assertEquals("The foreground color code should be the yellow ANSI constant",
                ANSIConstants.YELLOW_FG, result);
    }
}
