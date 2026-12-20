package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BlackCompositeConverterTest {

    /**
     * Simple {@link Converter} implementation that always returns a fixed string.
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
     * Converter that returns {@code null}. Used to exercise the null‑return edge case.
     */
    private static class NullReturningConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return null;
        }
    }

    /**
     * Verify that the overridden {@code getForegroundColorCode} returns the
     * expected ANSI black foreground constant.
     */
    @Test
    public void testGetForegroundColorCode() {
        BlackCompositeConverter<String> converter = new BlackCompositeConverter<>();
        // the method is protected, but the test class resides in the same package,
        // therefore it is directly accessible.
        String code = converter.getForegroundColorCode(null);
        assertEquals("Foreground color code must be the black ANSI code",
                ANSIConstants.BLACK_FG, code);
    }

    /**
     * Basic transformation test – the child converter returns a normal string.
     */
    @Test
    public void testTransformWithNormalString() {
        BlackCompositeConverter<String> converter = new BlackCompositeConverter<>();
        converter.setChildConverter(new FixedStringConverter("hello"));

        // invoke the protected {@code transform} method directly
        String result = converter.transform("event", "hello");
        String expected = ANSIConstants.BLACK_FG + "hello" + ANSIConstants.DEFAULT_FG;
        assertEquals("Transform should wrap the input with black foreground and reset codes",
                expected, result);
    }

    /**
     * The {@code convert} method should delegate to the child converter and then
     * apply the colour wrapping.
     */
    @Test
    public void testConvertDelegatesToChildAndWraps() {
        BlackCompositeConverter<String> converter = new BlackCompositeConverter<>();
        converter.setChildConverter(new FixedStringConverter("world"));

        String result = converter.convert("anyEvent");
        String expected = ANSIConstants.BLACK_FG + "world" + ANSIConstants.DEFAULT_FG;
        assertEquals("Convert should produce colour‑wrapped output from the child converter",
                expected, result);
    }

    /**
     * Edge case – child converter returns an empty string.
     */
    @Test
    public void testTransformWithEmptyString() {
        BlackCompositeConverter<String> converter = new BlackCompositeConverter<>();
        converter.setChildConverter(new FixedStringConverter(""));

        String result = converter.convert("event");
        String expected = ANSIConstants.BLACK_FG + "" + ANSIConstants.DEFAULT_FG;
        assertEquals("Empty child output should still be wrapped with colour codes",
                expected, result);
    }

    /**
     * Edge case – child converter returns {@code null}. The contract of
     * {@link CompositeConverter} treats a {@code null} child output as the string
     * {@code "null"} (the default {@code String.valueOf} behaviour). The test
     * ensures that no {@link NullPointerException} is thrown and that the result
     * still contains the expected ANSI codes.
     */
    @Test
    public void testTransformWithNullFromChild() {
        BlackCompositeConverter<String> converter = new BlackCompositeConverter<>();
        converter.setChildConverter(new NullReturningConverter());

        String result = converter.convert("event");
        // The exact string representation of a null child is implementation‑dependent.
        // We assert that the result starts and ends with the correct ANSI codes and
        // that the middle part is the literal "null".
        assertThat(result, startsWith(ANSIConstants.BLACK_FG));
        assertThat(result, endsWith(ANSIConstants.DEFAULT_FG));
        assertThat(result, containsString("null"));
    }

    /**
     * Edge case – no child converter is set. According to the Logback source,
     * calling {@code convert} without a child should result in a {@link NullPointerException}
     * because the base implementation dereferences the child. We verify that this
     * exception is indeed thrown.
     */
    @Test(expected = NullPointerException.class)
    public void testConvertWithoutChildThrowsException() {
        BlackCompositeConverter<String> converter = new BlackCompositeConverter<>();
        // Intentionally do NOT set a child converter
        converter.convert("event"); // should throw NPE
    }
}
