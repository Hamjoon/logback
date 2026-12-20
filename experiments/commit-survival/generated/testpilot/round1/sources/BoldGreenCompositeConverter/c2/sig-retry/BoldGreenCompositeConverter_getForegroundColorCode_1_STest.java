package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldGreenCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link BoldGreenCompositeConverter#getForegroundColorCode(Object)}.
 */
public class BoldGreenCompositeConverter_getForegroundColorCode_1_STest {

    /**
     * Helper subclass that exposes the protected {@code getForegroundColorCode}
     * method as a public one for testing purposes.
     */
    private static class TestableBoldGreenCompositeConverter extends BoldGreenCompositeConverter<Object> {
        public String callGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestableBoldGreenCompositeConverter converter = new TestableBoldGreenCompositeConverter();

        // The event is not used by the implementation, so we can pass null.
        String result = converter.callGetForegroundColorCode(null);

        // Expected ANSI code is the concatenation of BOLD and GREEN_FG constants.
        String expected = ANSIConstants.BOLD + ANSIConstants.GREEN_FG;

        // Direct equality check.
        assertEquals("The foreground color code should be BOLD + GREEN_FG", expected, result);

        // Additional Hamcrest assertions to ensure both parts are present.
        assertThat(result, Matchers.allOf(
                Matchers.containsString(ANSIConstants.BOLD),
                Matchers.containsString(ANSIConstants.GREEN_FG)
        ));
    }
}
