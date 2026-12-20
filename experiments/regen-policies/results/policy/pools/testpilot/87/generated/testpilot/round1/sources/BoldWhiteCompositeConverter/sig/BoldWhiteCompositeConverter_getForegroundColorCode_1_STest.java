package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldWhiteCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BoldWhiteCompositeConverter_getForegroundColorCode_1_STest {

    /**
     * A thin wrapper that makes the protected {@code getForegroundColorCode}
     * method visible for testing.
     */
    private static class TestableBoldWhiteCompositeConverter extends BoldWhiteCompositeConverter<Object> {
        String invokeGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestableBoldWhiteCompositeConverter converter = new TestableBoldWhiteCompositeConverter();

        // The method does not depend on the event, so we can safely pass {@code null}.
        String actual = converter.invokeGetForegroundColorCode(null);

        // Expected value is the concatenation of the bold and white foreground ANSI codes.
        String expected = ANSIConstants.BOLD + ANSIConstants.WHITE_FG;

        assertNotNull("The returned color code should not be null", actual);
        assertEquals("BoldWhiteCompositeConverter should return the bold‑white ANSI code",
                     expected, actual);
    }
}
