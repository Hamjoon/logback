package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldGreenCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BoldGreenCompositeConverter_getForegroundColorCode_1_SBTest {

    /**
     * A concrete subclass that exposes the protected {@code getForegroundColorCode}
     * method as a public one so that it can be invoked from the test.
     */
    private static class TestConverter extends BoldGreenCompositeConverter<Object> {
        public String invoke(Object event) {
            // Delegates to the protected method in the superclass
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        // Use the concrete subclass that makes the protected method accessible
        TestConverter converter = new TestConverter();

        // The event object is irrelevant for this converter; we can pass null or any object
        Object dummyEvent = new Object();
        String actual = converter.invoke(dummyEvent);

        // Expected value is the concatenation of the BOLD and GREEN foreground ANSI codes
        String expected = ANSIConstants.BOLD + ANSIConstants.GREEN_FG;

        assertEquals("The foreground color code should be BOLD + GREEN_FG", expected, actual);
    }
}
