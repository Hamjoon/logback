package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

/**
 * Test for {@link GreenCompositeConverter#getForegroundColorCode(Object)}.
 */
public class GreenCompositeConverter_getForegroundColorCode_1_SBTest {

    /**
     * Concrete subclass that exposes the protected {@code getForegroundColorCode}
     * method for testing.
     */
    private static class TestConverter extends GreenCompositeConverter<Object> {
        public String callGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestConverter converter = new TestConverter();
        // The method does not use the event, so we can pass {@code null}.
        String actual = converter.callGetForegroundColorCode(null);
        // Expected value is defined in {@link ANSIConstants#GREEN_FG}.
        assertEquals(ANSIConstants.GREEN_FG, actual);
    }
}
