package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldCyanCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class BoldCyanCompositeConverterTest {

    /**
     * Helper subclass that exposes the protected {@code getForegroundColorCode}
     * method as a public one.  Subclassing a concrete class is allowed by the
     * test‑policy (the restriction applies only to abstract classes / interfaces).
     */
    private static class ExposedBoldCyanCompositeConverter extends BoldCyanCompositeConverter<Object> {
        public String exposeGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void getForegroundColorCode_returnsBoldCyanSequence() {
        ExposedBoldCyanCompositeConverter converter = new ExposedBoldCyanCompositeConverter();
        // The event argument is irrelevant for this implementation – we can pass null.
        String colorCode = converter.exposeGetForegroundColorCode(null);
        assertEquals("The color code should be the concatenation of BOLD and CYAN_FG",
                ANSIConstants.BOLD + ANSIConstants.CYAN_FG, colorCode);
    }

    @Test
    public void childConverter_setAndGet_consistency() {
        BoldCyanCompositeConverter<String> converter = new BoldCyanCompositeConverter<>();

        // Use an anonymous concrete implementation of Converter (allowed because we are
        // testing the concrete class, not mocking library abstractions).
        Converter<String> child = new Converter<String>() {
            @Override
            public String convert(String event) {
                return "child-" + event;
            }
        };

        // Initially there is no child.
        assertNull("Initially the child converter should be null", converter.getChildConverter());

        // Set the child and verify round‑trip.
        converter.setChildConverter(child);
        assertSame("The retrieved child should be the same instance that was set",
                child, converter.getChildConverter());
    }

    @Test
    public void convert_withoutChild_returnsNull() {
        BoldCyanCompositeConverter<String> converter = new BoldCyanCompositeConverter<>();
        // No child converter has been attached.
        assertNull("convert() should return null when no child converter is present",
                converter.convert("anyEvent"));
    }

    @Test
    public void toString_includesClassName() {
        BoldCyanCompositeConverter<String> converter = new BoldCyanCompositeConverter<>();
        String description = converter.toString();
        // The default implementation in CompositeConverter returns a string containing the class name.
        assertNotNull("toString() must not return null", description);
        assertThat("toString() should contain the simple class name",
                description, org.hamcrest.Matchers.containsString("BoldCyanCompositeConverter"));
    }
}
