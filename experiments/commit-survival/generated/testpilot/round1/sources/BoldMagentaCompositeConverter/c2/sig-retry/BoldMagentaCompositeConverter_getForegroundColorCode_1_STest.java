package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldMagentaCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BoldMagentaCompositeConverter_getForegroundColorCode_1_STest {

    /**
     * A concrete subclass that exposes the protected {@code getForegroundColorCode}
     * method for testing purposes.
     */
    private static class TestableBoldMagentaCompositeConverter extends BoldMagentaCompositeConverter<Object> {
        String invokeGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestableBoldMagentaCompositeConverter converter = new TestableBoldMagentaCompositeConverter();

        // The method does not depend on the event, so we can pass {@code null}.
        String colorCode = converter.invokeGetForegroundColorCode(null);

        // Expected value is the concatenation of the ANSI bold attribute and the magenta foreground color code.
        String expected = ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG;

        assertEquals("BoldMagentaCompositeConverter should return the ANSI bold+magenta code",
                expected, colorCode);
    }
}
