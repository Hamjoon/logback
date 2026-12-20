package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BoldBlueCompositeConverterTest {

    /**
     * Simple {@link Converter} implementation that returns a fixed string.
     */
    private static class FixedStringConverter extends Converter<Object> {
        private final String toReturn;

        FixedStringConverter(String toReturn) {
            this.toReturn = toReturn;
        }

        @Override
        public String convert(Object event) {
            return toReturn;
        }
    }

    /**
     * Simple {@link Converter} implementation that returns {@code null}.
     */
    private static class NullStringConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return null;
        }
    }

    /**
     * Helper subclass that makes the protected {@code getForegroundColorCode}
     * method visible for testing.
     */
    private static class TestableBoldBlueCompositeConverter<E> extends BoldBlueCompositeConverter<E> {
        @Override
        public String getForegroundColorCode(E event) {
            return super.getForegroundColorCode(event);
        }
    }

    /**
     * Verify that the overridden {@code getForegroundColorCode} returns the
     * expected ANSI sequence (bold + blue foreground).
     */
    @Test
    public void testGetForegroundColorCode() {
        TestableBoldBlueCompositeConverter<Object> converter = new TestableBoldBlueCompositeConverter<>();
        String code = converter.getForegroundColorCode(new Object());
        assertThat("Foreground code should be BOLD + BLUE_FG",
                code, is(equalTo(ANSIConstants.BOLD + ANSIConstants.BLUE_FG)));
    }

    /**
     * Basic functionality test: when a child converter returns a normal string,
     * the composite converter should prepend the ANSI color code.
     */
    @Test
    public void testConvertWithNormalChild() {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();
        converter.setChildConverter(new FixedStringConverter("payload"));

        String result = converter.convert(new Object());

        // The result must start with the bold‑blue prefix.
        assertThat(result, startsWith(ANSIConstants.BOLD + ANSIConstants.BLUE_FG));
        // It must contain the original payload.
        assertThat(result, containsString("payload"));
        // The payload should appear after the prefix.
        assertThat(result.indexOf("payload"), greaterThan((int) (ANSIConstants.BOLD + ANSIConstants.BLUE_FG).length() - 1));
    }

    /**
     * Edge case: the child converter is {@code null}. The composite converter
     * should not throw a {@link NullPointerException} and should simply return
     * {@code null} (the behaviour of the base class in this situation).
     */
    @Test
    public void testConvertWithNullChild() {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();
        converter.setChildConverter(null);

        String result = converter.convert(new Object());

        // No NPE should be thrown; the contract of the base class is to return null.
        assertNull(result);
    }

    /**
     * Edge case: the child converter returns {@code null}. The composite
     * converter must still apply the colour code (or at least not fail).
     */
    @Test
    public void testConvertWhenChildReturnsNull() {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();
        converter.setChildConverter(new NullStringConverter());

        String result = converter.convert(new Object());

        // Even though the child returned null, the transformer should handle it gracefully.
        // The expected behaviour is that the result is just the colour prefix (no payload).
        assertNotNull(result);
        assertThat(result, startsWith(ANSIConstants.BOLD + ANSIConstants.BLUE_FG));
        // No additional characters after the prefix (i.e., the payload is null/empty).
        assertThat(result.length(), is((ANSIConstants.BOLD + ANSIConstants.BLUE_FG).length()));
    }

    /**
     * Edge case: the event object passed to {@code convert} is {@code null}.
     * The converter must handle a {@code null} event without throwing.
     */
    @Test
    public void testConvertWithNullEvent() {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();
        converter.setChildConverter(new FixedStringConverter("nullEventTest"));

        String result = converter.convert(null);

        assertNotNull(result);
        assertThat(result, startsWith(ANSIConstants.BOLD + ANSIConstants.BLUE_FG));
        assertThat(result, containsString("nullEventTest"));
    }

    /**
     * Verify that the composite converter correctly delegates to its child
     * when multiple conversions are chained (i.e., when the child has a next
     * converter). This ensures that the internal chaining mechanism does not
     * interfere with colourisation.
     */
    @Test
    public void testConvertWithChainedChildConverters() {
        // First child returns "first".
        FixedStringConverter first = new FixedStringConverter("first");
        // Second child returns "second".
        FixedStringConverter second = new FixedStringConverter("second");

        // Chain them: first -> second
        first.setNext(second);

        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();
        converter.setChildConverter(first);

        String result = converter.convert(new Object());

        // The result should contain both payloads in order.
        assertThat(result, startsWith(ANSIConstants.BOLD + ANSIConstants.BLUE_FG));
        assertThat(result, containsString("first"));
        assertThat(result, containsString("second"));
        // Ensure order.
        assertThat(result.indexOf("first"), lessThan(result.indexOf("second")));
    }
}
