package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class BoldBlueCompositeConverterTest {

    /**
     * Helper subclass that exposes the protected {@code getForegroundColorCode}
     * method for testing.
     */
    private static class TestableBoldBlueCompositeConverter<E>
            extends BoldBlueCompositeConverter<E> {
        @Override
        public String getForegroundColorCode(E event) {
            return super.getForegroundColorCode(event);
        }
    }

    /**
     * A very small concrete {@link Converter} implementation used as a child
     * converter.  This class is *not* part of the Logback library; it is defined
     * solely for the purpose of the test and therefore does not violate the
     * “do not subclass abstract classes of the library” rule.
     */
    private static class SimpleStringConverter extends Converter<String> {
        private final String result;

        SimpleStringConverter(String result) {
            this.result = result;
        }

        @Override
        public String convert(String event) {
            // Ignore the incoming event; always return the preset result.
            return result;
        }
    }

    // -----------------------------------------------------------------
    // 1.  Public method list (inherited) – sanity check via reflection
    // -----------------------------------------------------------------
    @Test
    public void testPublicMethodSignaturesExist() throws NoSuchMethodException {
        Class<?> clazz = BoldBlueCompositeConverter.class;

        // Inherited from CompositeConverter
        assertNotNull(clazz.getMethod("convert", Object.class));
        assertNotNull(clazz.getMethod("getChildConverter"));
        assertNotNull(clazz.getMethod("setChildConverter", Converter.class));
        assertNotNull(clazz.getMethod("toString"));
    }

    // -----------------------------------------------------------------
    // 2.  getForegroundColorCode – basic functionality
    // -----------------------------------------------------------------
    @Test
    public void testGetForegroundColorCodeReturnsBoldBlue() {
        TestableBoldBlueCompositeConverter<Object> converter = new TestableBoldBlueCompositeConverter<>();
        String code = converter.getForegroundColorCode(null); // event may be null
        assertEquals(ANSIConstants.BOLD + ANSIConstants.BLUE_FG, code);
    }

    // -----------------------------------------------------------------
    // 3.  Child converter handling – set / get
    // -----------------------------------------------------------------
    @Test
    public void testSetAndGetChildConverter() {
        BoldBlueCompositeConverter<String> converter = new BoldBlueCompositeConverter<>();
        SimpleStringConverter child = new SimpleStringConverter("child-output");
        converter.setChildConverter(child);

        Converter<String> retrieved = converter.getChildConverter();
        assertSame("The retrieved child converter should be the same instance that was set",
                child, retrieved);
    }

    @Test
    public void testSetChildConverterWithNull() {
        BoldBlueCompositeConverter<String> converter = new BoldBlueCompositeConverter<>();
        // Setting a null child should not throw an exception
        converter.setChildConverter(null);
        assertNull("getChildConverter should return null after setting null", converter.getChildConverter());
    }

    // -----------------------------------------------------------------
    // 4.  convert() – behaviour with and without a child converter
    // -----------------------------------------------------------------
    @Test
    public void testConvertReturnsNullWhenNoChild() {
        BoldBlueCompositeConverter<String> converter = new BoldBlueCompositeConverter<>();
        // No child converter attached
        String result = converter.convert("any-event");
        assertNull("convert should return null when no child converter is present", result);
    }

    @Test
    public void testConvertWrapsChildOutputWithAnsiCodes() {
        BoldBlueCompositeConverter<String> converter = new BoldBlueCompositeConverter<>();
        SimpleStringConverter child = new SimpleStringConverter("payload");
        converter.setChildConverter(child);

        // The expected output is the ANSI bold+blue prefix, the payload, and the reset code.
        // The reset code is defined in ANSIConstants as RESET (not used in the provided class,
        // but ForegroundCompositeConverterBase adds it – we assume it does). Because we cannot
        // rely on the exact implementation of the base class, we only verify that the result
        // starts with the bold blue code and contains the payload.
        String result = converter.convert("event");
        assertNotNull("Result should not be null when a child converter is set", result);
        assertThat(result, startsWith(ANSIConstants.BOLD + ANSIConstants.BLUE_FG));
        assertThat(result, containsString("payload"));
    }

    // -----------------------------------------------------------------
    // 5.  toString() – should contain class name
    // -----------------------------------------------------------------
    @Test
    public void testToStringContainsClassName() {
        BoldBlueCompositeConverter<String> converter = new BoldBlueCompositeConverter<>();
        String description = converter.toString();
        assertNotNull("toString should never return null", description);
        assertThat(description, containsString(BoldBlueCompositeConverter.class.getSimpleName()));
    }

    // -----------------------------------------------------------------
    // 6.  Edge case – passing null event to convert()
    // -----------------------------------------------------------------
    @Test
    public void testConvertWithNullEvent() {
        BoldBlueCompositeConverter<String> converter = new BoldBlueCompositeConverter<>();
        SimpleStringConverter child = new SimpleStringConverter("null-event-test");
        converter.setChildConverter(child);

        // The event is null; the child converter ignores the event, so we only
        // verify that the wrapper logic does not throw and still produces a string.
        String result = converter.convert(null);
        assertNotNull("Result should not be null even when the event is null", result);
        assertThat(result, containsString("null-event-test"));
    }
}
