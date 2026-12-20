package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;

import static org.junit.Assert.*;

public class YellowCompositeConverterTest {

    /**
     * A minimal concrete {@link Converter} implementation that simply returns a
     * predefined string regardless of the event it receives.
     */
    private static class DummyConverter extends Converter<String> {
        private final String result;

        DummyConverter(String result) {
            this.result = result;
        }

        @Override
        public String convert(String event) {
            return result;
        }
    }

    @Test
    public void getForegroundColorCodeReturnsYellowConstant() {
        // YellowCompositeConverter is package‑private protected, therefore we can
        // invoke the protected method directly from a test that lives in the same
        // package.
        YellowCompositeConverter<String> converter = new YellowCompositeConverter<>();
        String colorCode = converter.getForegroundColorCode(null);
        assertEquals("The foreground color code must be the YELLOW constant",
                ANSIConstants.YELLOW_FG, colorCode);
    }

    @Test
    public void convertWrapsChildOutputWithYellowAndResetCodes() {
        // Arrange: a dummy child converter that returns a known payload.
        DummyConverter child = new DummyConverter("payload");
        YellowCompositeConverter<String> converter = new YellowCompositeConverter<>();

        // CompositeConverter API requires the child to be set via setChildConverter.
        converter.setChildConverter(child);

        // The converter follows the LifeCycle contract – it must be started before
        // conversion takes place.
        converter.start();
        assertTrue("Converter should report started after start()", converter.isStarted());

        // Act: perform the conversion.
        String result = converter.convert("anyEvent");

        // Assert: the result must be composed of the yellow foreground code,
        // the child output, and the default foreground reset code.
        String expected = ANSIConstants.YELLOW_FG + "payload" + ANSIConstants.DEFAULT_FG;
        assertEquals("Converted string should be wrapped with yellow and reset codes", expected, result);
    }

    @Test
    public void convertReturnsNullWhenNoChildConverterIsSet() {
        YellowCompositeConverter<String> converter = new YellowCompositeConverter<>();
        converter.start();

        // With no child converter, the base implementation should safely return null.
        assertNull("When child converter is absent, convert() should return null", converter.convert("event"));
    }

    @Test
    public void toStringDoesNotThrowAndContainsClassName() {
        YellowCompositeConverter<String> converter = new YellowCompositeConverter<>();
        // The toString implementation of CompositeConverter is not documented,
        // but it must never throw. We also check that the class name appears.
        String description = converter.toString();
        assertNotNull("toString must not return null", description);
        assertThat("toString should contain the simple class name",
                description, org.hamcrest.Matchers.containsString(YellowCompositeConverter.class.getSimpleName()));
    }
}
