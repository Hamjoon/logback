package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * JUnit‑4 test suite for {@link BoldRedCompositeConverter}.
 *
 * <p>The tests focus on the only public behaviour that can be observed
 * from the {@code BoldRedCompositeConverter} class itself:
 *
 * <ul>
 *   <li>the {@code getForegroundColorCode(..)} method must always return the
 *       ANSI sequence for bold red, irrespective of the supplied event;</li>
 *   <li>the {@code convert(..)} method inherited from {@link CompositeConverter}
 *       must delegate to the child {@link Converter}, then wrap the result
 *       with the colour code returned by {@code getForegroundColorCode} and the
 *       reset code defined in {@link ANSIConstants}.</li>
 *   <li>edge‑cases such as a {@code null} child converter or a child that returns
 *       {@code null} are exercised to ensure the implementation behaves
 *       predictably (i.e. returns {@code null} rather than throwing NPE).</li>
 * </ul>
 *
 * <p>All auxiliary converter implementations are concrete (no mocks) and live
 * inside the test class, satisfying the requirement to avoid mocking or
 * subclassing abstract library classes.</p>
 */
public class BoldRedCompositeConverterTest {

    /**
     * Simple {@link Converter} implementation that always returns a fixed string.
     */
    private static class FixedStringConverter extends Converter<Object> {
        private final String value;

        FixedStringConverter(String value) {
            this.value = value;
        }

        @Override
        public String convert(Object event) {
            // The event is ignored – we only care about the fixed output.
            return value;
        }
    }

    /**
     * {@link Converter} that returns {@code null} regardless of the input.
     */
    private static class NullReturningConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return null;
        }
    }

    /**
     * Verify that {@code getForegroundColorCode(..)} always returns the ANSI
     * sequence for bold red, independent of the event argument (including {@code null}).
     */
    @Test
    public void testGetForegroundColorCodeReturnsBoldRed() {
        BoldRedCompositeConverter<Object> converter = new BoldRedCompositeConverter<>();

        // The contract of the method does not depend on the event instance.
        String codeFromNull = converter.getForegroundColorCode(null);
        String codeFromObject = converter.getForegroundColorCode(new Object());

        assertThat("The colour code must start with the bold attribute",
                codeFromNull, startsWith(ANSIConstants.BOLD));
        assertThat("The colour code must contain the red foreground attribute",
                codeFromNull, containsString(ANSIConstants.RED_FG));

        // Both invocations must be identical.
        assertEquals("Colour code must be deterministic", codeFromNull, codeFromObject);
    }

    /**
     * When a child converter is present and returns a non‑null string,
     * {@code convert(..)} must wrap that string with the bold‑red colour code
     * and the reset code.
     */
    @Test
    public void testConvertWrapsChildOutputWithColorCodes() {
        BoldRedCompositeConverter<Object> converter = new BoldRedCompositeConverter<>();

        // Child that returns a known payload.
        FixedStringConverter child = new FixedStringConverter("payload");
        converter.setChildConverter(child);

        String result = converter.convert(new Object());

        // Expected prefix and suffix.
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.RED_FG;
        String expectedSuffix = ANSIConstants.DEFAULT; // DEFAULT is the reset code in ANSIConstants.

        assertNotNull("Result must not be null when child returns a non‑null string", result);
        assertThat("Result must start with the colour prefix", result, startsWith(expectedPrefix));
        assertThat("Result must end with the reset code", result, endsWith(expectedSuffix));
        assertThat("Result must contain the original payload", result, containsString("payload"));
    }

    /**
     * If the child converter is {@code null}, {@code convert(..)} should return {@code null}
     * rather than throwing a {@link NullPointerException}.
     */
    @Test
    public void testConvertWithNullChildReturnsNull() {
        BoldRedCompositeConverter<Object> converter = new BoldRedCompositeConverter<>();
        // Explicitly leave the child converter unset (null).

        String result = converter.convert(new Object());

        assertNull("When no child converter is set, convert should return null", result);
    }

    /**
     * If the child converter returns {@code null}, the composite converter must also
     * return {@code null}. This mirrors the behaviour of the base {@link CompositeConverter}
     * implementation, which forwards a {@code null} payload without attempting to wrap it.
     */
    @Test
    public void testConvertWhenChildReturnsNullReturnsNull() {
        BoldRedCompositeConverter<Object> converter = new BoldRedCompositeConverter<>();

        // Child that deliberately returns null.
        NullReturningConverter nullChild = new NullReturningConverter();
        converter.setChildConverter(nullChild);

        String result = converter.convert(new Object());

        assertNull("When child returns null, convert should propagate null", result);
    }

    /**
     * The colour code must be immutable – calling {@code getForegroundColorCode}
     * repeatedly must not change the internal state of the converter.
     */
    @Test
    public void testRepeatedCallsDoNotAlterState() {
        BoldRedCompositeConverter<Object> converter = new BoldRedCompositeConverter<>();

        String first = converter.getForegroundColorCode(new Object());
        String second = converter.getForegroundColorCode(new Object());
        String third = converter.getForegroundColorCode(null);

        assertEquals("First and second calls must be identical", first, second);
        assertEquals("First and third calls must be identical", first, third);
    }
}
