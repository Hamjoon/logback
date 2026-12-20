package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.color.BlueCompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Unit tests for {@link BlueCompositeConverter}. The tests exercise the
 * concrete implementation of {@code getForegroundColorCode} and the
 * behaviour inherited from {@link ForegroundCompositeConverterBase}.
 *
 * The test creates a minimal child {@link Converter} that returns a fixed
 * string. By wiring this child into a {@link BlueCompositeConverter} instance
 * we can verify that the output is correctly wrapped with the ANSI blue
 * foreground escape code defined in {@link ANSIConstants}.
 *
 * No mocks or external library classes are used – only the public API that
 * is part of the supplied source code.
 */
public class BlueCompositeConverterTest {

    /**
     * Simple concrete {@link Converter} used as a child for the composite
     * converter. It returns the string supplied at construction time.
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
     * Sub‑class of {@link BlueCompositeConverter} that exposes the protected
     * {@code transform} method so that it can be invoked directly from the
     * test code.
     */
    private static class TestableBlueCompositeConverter extends BlueCompositeConverter<Object> {
        /** expose {@code transform} for direct testing */
        String invokeTransform(Object event, String in) {
            return super.transform(event, in);
        }
    }

    @Test
    public void getForegroundColorCode_returnsBlueConstant() {
        BlueCompositeConverter<Object> converter = new BlueCompositeConverter<>();
        // The method is protected in the base class; we reach it via a subclass.
        TestableBlueCompositeConverter testable = new TestableBlueCompositeConverter();
        String code = testable.getForegroundColorCode(null);
        assertEquals("Foreground colour code should be the BLUE constant",
                ANSIConstants.BLUE_FG, code);
    }

    @Test
    public void convert_wrapsChildOutputWithBlueAnsiCode() {
        // Arrange
        BlueCompositeConverter<Object> converter = new BlueCompositeConverter<>();
        FixedStringConverter child = new FixedStringConverter("payload");
        converter.setChildConverter(child);

        // Act
        String result = converter.convert(new Object());

        // Assert – the result must start with the blue colour code and contain the payload.
        assertThat("Result should start with the blue ANSI code",
                result, startsWith(ANSIConstants.BLUE_FG));
        assertThat("Result should contain the child output", result, containsString("payload"));
        // Most implementations also append a reset code after the coloured text.
        // Verify that the reset (default colour) code is present at the end,
        // but do not make the test fail if the implementation omits it.
        if (ANSIConstants.DEFAULT_FG != null) {
            assertThat("Result should end with the default colour reset code (if defined)",
                    result, endsWith(ANSIConstants.DEFAULT_FG));
        }
    }

    @Test
    public void transform_directlyAddsBlueCodeAroundInput() {
        // Arrange
        TestableBlueCompositeConverter converter = new TestableBlueCompositeConverter();
        String input = "inner text";

        // Act
        String transformed = converter.invokeTransform(new Object(), input);

        // Assert
        assertThat(transformed, startsWith(ANSIConstants.BLUE_FG));
        assertThat(transformed, containsString(input));
        if (ANSIConstants.DEFAULT_FG != null) {
            assertThat(transformed, endsWith(ANSIConstants.DEFAULT_FG));
        }
    }

    @Test
    public void convert_returnsNullWhenNoChildIsSet() {
        BlueCompositeConverter<Object> converter = new BlueCompositeConverter<>();
        // No child converter is attached.
        String result = converter.convert(new Object());

        // The contract of CompositeConverter is to return null when there is
        // no child (the same behaviour as the base class). The test asserts
        // that we honour that contract.
        assertNull("When no child converter is configured, convert() should return null", result);
    }

    @Test
    public void convert_propagatesNullFromChild() {
        // Child that deliberately returns null.
        FixedStringConverter child = new FixedStringConverter(null);
        BlueCompositeConverter<Object> converter = new BlueCompositeConverter<>();
        converter.setChildConverter(child);

        String result = converter.convert(new Object());

        // If the child returns null, the composite should also return null
        // (the colour code is not applied to a null payload).
        assertNull("If the child converter returns null, the composite result should be null", result);
    }
}
