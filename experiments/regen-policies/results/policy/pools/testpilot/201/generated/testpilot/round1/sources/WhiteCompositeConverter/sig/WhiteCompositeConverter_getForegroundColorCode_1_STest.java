package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.*;

public class WhiteCompositeConverter_getForegroundColorCode_1_STest {

    /**
     * A thin wrapper that makes the protected {@code getForegroundColorCode}
     * method visible for testing.
     */
    private static class TestableWhiteCompositeConverter extends WhiteCompositeConverter<Object> {
        public String publicGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestableWhiteCompositeConverter converter = new TestableWhiteCompositeConverter();

        // The ANSI code for white foreground is 37. The method should ignore the event
        // and always return this constant.
        String code = converter.publicGetForegroundColorCode(new Object());
        assertEquals("37", code);

        // Also verify that a null event does not affect the result.
        String nullCode = converter.publicGetForegroundColorCode(null);
        assertEquals("37", nullCode);
    }
}
