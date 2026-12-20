package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BlueCompositeConverterTest {

    /**
     * A minimal concrete {@link Converter} used as a child for the
     * {@link BlueCompositeConverter}. It simply returns a fixed string when
     * {@code convert(..)} is invoked.
     */
    private static class FixedStringConverter extends Converter<String> {
        private final String value;

        FixedStringConverter(String value) {
            this.value = value;
        }

        @Override
        public String convert(String event) {
            return value;
        }
    }

    /**
     * A thin wrapper that makes the protected {@code transform(..)} method of
     * {@link BlueCompositeConverter} visible for testing.
     */
    private static class TestableBlueCompositeConverter extends BlueCompositeConverter<String> {
        @Override
        public String transform(String event, String in) {
            return super.transform(event, in);
        }
    }

    /**
     * Verify that the overridden {@code getForegroundColorCode(..)} method
     * returns the constant defined in {@link ANSIConstants}.
     */
    @Test
    public void testGetForegroundColorCode_returnsBlueConstant() throws Exception {
        BlueCompositeConverter<String> converter = new BlueCompositeConverter<>();
        // The method is protected, use reflection to invoke it
        Method method = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);
        String result = (String) method.invoke(converter, (Object) null);
        assertEquals("Foreground color code must be BLUE_FG",
                ANSIConstants.BLUE_FG, result);
    }

    /**
     * When a child converter is set, {@code convert(..)} must return the child's
     * output wrapped with the blue ANSI escape code (and the reset code that
     * {@code ForegroundCompositeConverterBase} appends). The exact reset code
     * varies between Logback versions; therefore we only assert that the
     * result starts with the blue code and contains the child output.
     */
    @Test
    public void testConvert_withChildConverter_wrapsWithBlueCode() {
        BlueCompositeConverter<String> converter = new BlueCompositeConverter<>();
        FixedStringConverter child = new FixedStringConverter("payload");
        converter.setChildConverter(child);

        String result = converter.convert("any-event");

        assertNotNull("Result must not be null when child is present", result);
        assertThat("Result must start with blue ANSI code",
                result, startsWith(ANSIConstants.BLUE_FG));
        assertThat("Result must contain the child converter output",
                result, containsString("payload"));
    }

    /**
     * If no child converter is set, the default implementation of
     * {@code CompositeConverter.convert(..)} returns {@code null}. The blue
     * converter should therefore also return {@code null} (i.e. it must not
     * throw an exception).
     */
    @Test
    public void testConvert_withoutChildConverter_returnsNull() {
        BlueCompositeConverter<String> converter = new BlueCompositeConverter<>();
        // deliberately do NOT set a child converter
        String result = converter.convert("any-event");
        assertNull("Result should be null when no child converter is configured", result);
    }

    /**
     * Directly test the {@code transform(..)} implementation inherited from
     * {@link ForegroundCompositeConverterBase}. The method should prepend the
     * blue colour code and append the reset code (if any). Because the exact
     * reset sequence is not part of the public contract, the test only checks
     * the prefix and that the original string is present.
     */
    @Test
    public void testTransform_prependsBlueCode() {
        TestableBlueCompositeConverter converter = new TestableBlueCompositeConverter();
        String original = "original-text";
        String transformed = converter.transform(null, original);

        assertNotNull("Transformed string must not be null", transformed);
        assertThat("Transformed string must start with blue ANSI code",
                transformed, startsWith(ANSIConstants.BLUE_FG));
        assertThat("Transformed string must contain the original text",
                transformed, containsString(original));
    }

    /**
     * Ensure that passing {@code null} as the input string to {@code transform}
     * does not throw a {@link NullPointerException}. The method should treat
     * the null input as an empty string (the exact behaviour is defined by the
     * superclass). The test only asserts that no exception is thrown and that
     * the result still starts with the blue code.
     */
    @Test
    public void testTransform_withNullInput_returnsOnlyColorCode() {
        TestableBlueCompositeConverter converter = new TestableBlueCompositeConverter();
        String transformed = converter.transform(null, null);

        assertNotNull("Result should not be null even when input is null", transformed);
        assertThat("Result must start with blue ANSI code", transformed, startsWith(ANSIConstants.BLUE_FG));
        // The rest of the string may be empty or contain the reset code; both are acceptable.
    }
}
