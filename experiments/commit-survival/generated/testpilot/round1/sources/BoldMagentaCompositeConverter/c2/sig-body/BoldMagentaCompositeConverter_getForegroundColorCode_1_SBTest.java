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

        String result = converter.exposeGetForegroundColorCode(new Object());

        assertEquals(ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG, result);
    }
}
