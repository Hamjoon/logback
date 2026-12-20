package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldMagentaCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link BoldMagentaCompositeConverter#getForegroundColorCode(Object)}.
 */
public class BoldMagentaCompositeConverter_getForegroundColorCode_1_STest {

    /**
     * Subclass that exposes the protected method for testing.
     */
    private static class TestConverter extends BoldMagentaCompositeConverter<Object> {
        String callGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestConverter converter = new TestConverter();

        // the event is not used by the implementation, so we can pass null
        String actual = converter.callGetForegroundColorCode(null);

        // basic sanity checks
        assertNotNull("The color code must not be null", actual);

        // expected value according to the implementation (BOLD + MAGENTA foreground)
        String expected = ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG;
        assertEquals("The foreground color code should be BOLD + MAGENTA", expected, actual);

        // additional matcher based checks
        assertThat("Result should contain the bold ANSI sequence", actual,
                Matchers.containsString(ANSIConstants.BOLD));
        assertThat("Result should contain the magenta ANSI sequence", actual,
                Matchers.containsString(ANSIConstants.MAGENTA_FG));
    }
}
