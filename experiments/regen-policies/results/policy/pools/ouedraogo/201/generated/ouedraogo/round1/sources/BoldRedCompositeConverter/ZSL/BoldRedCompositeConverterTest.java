package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BoldRedCompositeConverterTest {

    /**
     * Simple {@link Converter} implementation that returns a predefined string.
     */
    private static class FixedStringConverter extends Converter<String> {
        private final String value;

        FixedStringConverter(String value) {
            this.value = value;
        }

        @Override
        public String convert(String event) {
            // ignore the event, always return the fixed value
            return value;
        }
    }

    /**
     * Helper subclass that exposes the protected {@code getForegroundColorCode}
     * method for direct testing.
     */
    private static class ExposedBoldRedCompositeConverter extends BoldRedCompositeConverter<String> {
        @Override
        public String exposeGetForegroundColorCode(String event) {
            return super.getForegroundColorCode(event);
        }
    }

    private BoldRedCompositeConverter<String> converter;
    private static final String PAYLOAD = "hello-world";

    @Before
    public void setUp() {
        converter = new BoldRedCompositeConverter<>();
        // attach a child converter that simply returns {@code PAYLOAD}
        converter.setChildConverter(new FixedStringConverter(PAYLOAD));
    }

    /**
     * Verify that the protected {@code getForegroundColorCode} returns the
     * expected ANSI sequence (bold + red foreground).
     */
    @Test
    public void testGetForegroundColorCode() {
        ExposedBoldRedCompositeConverter exposed = new ExposedBoldRedCompositeConverter();
        String code = exposed.exposeGetForegroundColorCode("any-event");
        assertThat(code, is(ANSIConstants.BOLD + ANSIConstants.RED_FG));
    }

    /**
     * The {@code convert} method (inherited from {@link CompositeConverter})
     * should delegate to the child converter, then wrap the result with the
     * colour codes returned by {@code getForegroundColorCode} and finally reset
     * to the default colour.
     */
    @Test
    public void testConvertWrapsChildOutputWithBoldRedAndResets() {
        // expected result: BOLD + RED + child output + DEFAULT colour (reset)
        String expected = ANSIConstants.BOLD + ANSIConstants.RED_FG + PAYLOAD + ANSIConstants.DEFAULT_FG;
        String actual = converter.convert("any-event");
        assertEquals(expected, actual);
    }

    /**
     * When no child converter is supplied the implementation should still
     * produce a colourised empty string (i.e. just the opening and resetting
     * codes).
     */
    @Test
    public void testConvertWithoutChildConverter() {
        BoldRedCompositeConverter<String> noChild = new BoldRedCompositeConverter<>();
        // No child set – the transform method should treat the incoming string as empty.
        String expected = ANSIConstants.BOLD + ANSIConstants.RED_FG + "" + ANSIConstants.DEFAULT_FG;
        String actual = noChild.convert("event-with-no-child");
        assertEquals(expected, actual);
    }

    /**
     * Verify that the converter honours the {@link LifeCycle} contract – calling
     * {@code start()} and {@code stop()} does not interfere with the conversion
     * result.
     */
    @Test
    public void testLifecycleDoesNotAffectConversion() {
        // start the converter (the base classes implement LifeCycle)
        ((LifeCycle) converter).start();
        assertTrue(((LifeCycle) converter).isStarted());

        String expected = ANSIConstants.BOLD + ANSIConstants.RED_FG + PAYLOAD + ANSIConstants.DEFAULT_FG;
        String afterStart = converter.convert("event");
        assertEquals(expected, afterStart);

        ((LifeCycle) converter).stop();
        assertFalse(((LifeCycle) converter).isStarted());

        String afterStop = converter.convert("event");
        assertEquals(expected, afterStop);
    }

    /**
     * The {@code toString()} implementation (inherited from {@link CompositeConverter})
     * should contain the class name for easier debugging. This test merely checks that
     * the call does not throw and returns a non‑null, non‑empty string.
     */
    @Test
    public void testToStringIsNonEmpty() {
        String desc = converter.toString();
        assertNotNull(desc);
        assertThat(desc.trim().length(), greaterThan(0));
        // It should at least contain the simple class name
        assertThat(desc, containsString(BoldRedCompositeConverter.class.getSimpleName()));
    }

    /**
     * Verify that formatting information (inherited from {@link FormattingConverter})
     * does not change the colour wrapping behaviour. Setting a dummy {@link FormatInfo}
     * should leave the output unchanged.
     */
    @Test
    public void testFormattingInfoIsIgnoredByColourWrapping() {
        FormatInfo dummyInfo = new FormatInfo(0, Integer.MAX_VALUE);
        converter.setFormattingInfo(dummyInfo);

        String expected = ANSIConstants.BOLD + ANSIConstants.RED_FG + PAYLOAD + ANSIConstants.DEFAULT_FG;
        String actual = converter.convert("event");
        assertEquals(expected, actual);
    }

    /**
     * Ensure that {@code getFirstOption()} returns {@code null} when no options
     * have been supplied – this is the default behaviour of the base class.
     */
    @Test
    public void testGetFirstOptionWhenNoOptionSet() {
        assertNull(converter.getFirstOption());
    }

    /**
     * If an option list is supplied, the first option should be returned.
     * The colour conversion itself does not use the option, but the method
     * contract of {@link DynamicConverter} must be honoured.
     */
    @Test
    public void testGetFirstOptionWithOptionList() {
        java.util.List<String> opts = java.util.Collections.singletonList("unused-option");
        converter.setOptionList(opts);
        assertEquals("unused-option", converter.getFirstOption());
    }

}
