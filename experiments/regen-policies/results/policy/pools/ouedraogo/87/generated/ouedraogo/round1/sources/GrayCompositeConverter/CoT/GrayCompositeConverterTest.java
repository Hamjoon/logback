package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class GrayCompositeConverterTest {

    /**
     * Helper subclass to expose the protected {@code getForegroundColorCode}
     * method for direct testing.
     */
    private static class ExposedGrayCompositeConverter<E> extends GrayCompositeConverter<E> {
        @Override
        public String getForegroundColorCode(E event) {
            return super.getForegroundColorCode(event);
        }
    }

    /**
     * Simple {@link Converter} implementation that returns a constant string.
     */
    private static class ConstantConverter implements Converter<String> {
        private final String constant;

        ConstantConverter(String constant) {
            this.constant = constant;
        }

        @Override
        public String convert(String event) {
            return constant;
        }
    }

    /**
     * List all public methods (inherited) of {@link GrayCompositeConverter}.
     *
     * <pre>
     *   public String convert(E event)
     *   public Converter<E> getChildConverter()
     *   public void setChildConverter(Converter<E> child)
     *   public String toString()
     * </pre>
     */

    // -----------------------------------------------------------------------
    // Basic functionality tests
    // -----------------------------------------------------------------------

    @Test
    public void testGetForegroundColorCode_returnsBoldBlack() {
        ExposedGrayCompositeConverter<Object> converter = new ExposedGrayCompositeConverter<>();
        String code = converter.getForegroundColorCode(new Object());
        assertThat(code, is(ANSIConstants.BOLD + ANSIConstants.BLACK_FG));
    }

    @Test
    public void testConvertWrapsChildOutputWithGrayColorCode() {
        GrayCompositeConverter<String> converter = new GrayCompositeConverter<>();
        ConstantConverter child = new ConstantConverter("payload");
        converter.setChildConverter(child);

        String result = converter.convert("anyEvent");

        // The result should start with the gray (bold+black) ANSI code
        assertThat(result, startsWith(ANSIConstants.BOLD + ANSIConstants.BLACK_FG));
        // It should contain the child output
        assertThat(result, containsString("payload"));
        // It should be longer than just the child output (i.e., the ANSI codes are added)
        assertTrue(result.length() > "payload".length());
    }

    @Test
    public void testSetAndGetChildConverter() {
        GrayCompositeConverter<String> converter = new GrayCompositeConverter<>();
        ConstantConverter child = new ConstantConverter("x");
        converter.setChildConverter(child);
        assertSame(child, converter.getChildConverter());
    }

    @Test
    public void testToStringDoesNotThrow() {
        GrayCompositeConverter<String> converter = new GrayCompositeConverter<>();
        // toString should return a non‑null representation even when no child is set
        assertNotNull(converter.toString());
    }

    // -----------------------------------------------------------------------
    // Edge case and exception handling tests
    // -----------------------------------------------------------------------

    @Test
    public void testConvertWithNullEvent() {
        GrayCompositeConverter<String> converter = new GrayCompositeConverter<>();
        converter.setChildConverter(new ConstantConverter("nullEvent"));
        // According to the contract of CompositeConverter, a null event is allowed
        // and should be passed through to the child. The child ignores the event,
        // so we just verify that no NullPointerException is thrown.
        String result = converter.convert(null);
        assertThat(result, startsWith(ANSIConstants.BOLD + ANSIConstants.BLACK_FG));
        assertThat(result, containsString("nullEvent"));
    }

    @Test
    public void testConvertWithNullChildConverter() {
        GrayCompositeConverter<String> converter = new GrayCompositeConverter<>();
        // No child converter is set – this is a legal state in the base class.
        // The expected behaviour is that convert returns null (the base class
        // returns null when child is null). We verify that no exception is thrown.
        String result = converter.convert("event");
        assertNull(result);
    }

    @Test
    public void testConvertWithEmptyStringFromChild() {
        GrayCompositeConverter<String> converter = new GrayCompositeConverter<>();
        ConstantConverter emptyChild = new ConstantConverter("");
        converter.setChildConverter(emptyChild);

        String result = converter.convert("event");
        // The result should still contain the ANSI prefix even if the child returns an empty string
        assertThat(result, is(ANSIConstants.BOLD + ANSIConstants.BLACK_FG));
    }

    @Test
    public void testSetChildConverterWithNull() {
        GrayCompositeConverter<String> converter = new GrayCompositeConverter<>();
        // Setting a null child should be allowed and simply clear the child reference.
        converter.setChildConverter(null);
        assertNull(converter.getChildConverter());

        // Subsequent convert should behave as if there is no child (return null)
        assertNull(converter.convert("anything"));
    }
}
