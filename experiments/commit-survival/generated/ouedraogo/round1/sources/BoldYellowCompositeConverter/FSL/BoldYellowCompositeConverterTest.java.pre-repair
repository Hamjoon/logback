package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Unit tests for {@link BoldYellowCompositeConverter}.
 *
 * The tests focus on the concrete behaviour introduced by this class:
 * <ul>
 *   <li>the colour code returned by {@code getForegroundColorCode}</li>
 *   <li>the way {@code convert} wraps the output of its child converter</li>
 *   <li>handling of edge‑cases such as a {@code null} child or a {@code null} event</li>
 * </ul>
 *
 * No mocking frameworks are used – concrete helper classes are created
 * directly in the test code, as required by the task description.
 */
public class BoldYellowCompositeConverterTest {

    /**
     * Helper subclass that makes the protected {@code getForegroundColorCode}
     * method public for testing.
     */
    private static class ExposedBoldYellowCompositeConverter<E> extends BoldYellowCompositeConverter<E> {
        public String exposeGetForegroundColorCode(E event) {
            return super.getForegroundColorCode(event);
        }
    }

    /**
     * Simple {@link Converter} implementation that returns a constant string
     * regardless of the event passed to it.
     */
    private static class ConstantConverter<E> extends Converter<E> {
        private final String constant;

        ConstantConverter(String constant) {
            this.constant = constant;
        }

        @Override
        public String convert(E event) {
            return constant;
        }
    }

    /**
     * Verify that the colour code produced by the protected method is exactly
     * the concatenation of {@link ANSIConstants#BOLD} and {@link ANSIConstants#YELLOW_FG}.
     */
    @Test
    public void getForegroundColorCode_returnsBoldYellow() {
        ExposedBoldYellowCompositeConverter<Object> converter = new ExposedBoldYellowCompositeConverter<>();
        String colourCode = converter.exposeGetForegroundColorCode(new Object());

        assertEquals("The colour code must be BOLD + YELLOW_FG",
                ANSIConstants.BOLD + ANSIConstants.YELLOW_FG,
                colourCode);
    }

    /**
     * The {@code convert} method of {@link BoldYellowCompositeConverter} should
     * prepend the colour code to the child converter's output and append the
     * ANSI reset sequence (if any).  Because the reset sequence is defined in
     * {@code ForegroundCompositeConverterBase} and not visible here, the test
     * only asserts that the result:
     * <ul>
     *   <li>starts with the expected colour code</li>
     *   <li>contains the child output</li>
     * </ul>
     */
    @Test
    public void convert_wrapsChildOutputWithBoldYellow() {
        // Arrange
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();
        ConstantConverter<Object> child = new ConstantConverter<>("payload");
        converter.setChildConverter(child);
        converter.start();            // lifecycle start – required by the framework
        child.start();                // child also needs to be started

        // Act
        String result = converter.convert(new Object());

        // Assert
        assertNotNull("Result must not be null when child is present", result);
        assertThat("Result must start with the bold‑yellow colour code",
                result, startsWith(ANSIConstants.BOLD + ANSIConstants.YELLOW_FG));
        assertThat("Result must contain the child converter's payload",
                result, containsString("payload"));
    }

    /**
     * When the child converter is {@code null}, the implementation should
     * gracefully return {@code null} instead of throwing a {@link NullPointerException}.
     */
    @Test
    public void convert_returnsNullWhenChildIsNull() {
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();
        converter.setChildConverter(null);
        converter.start();

        String result = converter.convert(new Object());

        assertNull("Result must be null when there is no child converter", result);
    }

    /**
     * Passing a {@code null} event to {@code convert} must still produce a
     * correctly wrapped string, because the colour code does not depend on the
     * event instance.
     */
    @Test
    public void convert_handlesNullEvent() {
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();
        ConstantConverter<Object> child = new ConstantConverter<>("null‑event‑test");
        converter.setChildConverter(child);
        converter.start();
        child.start();

        String result = converter.convert(null);

        assertNotNull("Result must not be null even when the event is null", result);
        assertThat(result, startsWith(ANSIConstants.BOLD + ANSIConstants.YELLOW_FG));
        assertThat(result, containsString("null‑event‑test"));
    }

    /**
     * Multiple invocations of {@code convert} must be idempotent – each call
     * should produce the same output for the same child and event.
     */
    @Test
    public void convert_isIdempotent() {
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();
        ConstantConverter<Object> child = new ConstantConverter<>("repeat");
        converter.setChildConverter(child);
        converter.start();
        child.start();

        String first = converter.convert(new Object());
        String second = converter.convert(new Object());

        assertEquals("Subsequent calls must return identical strings", first, second);
    }
}
