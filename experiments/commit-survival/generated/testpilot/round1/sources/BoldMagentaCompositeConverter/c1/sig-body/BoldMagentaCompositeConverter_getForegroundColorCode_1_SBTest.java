package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldMagentaCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BoldMagentaCompositeConverter_getForegroundColorCode_1_SBTest {

    @Test
    public void testGetForegroundColorCode() {
        // Create an anonymous subclass that exposes the protected method
        BoldMagentaCompositeConverter<Object> converter = new BoldMagentaCompositeConverter<Object>() {
            public String exposeGetForegroundColorCode(Object event) {
                return getForegroundColorCode(event);
            }
        };

        String expected = ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG;
        String actual = ((BoldMagentaCompositeConverter<Object>) converter).exposeGetForegroundColorCode(new Object());

        assertEquals("The foreground color code should be BOLD + MAGENTA_FG", expected, actual);
    }
}
