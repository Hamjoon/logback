package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.color.RedCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link RedCompositeConverter}.
 *
 * The tests exercise the behaviour inherited from {@link ForegroundCompositeConverterBase}:
 * <ul>
 *   <li>the colour code supplied by {@code getForegroundColorCode}</li>
 *   <li>the transformation of the child converter output (including handling of {@code null})</li>
 *   <li>the interaction with the {@link CompositeConverter} API (setting/getting child converter)</li>
 * </ul>
 *
 * No external mocking frameworks are used – a minimal concrete {@link Converter}
 * implementation is provided inside the test class.
 */
public class RedCompositeConverterTest {

    /** Simple {@link Converter} that always returns a predefined string. */
    private static class ConstantConverter implements Converter<Object> {
        private final String constant;

        ConstantConverter(String constant) {
            this.constant = constant;
        }

        @Override
        public String convert(Object event) {
            return constant;
        }
    }

    /** {@link Converter} that returns {@code null} for any event. */
    private static class NullReturningConverter implements Converter<Object> {
        @Override
        public String convert(Object event) {
            return null;
        }
    }

    /**
     * Verify that the converter wraps the child output with the red foreground
     * ANSI code and the default (reset) code.
     */
    @Test
    public void testConvertWithNonNullChildOutput() {
        // Arrange
        RedCompositeConverter<Object> redConverter = new RedCompositeConverter<>();
        String childOutput = "payload";
        redConverter.setChildConverter(new ConstantConverter(childOutput));
        redConverter.start(); // life‑cycle start – required by the framework

        // Act
        String result = redConverter.convert(new Object()); // event is irrelevant for colour code

        // Assert
        assertNotNull("Result must not be null", result);
        assertTrue("Result must start with the red foreground code",
                result.startsWith(ANSIConstants.RED_FG));
        assertTrue("Result must end with the default foreground reset code",
                result.endsWith(ANSIConstants.DEFAULT_FG));
        assertTrue("Result must contain the child output in the middle",
                result.contains(childOutput));
        // Exact concatenation check
        String expected = ANSIConstants.RED_FG + childOutput + ANSIConstants.DEFAULT_FG;
        assertEquals("Exact colour‑wrapped string expected", expected, result);
    }

    /**
     * When the child converter returns {@code null}, the composite converter
     * should also return {@code null} (no colour codes are added).
     */
    @Test
    public void testConvertWhenChildReturnsNull() {
        // Arrange
        RedCompositeConverter<Object> redConverter = new RedCompositeConverter<>();
        redConverter.setChildConverter(new NullReturningConverter());
        redConverter.start();

        // Act
        String result = redConverter.convert(new Object());

        // Assert
        assertNull("Result must be null when child output is null", result);
    }

    /**
     * If no child converter is set, {@code convert} must return {@code null}
     * (the base {@link CompositeConverter} guards against a missing child).
     */
    @Test
    public void testConvertWithoutChildConverter() {
        // Arrange
        RedCompositeConverter<Object> redConverter = new RedCompositeConverter<>();
        redConverter.start();

        // Act
        String result = redConverter.convert(new Object());

        // Assert
        assertNull("Result must be null when no child converter is configured", result);
    }

    /**
     * The getter/setter for the child converter should work as defined in
     * {@link CompositeConverter}.
     */
    @Test
    public void testChildConverterGetterSetter() {
        // Arrange
        RedCompositeConverter<Object> redConverter = new RedCompositeConverter<>();
        ConstantConverter child = new ConstantConverter("test");

        // Act
        redConverter.setChildConverter(child);
        Converter<Object> retrieved = redConverter.getChildConverter();

        // Assert
        assertSame("Getter should return the same instance that was set", child, retrieved);
    }

    /**
     * The colour code supplied by {@code getForegroundColorCode} must be the
     * constant defined in {@link ANSIConstants#RED_FG}.  The method is protected,
     * therefore we invoke it indirectly via {@code convert}.
     */
    @Test
    public void testForegroundColorCodeIsRed() {
        // Arrange
        RedCompositeConverter<Object> redConverter = new RedCompositeConverter<>();
        redConverter.setChildConverter(new ConstantConverter("x"));
        redConverter.start();

        // Act
        String result = redConverter.convert(new Object());

        // Assert
        assertTrue("Result must contain the red foreground ANSI code",
                result.startsWith(ANSIConstants.RED_FG));
    }

    /**
     * Verify that an empty string from the child is still wrapped correctly.
     */
    @Test
    public void testConvertWithEmptyChildOutput() {
        // Arrange
        RedCompositeConverter<Object> redConverter = new RedCompositeConverter<>();
        redConverter.setChildConverter(new ConstantConverter(""));
        redConverter.start();

        // Act
        String result = redConverter.convert(new Object());

        // Assert
        String expected = ANSIConstants.RED_FG + "" + ANSIConstants.DEFAULT_FG;
        assertEquals("Empty child output should still be wrapped with colour codes", expected, result);
    }
}
