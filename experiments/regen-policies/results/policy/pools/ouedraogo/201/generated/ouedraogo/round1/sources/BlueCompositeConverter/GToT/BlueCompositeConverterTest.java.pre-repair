package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import org.junit.Before;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Comprehensive JUnit‑4 test suite for {@link BlueCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API inherited from {@code CompositeConverter} and {@code DynamicConverter}</li>
 *   <li>Behaviour of the protected {@code getForegroundColorCode} implementation</li>
 *   <li>Typical usage (child converter present) and edge‑cases (null child, null event, empty option list)</li>
 *   <li>Lifecycle handling (start / stop)</li>
 *   <li>Context handling</li>
 * </ul>
 *
 * No external mocking is used for the class under test – a tiny concrete
 * {@code Converter<String>} implementation is provided for the child converter.
 */
public class BlueCompositeConverterTest {

    /** Simple child converter that returns a fixed string. */
    private static class FixedStringConverter extends ch.qos.logback.core.pattern.Converter<String> {
        private final String payload;
        FixedStringConverter(String payload) { this.payload = payload; }
        @Override
        public String convert(String event) { return payload; }
    }

    private BlueCompositeConverter<String> converter;

    @Before
    public void setUp() {
        converter = new BlueCompositeConverter<>();
    }

    /** -----------------------------------------------------------------
     *  1.  Public API – lifecycle methods
     * ----------------------------------------------------------------- */
    @Test
    public void start_and_stop_change_isStarted_flag() {
        assertFalse("Initially not started", converter.isStarted());

        converter.start();
        assertTrue("After start() should be started", converter.isStarted());

        converter.stop();
        assertFalse("After stop() should not be started", converter.isStarted());
    }

    /** -----------------------------------------------------------------
     *  2.  Public API – option handling
     * ----------------------------------------------------------------- */
    @Test
    public void optionList_and_firstOption_behave_as_documented() {
        List<String> opts = new ArrayList<>();
        opts.add("first");
        opts.add("second");
        converter.setOptionList(opts);

        assertThat("getOptionList returns same list", converter.getOptionList(), is(sameInstance(opts)));
        assertEquals("getFirstOption returns first element", "first", converter.getFirstOption());
    }

    @Test
    public void firstOption_is_null_when_optionList_is_empty_or_null() {
        // empty list
        converter.setOptionList(Collections.emptyList());
        assertNull("First option should be null for empty list", converter.getFirstOption());

        // null list
        converter.setOptionList(null);
        assertNull("First option should be null for null list", converter.getFirstOption());
    }

    /** -----------------------------------------------------------------
     *  3.  Public API – context handling
     * ----------------------------------------------------------------- */
    @Test
    public void set_and_get_context_work_with_mock() {
        Context mockContext = Mockito.mock(Context.class);
        converter.setContext(mockContext);
        assertSame("Context retrieved should be the one set", mockContext, converter.getContext());
    }

    /** -----------------------------------------------------------------
     *  4.  Protected method – getForegroundColorCode()
     * ----------------------------------------------------------------- */
    @Test
    public void getForegroundColorCode_returns_BLUE_constant() throws Exception {
        // The method is protected; use reflection to invoke it.
        java.lang.reflect.Method method = BlueCompositeConverter.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);
        String result = (String) method.invoke(converter, (Object) null);
        assertEquals("Foreground colour code must be BLUE_FG",
                ANSIConstants.BLUE_FG, result);
    }

    /** -----------------------------------------------------------------
     *  5.  convert() – typical usage (child converter present)
     * ----------------------------------------------------------------- */
    @Test
    public void convert_wraps_child_output_with_blue_ansi_codes() {
        // Arrange
        String childOutput = "payload";
        FixedStringConverter child = new FixedStringConverter(childOutput);
        converter.setChildConverter(child);
        converter.start(); // required before conversion

        // Act
        String result = converter.convert("anyEvent");

        // Expected format: BLUE_FG + childOutput + DEFAULT_FG
        String expected = ANSIConstants.BLUE_FG + childOutput + ANSIConstants.DEFAULT_FG;
        assertEquals("convert() should colour the child output", expected, result);
    }

    /** -----------------------------------------------------------------
     *  6.  convert() – edge cases
     * ----------------------------------------------------------------- */
    @Test
    public void convert_returns_null_when_no_child_is_set() {
        converter.start();
        assertNull("convert() should return null when child converter is absent",
                converter.convert("event"));
    }

    @Test
    public void convert_handles_null_event_gracefully() {
        // Child that ignores the event and returns a constant string.
        FixedStringConverter child = new FixedStringConverter("static");
        converter.setChildConverter(child);
        converter.start();

        // Pass null as the event.
        String result = converter.convert(null);

        String expected = ANSIConstants.BLUE_FG + "static" + ANSIConstants.DEFAULT_FG;
        assertEquals("convert() must not throw on null event", expected, result);
    }

    @Test
    public void convert_propagates_null_from_child_converter() {
        // Child that deliberately returns null.
        FixedStringConverter child = new FixedStringConverter(null);
        converter.setChildConverter(child);
        converter.start();

        String result = converter.convert("event");
        // According to CompositeConverterBase contract, a null child result
        // leads to a null overall result (no colour codes added).
        assertNull("When child returns null, convert() should return null", result);
    }

    /** -----------------------------------------------------------------
     *  7.  toString() – sanity check (inherits from CompositeConverter)
     * ----------------------------------------------------------------- */
    @Test
    public void toString_contains_class_name() {
        String s = converter.toString();
        assertThat(s, containsString(BlueCompositeConverter.class.getSimpleName()));
    }
}
