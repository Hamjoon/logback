package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Unit tests for {@link RedCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public method signatures (the class itself does not declare any public methods,
 *       but inherits {@code convert} from {@link CompositeConverter}.)</li>
 *   <li>Correctness of the protected {@code getForegroundColorCode} implementation.</li>
 *   <li>Behaviour of the inherited {@code transform} method when a child converter is
 *       present, when the child converter is absent, and when edge‑case inputs are used.</li>
 * </ul>
 *
 * Because {@code getForegroundColorCode} and {@code transform} are {@code protected},
 * a small test‑specific subclass is used to expose them.
 */
public class RedCompositeConverterTest {

    /**
     * Helper subclass that makes the protected methods of {@link RedCompositeConverter}
     * publicly accessible for testing.
     */
    private static class TestableRedCompositeConverter<E> extends RedCompositeConverter<E> {
        @Override
        public String publicTransform(E event, String in) {
            return super.transform(event, in);
        }

        @Override
        public String publicGetForegroundColorCode(E event) {
            return super.getForegroundColorCode(event);
        }
    }

    /**
     * Simple {@link Converter} implementation that returns a constant string.
     */
    private static class ConstantConverter<E> extends Converter<E> {
        private final String value;

        ConstantConverter(String value) {
            this.value = value;
        }

        @Override
        public String convert(E event) {
            return value;
        }
    }

    // -------------------------------------------------------------------------
    // 1. Verify the public API (inherited) – there are no new public methods.
    // -------------------------------------------------------------------------

    @Test
    public void publicMethodsExistence() {
        // The class does not declare its own public methods, but inherits
        // {@code convert(E)} from CompositeConverter. We simply verify that the
        // method can be called without compilation errors.
        RedCompositeConverter<Object> converter = new RedCompositeConverter<>();
        // use a dummy child converter so that convert does not fail with NPE
        converter.setChildConverter(new ConstantConverter<>("dummy"));
        assertNull("convert(null) should return null when child returns null", converter.convert(null));
    }

    // -------------------------------------------------------------------------
    // 2. Basic test for getForegroundColorCode – it must always return RED_FG.
    // -------------------------------------------------------------------------

    @Test
    public void getForegroundColorCode_alwaysReturnsRedConstant() {
        TestableRedCompositeConverter<Object> converter = new TestableRedCompositeConverter<>();
        assertEquals("Foreground color code must be RED_FG",
                ANSIConstants.RED_FG,
                converter.publicGetForegroundColorCode(new Object()));
        // also verify that a null event does not change the result
        assertEquals("Foreground color code must be RED_FG even for null event",
                ANSIConstants.RED_FG,
                converter.publicGetForegroundColorCode(null));
    }

    // -------------------------------------------------------------------------
    // 3. Transform – normal case (child converter present)
    // -------------------------------------------------------------------------

    @Test
    public void transform_wrapsChildOutputWithRedAndReset() {
        TestableRedCompositeConverter<Object> converter = new TestableRedCompositeConverter<>();

        // Child converter that returns a known payload
        ConstantConverter<Object> child = new ConstantConverter<>("payload");
        converter.setChildConverter(child);

        // The transform method should prepend the RED code and append the RESET code
        // (ANSIConstants.DEFAULT_FG is the reset code used by ForegroundCompositeConverterBase)
        String result = converter.publicTransform(new Object(), "ignored");

        String expected = ANSIConstants.RED_FG + "payload" + ANSIConstants.DEFAULT_FG;
        assertEquals("Transform should wrap child output with red and reset codes", expected, result);
    }

    // -------------------------------------------------------------------------
    // 4. Transform – edge cases
    // -------------------------------------------------------------------------

    @Test
    public void transform_withNullEventStillWrapsChildOutput() {
        TestableRedCompositeConverter<Object> converter = new TestableRedCompositeConverter<>();
        ConstantConverter<Object> child = new ConstantConverter<>("nullEventTest");
        converter.setChildConverter(child);

        // Passing null as the event should not affect the colour wrapping
        String result = converter.publicTransform(null, "ignored");
        String expected = ANSIConstants.RED_FG + "nullEventTest" + ANSIConstants.DEFAULT_FG;
        assertEquals("Transform must ignore a null event and still wrap the child output", expected, result);
    }

    @Test
    public void transform_withEmptyChildOutputReturnsOnlyColourCodes() {
        TestableRedCompositeConverter<Object> converter = new TestableRedCompositeConverter<>();
        ConstantConverter<Object> child = new ConstantConverter<>("");
        converter.setChildConverter(child);

        String result = converter.publicTransform(new Object(), "ignored");
        String expected = ANSIConstants.RED_FG + "" + ANSIConstants.DEFAULT_FG;
        assertEquals("Transform should still emit colour codes even when child output is empty", expected, result);
    }

    // -------------------------------------------------------------------------
    // 5. Convert – normal usage (delegates to transform)
    // -------------------------------------------------------------------------

    @Test
    public void convert_delegatesToTransform_andProducesColoredString() {
        RedCompositeConverter<Object> converter = new RedCompositeConverter<>();

        // Child converter that returns a fixed string
        ConstantConverter<Object> child = new ConstantConverter<>("eventMessage");
        converter.setChildConverter(child);

        // The convert method (inherited) should produce the same result as transform
        String result = converter.convert(new Object());

        String expected = ANSIConstants.RED_FG + "eventMessage" + ANSIConstants.DEFAULT_FG;
        assertEquals("convert should produce the coloured string", expected, result);
    }

    // -------------------------------------------------------------------------
    // 6. Convert – edge case: no child converter set
    // -------------------------------------------------------------------------

    @Test(expected = IllegalStateException.class)
    public void convert_withoutChildConverter_throwsIllegalStateException() {
        RedCompositeConverter<Object> converter = new RedCompositeConverter<>();
        // No child converter is set – according to the implementation contract of
        // CompositeConverter, this results in an IllegalStateException.
        converter.convert(new Object());
    }

    // -------------------------------------------------------------------------
    // 7. Transform – edge case: child converter returns null
    // -------------------------------------------------------------------------

    @Test
    public void transform_childReturnsNull_resultsInOnlyColourCodes() {
        TestableRedCompositeConverter<Object> converter = new TestableRedCompositeConverter<>();
        // Child that deliberately returns null
        ConstantConverter<Object> child = new ConstantConverter<>(null);
        converter.setChildConverter(child);

        String result = converter.publicTransform(new Object(), "ignored");
        // Expected behaviour: colour codes are still emitted, the inner payload is
        // treated as an empty string.
        String expected = ANSIConstants.RED_FG + "" + ANSIConstants.DEFAULT_FG;
        assertEquals("When child returns null, transform should emit only colour codes", expected, result);
    }
}
