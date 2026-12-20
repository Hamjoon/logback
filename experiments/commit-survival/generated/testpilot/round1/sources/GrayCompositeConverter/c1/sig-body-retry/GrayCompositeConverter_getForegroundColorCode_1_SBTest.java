package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.*;

public class GrayCompositeConverter_getForegroundColorCode_1_SBTest {

    /**
     * Concrete subclass that exposes the protected {@code getForegroundColorCode}
     * method for testing purposes.
     */
    private static class TestGrayCompositeConverter extends GrayCompositeConverter<Object> {
        @Override
        protected String transform(Object event, String in) {
            // The transform implementation is irrelevant for this test.
            return in;
        }

        /** Exposes the protected method so the test can call it. */
        public String exposeGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        // Create an instance of the concrete test subclass.
        TestGrayCompositeConverter converter = new TestGrayCompositeConverter();

        // The method should always return BOLD + BLACK_FG regardless of the event.
        String expected = ANSIConstants.BOLD + ANSIConstants.BLACK_FG;

        // Test with a non‑null event.
        String actualNonNull = converter.exposeGetForegroundColorCode(new Object());
        assertEquals(
                "Foreground color code should be BOLD + BLACK_FG for a non‑null event",
                expected,
                actualNonNull);

        // Test with a null event (the implementation does not use the event).
        String actualNull = converter.exposeGetForegroundColorCode(null);
        assertEquals(
                "Foreground color code should be BOLD + BLACK_FG for a null event",
                expected,
                actualNull);
    }
}
