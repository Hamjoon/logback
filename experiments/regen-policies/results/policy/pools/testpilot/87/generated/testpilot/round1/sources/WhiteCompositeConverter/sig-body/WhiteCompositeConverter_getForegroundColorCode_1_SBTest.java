package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.WhiteCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class WhiteCompositeConverter_getForegroundColorCode_1_SBTest {

    /**
     * Simple concrete subclass that exposes the protected method for testing.
     */
    private static class TestWhiteCompositeConverter extends WhiteCompositeConverter<Object> {
        public String callGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestWhiteCompositeConverter converter = new TestWhiteCompositeConverter();
        // The event is irrelevant for this implementation; passing null is fine.
        String colorCode = converter.callGetForegroundColorCode(null);
        assertEquals("The foreground color code should be the ANSI white code",
                     ANSIConstants.WHITE_FG, colorCode);
    }
}
