package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldBlueCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BoldBlueCompositeConverter_getForegroundColorCode_1_SBTest {

    /**
     * Verifies that {@code BoldBlueCompositeConverter#getForegroundColorCode(Object)}
     * always returns the concatenation of {@link ANSIConstants#BOLD} and
     * {@link ANSIConstants#BLUE_FG}, regardless of the supplied event.
     */
    @Test
    public void testGetForegroundColorCode() {
        // Create a concrete subclass that exposes the protected method.
        class TestConverter extends BoldBlueCompositeConverter<Object> {
            String expose(Object event) {
                return super.getForegroundColorCode(event);
            }
        }

        TestConverter converter = new TestConverter();

        // The event instance is irrelevant – the method does not use it.
        Object dummyEvent = new Object();

        String expected = ANSIConstants.BOLD + ANSIConstants.BLUE_FG;
        String actual   = converter.expose(dummyEvent);

        assertEquals("The foreground color code should be BOLD + BLUE_FG", expected, actual);
    }
}
