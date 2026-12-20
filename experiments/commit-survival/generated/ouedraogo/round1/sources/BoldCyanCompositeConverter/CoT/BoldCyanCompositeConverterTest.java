package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * JUnit‑4 test suite for {@link BoldCyanCompositeConverter}.
 * The tests cover normal behaviour, edge‑cases and basic lifecycle handling.
 */
public class BoldCyanCompositeConverterTest {

    /** Simple child converter that always returns a predefined string */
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

    /** Sub‑class that exposes the protected method for direct testing */
    private static class TestableBoldCyanCompositeConverter<E> extends BoldCyanCompositeConverter<E> {
        public String publicGetForegroundColorCode(E event) {
            return super.getForegroundColorCode(event);
        }
    }

    /* ------------------- basic functional tests ------------------- */

    @Test
    public void testConvertAddsBoldCyanPrefix() {
        BoldCyanCompositeConverter<Object> converter = new BoldCyanCompositeConverter<>();
        converter.setChildConverter(new ConstantConverter<>("payload"));
        String result = converter.convert(new Object());

        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.CYAN_FG;
        assertThat("Result must start with the ANSI bold‑cyan prefix",
                result, startsWith(expectedPrefix));
        assertThat("Result must contain the original child output",
                result, containsString("payload"));
    }

    @Test
    public void testConvertWithEmptyChildOutput() {
        BoldCyanCompositeConverter<Object> converter = new BoldCyanCompositeConverter<>();
        converter.setChildConverter(new ConstantConverter<>(""));
        String result = converter.convert(new Object());

        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.CYAN_FG;
        assertThat(result, startsWith(expectedPrefix));
    }

    @Test
    public void testGetForegroundColorCodeReturnsBoldCyan() {
        TestableBoldCyanCompositeConverter<Object> converter = new TestableBoldCyanCompositeConverter<>();
        String code = converter.publicGetForegroundColorCode(new Object());
        assertEquals(ANSIConstants.BOLD + ANSIConstants.CYAN_FG, code);
    }

    /* ------------------- edge‑case & exception tests ------------------- */

    @Test
    public void testConvertWithNullEvent() {
        BoldCyanCompositeConverter<Object> converter = new BoldCyanCompositeConverter<>();
        converter.setChildConverter(new ConstantConverter<>("data"));
        String result = converter.convert(null);   // event is null

        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.CYAN_FG;
        assertThat(result, startsWith(expectedPrefix));
        assertThat(result, containsString("data"));
    }

    @Test
    public void testConvertWithNullChild() {
        BoldCyanCompositeConverter<Object> converter = new BoldCyanCompositeConverter<>();
        // No child converter is set on purpose
        try {
            String result = converter.convert(new Object());
            // Accept both a null result or a result that only contains the colour prefix
            if (result != null) {
                String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.CYAN_FG;
                assertThat(result, startsWith(expectedPrefix));
            }
        } catch (NullPointerException | IllegalStateException e) {
            // Acceptable – implementation may throw an unchecked exception when child is missing
        }
    }

    @Test
    public void testConvertWithLargePayload() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            sb.append('x');
        }
        String largePayload = sb.toString();

        BoldCyanCompositeConverter<Object> converter = new BoldCyanCompositeConverter<>();
        converter.setChildConverter(new ConstantConverter<>(largePayload));

        String result = converter.convert(new Object());

        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.CYAN_FG;
        assertThat(result, startsWith(expectedPrefix));
        assertThat(result.length(),
                greaterThanOrEqualTo(largePayload.length() + expectedPrefix.length()));
        assertThat(result, endsWith(largePayload));
    }

    @Test
    public void testRepeatedConvertCalls() {
        BoldCyanCompositeConverter<Object> converter = new BoldCyanCompositeConverter<>();
        converter.setChildConverter(new ConstantConverter<>("repeat"));

        String first = converter.convert(new Object());
        String second = converter.convert(new Object());

        assertEquals(first, second);
    }

    @Test
    public void testSetNullOptionList() {
        BoldCyanCompositeConverter<Object> converter = new BoldCyanCompositeConverter<>();
        // The API should tolerate a null option list
        converter.setOptionList(null);
        converter.setChildConverter(new ConstantConverter<>("opt"));
        String result = converter.convert(new Object());
        assertThat(result, containsString("opt"));
    }

    @Test
    public void testLifecycleDoesNotBreakConvert() {
        BoldCyanCompositeConverter<Object> converter = new BoldCyanCompositeConverter<>();
        converter.setChildConverter(new ConstantConverter<>("life"));
        converter.start();
        converter.stop();   // after stop we still invoke convert()
        String result = converter.convert(new Object());

        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.CYAN_FG;
        assertThat(result, startsWith(expectedPrefix));
        assertThat(result, containsString("life"));
    }
}
