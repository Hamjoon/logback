package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.*;

public class RedCompositeConverter_getForegroundColorCode_1_SBTest {

    /**
     * Concrete implementation of {@link RedCompositeConverter} so that we can
     * instantiate it and invoke the protected {@code getForegroundColorCode}
     * method. The {@code transform} method is required by the superclass
     * {@link CompositeConverter} and is not relevant for this test, so it simply
     * returns the input unchanged.
     */
    private static class ConcreteRedCompositeConverter extends RedCompositeConverter<Object> {
        @Override
        protected String transform(Object event, String in) {
            return in;
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        ConcreteRedCompositeConverter converter = new ConcreteRedCompositeConverter();

        // The method does not use the event argument, but we verify it works
        // for both a null event and a non‑null event.
        String codeWithNull = converter.getForegroundColorCode(null);
        String codeWithObject = converter.getForegroundColorCode(new Object());

        // Expected value comes from the ANSI constant for red foreground.
        String expected = ANSIConstants.RED_FG;

        assertEquals("Foreground color code should match ANSI red constant (null event)",
                expected, codeWithNull);
        assertEquals("Foreground color code should match ANSI red constant (non‑null event)",
                expected, codeWithObject);
    }
}
