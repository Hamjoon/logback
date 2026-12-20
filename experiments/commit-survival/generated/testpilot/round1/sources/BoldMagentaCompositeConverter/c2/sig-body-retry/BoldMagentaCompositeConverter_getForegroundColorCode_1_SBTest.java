package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldMagentaCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BoldMagentaCompositeConverter_getForegroundColorCode_1_SBTest {

    /**
     * A concrete subclass that makes the protected {@code getForegroundColorCode}
     * method visible for the test.
     */
    private static class TestConverter extends BoldMagentaCompositeConverter<Object> {
        public String exposeGetForegroundColorCode(Object event) {
            return getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestConverter converter = new TestConverter();

        String result = converter.exposeGetForegroundColorCode(new Object());

        assertEquals(ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG, result);
    }
}
