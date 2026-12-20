package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.Collections;

/**
 * JUnit‑4 test suite for {@link BoldRedCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API inherited from {@link CompositeConverter} (the {@code convert} method).</li>
 *   <li>The protected {@code getForegroundColorCode} implementation.</li>
 *   <li>Typical usage with a child converter, as well as edge‑cases such as a null child,
 *       a child that returns {@code null}, and a {@code null} event object.</li>
 * </ul>
 *
 * No mocking frameworks are used – concrete implementations of the required
 * abstract classes are supplied as tiny test helpers.
 */
public class BoldRedCompositeConverterTest {

    /**
     * Helper subclass that makes the protected {@code getForegroundColorCode}
     * method visible for testing.
     */
    private static class TestableBoldRedCompositeConverter<E> extends BoldRedCompositeConverter<E> {
        public String exposeGetForegroundColorCode(E event) {
            return super.getForegroundColorCode(event);
        }
    }

    /**
     * Very small {@link Converter} implementation that simply returns a
     * predefined string when {@code convert} is invoked.
     */
    private static class StubStringConverter extends Converter<String> {
        private final String result;

        StubStringConverter(String result) {
            this.result = result;
        }

        @Override
        public String convert(String event) {
            return result;
        }
    }

    /**
     * --------------------------------------------------------------------
     *  Test 1 – verify that the protected method returns the expected ANSI
     *  escape sequence (BOLD + RED foreground).
     * --------------------------------------------------------------------
     */
    @Test
    public void getForegroundColorCode_shouldReturnBoldRed() {
        TestableBoldRedCompositeConverter<String> converter = new TestableBoldRedCompositeConverter<>();

        // any non‑null event – the implementation ignores the argument
        String code = converter.exposeGetForegroundColorCode("any-event");
        assertThat(code, is(ANSIConstants.BOLD + ANSIConstants.RED_FG));

        // also verify that a null event does not cause NPE and yields the same code
        String nullCode = converter.exposeGetForegroundColorCode(null);
        assertThat(nullCode, is(ANSIConstants.BOLD + ANSIConstants.RED_FG));
    }

    /**
     * --------------------------------------------------------------------
     *  Test 2 – {@code convert} with a proper child converter.
     *
     *  Expected behaviour (as defined by {@link ForegroundCompositeConverterBase})
     *  is that the output is wrapped with the colour code returned by
     *  {@code getForegroundColorCode} and terminated with the reset code
     *  {@code ANSIConstants.DEFAULT}.
     * --------------------------------------------------------------------
     */
    @Test
    public void convert_withChildConverter_shouldWrapOutputInBoldRed() {
        BoldRedCompositeConverter<String> converter = new BoldRedCompositeConverter<>();

        // set a simple child that returns a known string
        converter.setChildConverter(new StubStringConverter("payload"));
        converter.start(); // lifecycle start – required by the base classes

        String result = converter.convert("event");

        // the result must start with the colour prefix and end with the reset code
        assertThat(result, startsWith(ANSIConstants.BOLD + ANSIConstants.RED_FG));
        assertThat(result, endsWith(ANSIConstants.DEFAULT));

        // the payload must appear unchanged between the two ANSI codes
        String expectedMiddle = "payload";
        assertThat(result, containsString(expectedMiddle));
    }

    /**
     * --------------------------------------------------------------------
     *  Test 3 – {@code convert} when no child converter has been supplied.
     *
     *  The contract of {@link CompositeConverter} is to return {@code null}
     *  when there is nothing to transform.
     * --------------------------------------------------------------------
     */
    @Test
    public void convert_withoutChildConverter_shouldReturnNull() {
        BoldRedCompositeConverter<String> converter = new BoldRedCompositeConverter<>();
        converter.start(); // start the component – still no child set

        String result = converter.convert("event");
        assertNull("Expected null when child converter is not set", result);
    }

    /**
     * --------------------------------------------------------------------
     *  Test 4 – {@code convert} when the child converter returns {@code null}.
     *
     *  The base implementation should still prepend the colour prefix and
     *  append the reset code, effectively producing an empty coloured string.
     * --------------------------------------------------------------------
     */
    @Test
    public void convert_childReturnsNull_shouldProduceOnlyColourCodes() {
        BoldRedCompositeConverter<String> converter = new BoldRedCompositeConverter<>();
        converter.setChildConverter(new StubStringConverter(null));
        converter.start();

        String result = converter.convert("event");

        // The result should consist solely of the start and reset codes
        String expected = ANSIConstants.BOLD + ANSIConstants.RED_FG + ANSIConstants.DEFAULT;
        assertThat(result, is(expected));
    }

    /**
     * --------------------------------------------------------------------
     *  Test 5 – {@code convert} with a {@code null} event object.
     *
     *  The colour code generation does not depend on the event, therefore
     *  the method must behave identically to the non‑null case.
     * --------------------------------------------------------------------
     */
    @Test
    public void convert_nullEvent_shouldStillWrapChildOutput() {
        BoldRedCompositeConverter<String> converter = new BoldRedCompositeConverter<>();
        converter.setChildConverter(new StubStringConverter("null-event-test"));
        converter.start();

        String result = converter.convert(null); // event is null

        assertThat(result, startsWith(ANSIConstants.BOLD + ANSIConstants.RED_FG));
        assertThat(result, containsString("null-event-test"));
        assertThat(result, endsWith(ANSIConstants.DEFAULT));
    }
}
