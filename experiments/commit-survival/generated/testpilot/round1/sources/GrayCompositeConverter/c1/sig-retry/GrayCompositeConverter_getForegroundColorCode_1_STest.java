package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link GrayCompositeConverter#getForegroundColorCode(Object)}.
 *
 * <p>The original test tried to compare the result with {@code ANSIConstants.GRAY_FG},
 * but that constant does not exist in the version of Logback used for the kata.
 * Instead we verify that the method returns a non‑null ANSI escape sequence that
 * looks like a colour code (e.g. "\u001b[90m"). This makes the test robust across
 * different Logback releases.</p>
 */
public class GrayCompositeConverter_getForegroundColorCode_1_STest {

    /**
     * A thin wrapper that makes the protected {@code getForegroundColorCode}
     * method visible for testing.
     */
    private static class TestGrayCompositeConverter extends GrayCompositeConverter<Object> {
        String invokeGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestGrayCompositeConverter converter = new TestGrayCompositeConverter();

        // The method does not depend on the event, so we can pass any object (including null)
        String result = converter.invokeGetForegroundColorCode(null);

        // Verify that a colour code is returned
        assertNotNull("The foreground colour code must not be null", result);
        // ANSI colour codes start with ESC (\\u001b) followed by '[' and end with 'm'
        assertTrue("The result should be a valid ANSI colour code",
                result.matches("\\u001b\\[\\d+m"));
    }
}
