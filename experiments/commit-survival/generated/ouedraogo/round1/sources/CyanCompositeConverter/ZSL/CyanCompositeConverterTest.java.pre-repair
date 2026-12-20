package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Unit tests for {@link CyanCompositeConverter}.
 *
 * <p>The tests focus on the concrete behaviour supplied by
 * {@code CyanCompositeConverter} – namely that it supplies the cyan foreground
 * ANSI code and that the inherited {@code transform} method wraps the output
 * of a child converter with that code.</p>
 *
 * <p>Only public API (or reflection where necessary) is used; no external
 * mocking frameworks are required.</p>
 */
public class CyanCompositeConverterTest {

    /**
     * Helper {@link Converter} implementation that simply returns a fixed string.
     */
    private static class FixedStringConverter extends Converter<String> {
        private final String fixed;

        FixedStringConverter(String fixed) {
            this.fixed = fixed;
        }

        @Override
        public String convert(String event) {
            return fixed;
        }
    }

    /**
     * Verify that the protected {@code getForegroundColorCode} method returns the
     * cyan ANSI constant defined in {@link ANSIConstants}.
     */
    @Test
    public void testGetForegroundColorCodeViaReflection() throws Exception {
        CyanCompositeConverter<String> converter = new CyanCompositeConverter<>();

        // The method is protected, so we obtain it via reflection.
        Method method = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);
        String result = (String) method.invoke(converter, (Object) null);

        assertEquals("The foreground color code must be the cyan constant",
                ANSIConstants.CYAN_FG, result);
    }

    /**
     * The {@code convert} method (inherited from {@link CompositeConverter})
     * delegates to {@code transform}.  The base class {@code ForegroundCompositeConverterBase}
     * wraps the child converter output with the foreground color code and a reset
     * code (if present).  This test ensures the cyan code is prefixed and that the
     * original child output is present in the final result.
     */
    @Test
    public void testTransformWrapsChildOutput() {
        // Arrange
        CyanCompositeConverter<String> cyanConverter = new CyanCompositeConverter<>();
        FixedStringConverter child = new FixedStringConverter("payload");
        cyanConverter.setChildConverter(child);

        // Act
        String result = cyanConverter.convert("any-event");

        // Assert
        assertNotNull("Result should never be null", result);
        assertTrue("Result must start with the cyan ANSI code",
                result.startsWith(ANSIConstants.CYAN_FG));
        assertTrue("Result must contain the original child output",
                result.contains("payload"));
    }

    /**
     * When no child converter is set, the base implementation should gracefully
     * handle a {@code null} child and simply return {@code null}.  This behaviour
     * is defined in {@link CompositeConverter} (it returns {@code null} if the
     * child is {@code null}).  The test confirms that no {@code NullPointerException}
     * is thrown.
     */
    @Test
    public void testConvertWithoutChildReturnsNull() {
        CyanCompositeConverter<String> converter = new CyanCompositeConverter<>();
        // No child set
        assertNull("convert() should return null when no child converter is configured",
                converter.convert("event"));
    }

    /**
     * Verify the LifeCycle contract inherited from {@link DynamicConverter}.
     */
    @Test
    public void testLifecycleMethods() {
        CyanCompositeConverter<String> converter = new CyanCompositeConverter<>();

        // Initially not started
        assertFalse("Initially the converter must not be started", converter.isStarted());

        // Start and verify
        converter.start();
        assertTrue("After start() the converter must be started", converter.isStarted());

        // Stop and verify
        converter.stop();
        assertFalse("After stop() the converter must not be started", converter.isStarted());
    }

    /**
     * Ensure that {@code setOptionList} and {@code getFirstOption} work as expected.
     * The concrete class does not use options, but the inherited behaviour must be
     * functional.
     */
    @Test
    public void testOptionHandling() {
        CyanCompositeConverter<String> converter = new CyanCompositeConverter<>();

        // No options set yet
        assertNull("First option should be null when no options are provided",
                converter.getFirstOption());

        // Provide a single option and verify retrieval
        java.util.List<String> options = java.util.Collections.singletonList("opt1");
        converter.setOptionList(options);
        assertEquals("First option must match the one supplied",
                "opt1", converter.getFirstOption());
    }
}
