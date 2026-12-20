package ch.qos.logback.core.pattern.color;
import ch.qos.logback.core.pattern.Converter;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.List;

/**
 * Unit tests for {@link BlackCompositeConverter}.
 *
 * The tests exercise the public API of {@link BlackCompositeConverter}
 * and verify that it correctly decorates the output of its child
 * {@link Converter} with the ANSI black foreground colour code.
 *
 * No external libraries (e.g., Mockito) are used – concrete test
 * implementations of {@link Converter} are created inline.
 */
public class BlackCompositeConverterTest {

    /**
     * Simple {@link Converter} implementation that returns a constant string.
     * This allows us to verify that the {@link BlackCompositeConverter}
     * correctly wraps the child output.
     */
    private static class ConstantStringConverter extends Converter<Object> {
        private final String value;

        ConstantStringConverter(String value) {
            this.value = value;
        }

        @Override
        public String convert(Object event) {
            return value;
        }
    }

    /**
     * {@link Converter} that deliberately returns {@code null}.  Used to
     * confirm that {@link BlackCompositeConverter} propagates a {@code null}
     * result rather than throwing an exception.
     */
    private static class NullReturningConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return null;
        }
    }

    /**
     * Helper that starts a {@link BlackCompositeConverter} instance.
     * Starting the converter is required because the parent classes
     * implement {@link LifeCycle} and may perform internal initialisation.
     */
    private static <E> BlackCompositeConverter<E> startConverter(BlackCompositeConverter<E> converter) {
        // The converter does not depend on a Context for these tests,
        // but the LifeCycle contract requires start() to be called.
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());
        return converter;
    }

    @Test
    public void testConvertWrapsChildOutputWithBlackForeground() {
        // Arrange
        BlackCompositeConverter<Object> blackConverter = startConverter(new BlackCompositeConverter<>());
        ConstantStringConverter child = new ConstantStringConverter("payload");
        blackConverter.setChildConverter(child);

        // Act
        String result = blackConverter.convert(new Object());

        // Assert
        assertNotNull("Result must not be null", result);
        // The result must start with the black foreground ANSI code.
        assertTrue("Result should start with BLACK_FG",
                result.startsWith(ANSIConstants.BLACK_FG));
        // The child output must be present in the middle.
        assertTrue("Result should contain the child output",
                result.contains("payload"));
        // The result should end with the default (reset) colour code.
        // Logback defines DEFAULT_FG as the code that restores the default foreground.
        assertTrue("Result should end with DEFAULT_FG",
                result.endsWith(ANSIConstants.DEFAULT_FG));
    }

    @Test
    public void testConvertPropagatesNullFromChild() {
        // Arrange
        BlackCompositeConverter<Object> blackConverter = startConverter(new BlackCompositeConverter<>());
        NullReturningConverter child = new NullReturningConverter();
        blackConverter.setChildConverter(child);

        // Act
        String result = blackConverter.convert(new Object());

        // Assert
        // When the child returns null, the composite should also return null.
        assertNull("Result should be null when child returns null", result);
    }

    @Test
    public void testGetForegroundColorCodeReturnsBlackConstant() throws Exception {
        // The protected method is exercised indirectly by the other tests,
        // but we also verify it directly via reflection for completeness.
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();

        // Use reflection to make the protected method accessible.
        java.lang.reflect.Method method =
                BlackCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);
        String colorCode = (String) method.invoke(converter, new Object());

        assertEquals("Foreground colour code must be BLACK_FG",
                ANSIConstants.BLACK_FG, colorCode);
    }

    @Test
    public void testOptionListDoesNotAffectColourWrapping() {
        // Arrange
        BlackCompositeConverter<Object> blackConverter = startConverter(new BlackCompositeConverter<>());
        ConstantStringConverter child = new ConstantStringConverter("data");
        blackConverter.setChildConverter(child);
        // Supply an arbitrary option list – the black converter does not use options.
        List<String> options = Collections.singletonList("unusedOption");
        blackConverter.setOptionList(options);

        // Act
        String result = blackConverter.convert(new Object());

        // Assert
        // The presence of options must not alter the colour wrapping.
        assertTrue("Result should still start with BLACK_FG", result.startsWith(ANSIConstants.BLACK_FG));
        assertTrue("Result should still end with DEFAULT_FG", result.endsWith(ANSIConstants.DEFAULT_FG));
        assertTrue("Result should contain the child payload", result.contains("data"));
    }

    @Test
    public void testFormattingInfoIsPreservedWhenNoChild() {
        // This test ensures that calling convert() when no child converter is set
        // does not throw an exception and returns null (the default behaviour of
        // CompositeConverter when child is absent).
        BlackCompositeConverter<Object> blackConverter = startConverter(new BlackCompositeConverter<>());
        // No child converter is set.

        String result = blackConverter.convert(new Object());

        assertNull("Result should be null when no child converter is configured", result);
    }
}
