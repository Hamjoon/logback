package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BoldYellowCompositeConverterTest {

    /**
     * Helper method to invoke the protected {@code getForegroundColorCode}
     * using reflection.
     */
    private String invokeGetForegroundColorCode(BoldYellowCompositeConverter<Object> converter, Object event) throws Exception {
        Method m = BoldYellowCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
        m.setAccessible(true);
        return (String) m.invoke(converter, event);
    }

    /**
     * Verify that the protected method {@code getForegroundColorCode}
     * returns the concatenation of the BOLD and YELLOW ANSI constants.
     */
    @Test
    public void testGetForegroundColorCode() throws Exception {
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();
        String code = invokeGetForegroundColorCode(converter, new Object());
        assertThat(code, is(ANSIConstants.BOLD + ANSIConstants.YELLOW_FG));
    }

    /**
     * A minimal concrete {@link Converter} that simply returns a fixed string.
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
     * Verify that {@code convert} wraps the child output with the bold‑yellow
     * ANSI prefix and the default reset suffix.
     */
    @Test
    public void testConvertWithNormalChildOutput() {
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();
        converter.setChildConverter(new FixedStringConverter("payload"));
        converter.start(); // initialise lifecycle

        String result = converter.convert(new Object());

        // Expected prefix and suffix
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.YELLOW_FG;
        String expectedSuffix = ANSIConstants.DEFAULT; // reset / default colour

        assertThat(result, startsWith(expectedPrefix));
        assertThat(result, endsWith(expectedSuffix));
        assertThat(result, containsString("payload"));
    }

    /**
     * Verify behaviour when the child converter returns an empty string.
     */
    @Test
    public void testConvertWithEmptyChildOutput() {
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();
        converter.setChildConverter(new FixedStringConverter(""));
        converter.start();

        String result = converter.convert(new Object());

        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.YELLOW_FG;
        String expectedSuffix = ANSIConstants.DEFAULT;

        assertThat(result, is(expectedPrefix + "" + expectedSuffix));
    }

    /**
     * Verify that a {@code null} output from the child converter does not
     * cause a {@link NullPointerException} and is handled gracefully
     * (the base class treats {@code null} as the string {@code "null"}).
     */
    @Test
    public void testConvertWithNullChildOutput() {
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();
        converter.setChildConverter(new FixedStringConverter(null));
        converter.start();

        String result = converter.convert(new Object());

        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.YELLOW_FG;
        String expectedSuffix = ANSIConstants.DEFAULT;

        // The base implementation replaces null with the literal "null"
        assertThat(result, is(expectedPrefix + "null" + expectedSuffix));
    }

    /**
     * Verify that invoking {@code convert} without a child converter set
     * results in a {@link NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testConvertWithoutChildConverter() {
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();
        converter.start(); // lifecycle must be started
        // No child converter is set – this should throw NPE
        converter.convert(new Object());
    }

    /**
     * Verify that the converter can be reused with different events
     * and that the foreground colour code does not depend on the event.
     */
    @Test
    public void testMultipleConversionsReuse() {
        BoldYellowCompositeConverter<String> converter = new BoldYellowCompositeConverter<>();
        converter.setChildConverter(new FixedStringConverter("same"));
        converter.start();

        String first = converter.convert("first event");
        String second = converter.convert("second event");

        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.YELLOW_FG;
        String expectedSuffix = ANSIConstants.DEFAULT;

        assertThat(first, is(expectedPrefix + "same" + expectedSuffix));
        assertThat(second, is(expectedPrefix + "same" + expectedSuffix));
        assertThat(first, is(second));
    }

    /**
     * Verify that the converter respects the {@link FormatInfo} when it is
     * set via the parent {@link FormattingConverter} API.  The concrete
     * implementation in the base class simply forwards the formatted text,
     * so we only need to ensure that no exception is thrown and the output
     * still contains the colour codes.
     */
    @Test
    public void testConvertWithCustomFormatInfo() {
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();
        converter.setChildConverter(new FixedStringConverter("info"));
        // Set a dummy FormatInfo (e.g., max width 10) – the base class will honour it
        converter.setFormattingInfo(new FormatInfo(0, 10));
        converter.start();

        String result = converter.convert(new Object());

        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.YELLOW_FG;
        String expectedSuffix = ANSIConstants.DEFAULT;

        assertThat(result, startsWith(expectedPrefix));
        assertThat(result, endsWith(expectedSuffix));
        assertThat(result, containsString("info"));
    }
}
