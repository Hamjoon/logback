package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.*;

public class WhiteCompositeConverter_getForegroundColorCode_1_STest {

    /**
     * Subclass that exposes the protected {@code getForegroundColorCode} method for testing.
     */
    private static class TestableWhiteCompositeConverter extends WhiteCompositeConverter<Object> {
        String invokeGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestableWhiteCompositeConverter converter = new TestableWhiteCompositeConverter();

        // The method should return the ANSI code for white foreground regardless of the event.
        String codeWithNullEvent = converter.invokeGetForegroundColorCode(null);
        String codeWithObjectEvent = converter.invokeGetForegroundColorCode(new Object());

        assertEquals("37", codeWithNullEvent);
        assertEquals("37", codeWithObjectEvent);
    }
}
