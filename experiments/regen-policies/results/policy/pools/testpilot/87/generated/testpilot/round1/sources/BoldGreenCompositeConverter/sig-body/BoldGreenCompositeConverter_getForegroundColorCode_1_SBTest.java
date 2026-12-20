package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldGreenCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BoldGreenCompositeConverter#getForegroundColorCode(Object)}.
 */
public class BoldGreenCompositeConverter_getForegroundColorCode_1_SBTest {

    /**
     * Subclass that exposes the protected method for testing.
     */
    private static class TestConverter extends BoldGreenCompositeConverter<Object> {
        String callGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestConverter converter = new TestConverter();

        // Use a mock event to ensure the method does not depend on the event instance.
        Object mockEvent = Mockito.mock(Object.class);
        String resultWithMock = converter.callGetForegroundColorCode(mockEvent);
        String resultWithNull = converter.callGetForegroundColorCode(null);

        String expected = ANSIConstants.BOLD + ANSIConstants.GREEN_FG;

        assertEquals("Foreground color code should be BOLD + GREEN_FG for any event", expected, resultWithMock);
        assertEquals("Foreground color code should be BOLD + GREEN_FG even when event is null", expected, resultWithNull);
    }
}
