package ch.qos.logback.core.pattern.color;
import ch.qos.logback.core.pattern.CompositeConverter;


import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.color.BlackCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Unit tests for {@link BlackCompositeConverter}.
 *
 * <p>The tests focus on the behaviour inherited from {@link ForegroundCompositeConverterBase}:
 * <ul>
 *   <li>the colour code supplied by {@code getForegroundColorCode}</li>
 *   <li>the transformation applied to the child converter output</li>
 *   <li>handling of edge‑cases such as a {@code null} child output</li>
 * </ul>
 *
 * <p>No external mocking frameworks are used – concrete implementations of the abstract
 * {@link Converter} class are created inline.
 */
public class BlackCompositeConverterTest {

    /**
     * Helper subclass that makes the protected {@code getForegroundColorCode}
     * method publicly accessible for testing.
     */
    private static class ExposedBlackCompositeConverter extends BlackCompositeConverter<String> {
        @Override
        public String getForegroundColorCode(String event) {
            return super.getForegroundColorCode(event);
        }
    }

    /**
     * Simple concrete {@link Converter} that returns a predefined string.
     */
    private static class FixedStringConverter extends Converter<String> {
        private final String toReturn;

        FixedStringConverter(String toReturn) {
            this.toReturn = toReturn;
        }

        @Override
        public String convert(String event) {
            return toReturn;
        }
    }

    /**
     * Verifies that {@code getForegroundColorCode} returns the constant defined in
     * {@link ANSIConstants}.
     */
    @Test
    public void testGetForegroundColorCodeReturnsBlackConstant() {
        ExposedBlackCompositeConverter converter = new ExposedBlackCompositeConverter();
        String colourCode = converter.getForegroundColorCode("anyEvent");
        assertEquals("Foreground colour code must be BLACK_FG",
                ANSIConstants.BLACK_FG, colourCode);
    }

    /**
     * Checks that the {@code convert} method wraps the child converter's output
     * with the black foreground ANSI code and a reset (DEFAULT) code.
     */
    @Test
    public void testConvertWrapsChildOutputInBlack() {
        BlackCompositeConverter<String> converter = new BlackCompositeConverter<>();
        converter.setChildConverter(new FixedStringConverter("payload"));
        converter.start(); // ensure the converter is started as required by the lifecycle

        String result = converter.convert("ignoredEvent");

        String expected = ANSIConstants.BLACK_FG + "payload" + ANSIConstants.DEFAULT;
        assertEquals("Converted string should be wrapped in black colour codes", expected, result);
    }

    /**
     * Ensures that an empty string from the child converter is still wrapped correctly.
     */
    @Test
    public void testConvertWithEmptyChildOutput() {
        BlackCompositeConverter<String> converter = new BlackCompositeConverter<>();
        converter.setChildConverter(new FixedStringConverter(""));
        converter.start();

        String result = converter.convert("event");
        String expected = ANSIConstants.BLACK_FG + "" + ANSIConstants.DEFAULT;
        assertEquals("Even an empty payload must be wrapped with colour codes", expected, result);
    }

    /**
     * Validates the behaviour when the child converter returns {@code null}.
     * The contract of {@code CompositeConverter} (as used by Logback) treats a
     * {@code null} child output as an empty string, therefore the result should
     * consist only of the colour codes.
     */
    @Test
    public void testConvertWhenChildReturnsNull() {
        BlackCompositeConverter<String> converter = new BlackCompositeConverter<>();
        converter.setChildConverter(new FixedStringConverter(null));
        converter.start();

        String result = converter.convert("event");
        String expected = ANSIConstants.BLACK_FG + "" + ANSIConstants.DEFAULT;
        assertEquals("Null child output should be treated as empty and wrapped", expected, result);
    }

    /**
     * Uses reflection to invoke the protected {@code transform} method directly.
     * This confirms that the transformation logic is exactly the same as the
     * {@code convert} method's public contract.
     */
    @Test
    public void testProtectedTransformMethod() throws Exception {
        BlackCompositeConverter<String> converter = new BlackCompositeConverter<>();
        converter.setChildConverter(new FixedStringConverter("inner"));
        // No need to start the converter for a direct transform call.

        Method transformMethod = CompositeConverter.class.getDeclaredMethod("transform", Object.class, String.class);
        transformMethod.setAccessible(true);

        String transformed = (String) transformMethod.invoke(converter, "anyEvent", "inner");
        String expected = ANSIConstants.BLACK_FG + "inner" + ANSIConstants.DEFAULT;
        assertEquals("Protected transform should produce the same wrapped output", expected, transformed);
    }

    /**
     * Guarantees that the {@code toString} implementation contains the class name,
     * which is useful for debugging the conversion chain.
     */
    @Test
    public void testToStringContainsClassName() {
        BlackCompositeConverter<String> converter = new BlackCompositeConverter<>();
        String description = converter.toString();
        assertThat("toString should contain the class name", description, org.hamcrest.Matchers.containsString(BlackCompositeConverter.class.getSimpleName()));
    }
}
