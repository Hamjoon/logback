package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldYellowCompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class BoldYellowCompositeConverter_getForegroundColorCode_1_STest {

    /**
     * Helper subclass that exposes the protected {@code getForegroundColorCode}
     * method as a public one for testing purposes.
     */
    private static class TestConverter extends BoldYellowCompositeConverter<Object> {
        public String callGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestConverter converter = new TestConverter();

        // The method does not depend on the event, so we can safely pass null.
        String actualCode = converter.callGetForegroundColorCode(null);
        // In the current Logback version the yellow foreground constant is named FG_YELLOW.
        String expectedCode = ANSIConstants.BOLD + ANSIConstants.FG_YELLOW;

        // Verify that the returned ANSI code matches the expected bold‑yellow combination.
        assertEquals("Foreground color code should be bold yellow", expectedCode, actualCode);

        // Additional sanity check: it must not be just the plain yellow code.
        assertNotEquals("Code should not be plain yellow", ANSIConstants.FG_YELLOW, actualCode);
    }
}
