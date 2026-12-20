package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;

import static org.junit.Assert.*;

public class RedCompositeConverterTest {

    /**
     * Simple concrete {@link Converter} that always returns the same string.
     */
    private static class FixedStringConverter extends Converter<Object> {
        private final String value;

        FixedStringConverter(String value) {
            this.value = value;
        }

        @Override
        public String convert(Object event) {
            return value;
        }
    }

    /**
     * Sub‑class of {@link RedCompositeConverter} that exposes the protected
     * {@code getForegroundColorCode} method for direct testing.
     */
    private static class ExposedRedCompositeConverter extends RedCompositeConverter<Object> {
        @Override
        public String getForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void getForegroundColorCode_returnsRedConstant() {
        ExposedRedCompositeConverter converter = new ExposedRedCompositeConverter();
        // The method is protected in the original class; the subclass makes it public.
        String code = converter.getForegroundColorCode(new Object());
        assertEquals("The foreground color code must be the RED constant",
                ANSIConstants.RED_FG, code);
    }

    @Test
    public void convert_wrapsChildOutputWithRedAnsiCodes() {
        RedCompositeConverter<Object> converter = new RedCompositeConverter<>();
        // Child that returns a deterministic payload
        FixedStringConverter child = new FixedStringConverter("payload");
        converter.setChildConverter(child);

        // Lifecycle start – the base class implements LifeCycle, but start() does not
        // change the conversion behaviour. It is invoked to emulate real usage.
        converter.start();

        String result = converter.convert(new Object());

        // Expected format: RED_FG + childOutput + DEFAULT_FG
        String expectedPrefix = ANSIConstants.RED_FG;
        String expectedSuffix = ANSIConstants.DEFAULT_FG;
        assertNotNull("Result must not be null when a child converter is present", result);
        assertTrue("Result must start with the red ANSI code", result.startsWith(expectedPrefix));
        assertTrue("Result must end with the default colour reset code", result.endsWith(expectedSuffix));
        assertTrue("Result must contain the original child output",
                result.contains("payload"));
    }

    @Test
    public void convert_withoutChild_returnsNullAndDoesNotThrow() {
        RedCompositeConverter<Object> converter = new RedCompositeConverter<>();
        converter.setChildConverter(null); // explicitly ensure no child

        // Even without a child the method should be safe to call.
        String result = converter.convert(new Object());

        // The contract of CompositeConverter is to return null when there is no child.
        assertNull("When no child converter is set, convert() should return null", result);
    }

    @Test
    public void convert_multipleEvents_allYieldRedWrappedOutput() {
        RedCompositeConverter<String> converter = new RedCompositeConverter<>();
        FixedStringConverter child = new FixedStringConverter("fixed");
        converter.setChildConverter(child);
        converter.start();

        String[] events = {"event1", "event2", "event3"};
        for (String ev : events) {
            String out = converter.convert(ev);
            assertNotNull("Conversion result must not be null for event: " + ev, out);
            assertTrue("Result must start with RED ANSI code for event: " + ev,
                    out.startsWith(ANSIConstants.RED_FG));
            assertTrue("Result must end with DEFAULT ANSI code for event: " + ev,
                    out.endsWith(ANSIConstants.DEFAULT_FG));
            assertTrue("Result must contain the child payload for event: " + ev,
                    out.contains("fixed"));
        }
    }

    @Test
    public void lifecycleStartStopDoesNotAffectConversionResult() {
        RedCompositeConverter<Object> converter = new RedCompositeConverter<>();
        FixedStringConverter child = new FixedStringConverter("data");
        converter.setChildConverter(child);

        // start → stop → start again
        converter.start();
        converter.stop();
        converter.start();

        String result = converter.convert(new Object());

        assertNotNull("Result must be non‑null after lifecycle transitions", result);
        assertTrue("Result must still be wrapped with red colour after start/stop",
                result.startsWith(ANSIConstants.RED_FG) && result.endsWith(ANSIConstants.DEFAULT_FG));
    }
}
