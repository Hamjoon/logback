package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BoldYellowCompositeConverterTest {

    private static final Object DUMMY_EVENT = new Object();

    /**
     * A very small {@link Converter} implementation that simply returns a
     * pre‑defined string.  It is used as the child of the {@link BoldYellowCompositeConverter}
     * so that we can focus on the colour‑wrapping logic.
     */
    private static class FixedStringConverter extends Converter<Object> {
        private final String fixed;

        FixedStringConverter(String fixed) {
            this.fixed = fixed;
        }

        @Override
        public String convert(Object event) {
            return fixed;
        }
    }

    private BoldYellowCompositeConverter<Object> converter;
    private FixedStringConverter child;

    @Before
    public void setUp() {
        converter = new BoldYellowCompositeConverter<>();
        child = new FixedStringConverter("payload");
        converter.setChildConverter(child);
    }

    /**
     * Verify that the concrete implementation returns the correct ANSI colour
     * code (bold + yellow) via the protected {@code getForegroundColorCode} method.
     */
    @Test
    public void getForegroundColorCode_returnsBoldYellow() throws Exception {
        // Use reflection to call the protected method.
        Method method = BoldYellowCompositeConverter.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);
        String code = (String) method.invoke(converter, DUMMY_EVENT);
        assertThat("Foreground colour code must be BOLD + YELLOW_FG",
                code, is(ANSIConstants.BOLD + ANSIConstants.YELLOW_FG));
    }

    /**
     * When the converter is started, {@link CompositeConverter#convert(Object)} should
     * wrap the child output with the colour start code and the reset code.
     */
    @Test
    public void convert_whenStarted_wrapsOutputWithAnsiCodes() {
        // Start the lifecycle – the base class checks isStarted() before applying colours.
        converter.start();
        assertTrue("Converter must report started", converter.isStarted());

        String result = converter.convert(DUMMY_EVENT);

        String expected = ANSIConstants.BOLD + ANSIConstants.YELLOW_FG
                + "payload"
                + ANSIConstants.DEFAULT; // reset code

        assertEquals("Converted string must be wrapped with colour codes", expected, result);
    }

    /**
     * If the converter has not been started, the colour codes must **not** be applied.
     * The raw child output should be returned unchanged.
     */
    @Test
    public void convert_whenNotStarted_returnsRawChildOutput() {
        assertFalse("Converter should be not started by default", converter.isStarted());

        String result = converter.convert(DUMMY_EVENT);
        assertEquals("When not started the result must equal child output", "payload", result);
    }

    /**
     * The {@code setChildConverter} / {@code getChildConverter} contract must work.
     */
    @Test
    public void childConverterAccessors_behaveCorrectly() {
        Converter<Object> retrieved = converter.getChildConverter();
        assertSame("Getter must return the same instance that was set", child, retrieved);
    }

    /**
     * {@code toString()} should not throw and should contain the class name.
     */
    @Test
    public void toString_returnsNonNullContainingClassName() {
        String s = converter.toString();
        assertNotNull("toString must not return null", s);
        assertThat(s, containsString(BoldYellowCompositeConverter.class.getSimpleName()));
    }

    /**
     * Verify that {@code transform} (inherited from {@link ForegroundCompositeConverterBase})
     * correctly adds the reset code even when the input is empty.
     */
    @Test
    public void transform_withEmptyInput_returnsOnlyColourCodesAndReset() throws Exception {
        // Start the converter so that transform will apply colours.
        converter.start();

        // Access the protected transform method via reflection.
        Method transformMethod = CompositeConverter.class
                .getDeclaredMethod("transform", Object.class, String.class);
        transformMethod.setAccessible(true);
        String result = (String) transformMethod.invoke(converter, DUMMY_EVENT, "");

        String expected = ANSIConstants.BOLD + ANSIConstants.YELLOW_FG + ANSIConstants.DEFAULT;
        assertEquals("Empty input should still be wrapped with start and reset codes", expected, result);
    }
}
