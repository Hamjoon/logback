package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldYellowCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BoldYellowCompositeConverter#getForegroundColorCode(Object)}.
 */
public class BoldYellowCompositeConverter_getForegroundColorCode_1_SBTest {

    /**
     * Helper subclass that exposes the protected {@code getForegroundColorCode}
     * method as a public one so it can be invoked from the test.
     */
    private static class ExposedBoldYellowCompositeConverter extends BoldYellowCompositeConverter<Object> {
        public String exposeGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        // Arrange: create the converter and a dummy event (null is fine because the method ignores it)
        ExposedBoldYellowCompositeConverter converter = new ExposedBoldYellowCompositeConverter();

        // Act: invoke the protected method via the public wrapper
        String result = converter.exposeGetForegroundColorCode(null);

        // Assert: the result must be the concatenation of BOLD and YELLOW_FG constants
        String expected = ANSIConstants.BOLD + ANSIConstants.YELLOW_FG;
        assertEquals("Foreground color code should be BOLD + YELLOW_FG", expected, result);

        // Additional sanity check with a mock event to ensure the method truly ignores the argument
        Object mockEvent = Mockito.mock(Object.class);
        String resultWithMock = converter.exposeGetForegroundColorCode(mockEvent);
        assertEquals("Result should be identical regardless of the event instance", expected, resultWithMock);
    }
}
