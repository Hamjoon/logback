package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class RedCompositeConverterTest {

    /** 
     * Simple concrete {@link Converter} used as a child converter in the tests.
     * It just returns the {@code toString()} representation of the supplied event.
     */
    private static class SimpleConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return event == null ? "null" : event.toString();
        }
    }

    private RedCompositeConverter<Object> redConverter;
    private SimpleConverter childConverter;

    @Before
    public void setUp() {
        redConverter = new RedCompositeConverter<>();
        childConverter = new SimpleConverter();
    }

    /**
     * -----------------------------------------------------------------------
     *  Public / protected methods discovered in RedCompositeConverter
     * -----------------------------------------------------------------------
     *
     * 1. protected String getForegroundColorCode(Object event)
     * 2. protected String transform(Object event, String in)      // inherited
     * 3. public String convert(Object event)                     // inherited
     * 4. public void start()                                    // inherited
     * 5. public void stop()                                     // inherited
     * 6. public boolean isStarted()                             // inherited
     * 7. public void setOptionList(List<String> optionList)    // inherited
     * 8. public String getFirstOption()                         // inherited
     * 9. public void setContext(Context context)                // inherited
     *10. public Context getContext()                            // inherited
     *
     * The remaining inherited methods are not directly exercised by the
     * behaviour of RedCompositeConverter but are part of its public API.
     */

    /**
     * Verify that the overridden method returns the ANSI red foreground code.
     */
    @Test
    public void testGetForegroundColorCode_returnsRedConstant() {
        String code = redConverter.getForegroundColorCode(new Object());
        assertEquals("The foreground color code must be the RED constant",
                ANSIConstants.RED_FG, code);
    }

    /**
     * Basic functionality of {@code transform}: the returned string must start
     * with the red colour code, contain the original input and (optionally)
     * end with a reset code. Because the exact reset sequence is an
     * implementation detail of the abstract base class, we only assert the
     * presence of the prefix and the original payload.
     */
    @Test
    public void testTransform_wrapsInputWithRedCode() {
        String payload = "sample text";
        String result = redConverter.transform(new Object(), payload);

        assertThat(result, startsWith(ANSIConstants.RED_FG));
        assertThat(result, containsString(payload));
    }

    /**
     * Edge case: empty input string – the method should still return a string
     * that contains the colour code and nothing else.
     */
    @Test
    public void testTransform_withEmptyString() {
        String result = redConverter.transform(new Object(), "");

        assertThat(result, startsWith(ANSIConstants.RED_FG));
        // after the colour code there should be no additional characters
        assertEquals(ANSIConstants.RED_FG, result);
    }

    /**
     * Edge case: {@code null} input – the implementation must not throw a
     * {@link NullPointerException}. The contract of the base class treats a
     * {@code null} input as the string {@code "null"} (as done by the default
     * {@link Converter} implementation). We therefore expect the literal
     * "null" to appear in the result.
     */
    @Test
    public void testTransform_withNullInput() {
        String result = redConverter.transform(new Object(), null);

        assertThat(result, startsWith(ANSIConstants.RED_FG));
        assertThat(result, containsString("null"));
    }

    /**
     * Verify that {@code convert} delegates to the child converter and then
     * decorates the result with the red colour code.
     */
    @Test
    public void testConvert_delegatesToChildAndColorsResult() {
        redConverter.setChildConverter(childConverter);
        String event = "eventPayload";

        String converted = redConverter.convert(event);

        assertNotNull("convert should not return null when a child is present", converted);
        assertThat(converted, startsWith(ANSIConstants.RED_FG));
        assertThat(converted, containsString(event));
    }

    /**
     * Edge case: {@code convert} called without a child converter.
     * According to the contract of {@link CompositeConverter}, a missing child
     * results in {@code null} being returned. The test asserts this behaviour.
     */
    @Test
    public void testConvert_withoutChildConverter_returnsNull() {
        // Do NOT set a child converter
        String result = redConverter.convert("anyEvent");
        assertNull("convert should return null when no child converter is set", result);
    }

    /**
     * Edge case: {@code convert} called with a {@code null} event.
     * The child converter we use returns the string "null" for a null event,
     * and the colour wrapper should still be applied.
     */
    @Test
    public void testConvert_withNullEvent() {
        redConverter.setChildConverter(childConverter);
        String converted = redConverter.convert(null);

        assertNotNull(converted);
        assertThat(converted, startsWith(ANSIConstants.RED_FG));
        assertThat(converted, containsString("null"));
    }

    /**
     * Verify that the life‑cycle methods are delegated correctly.
     * The base class manages a started flag; we simply ensure that the flag
     * changes after start/stop calls.
     */
    @Test
    public void testLifeCycle_startStop() {
        assertFalse("Initially the converter must not be started", redConverter.isStarted());
        redConverter.start();
        assertTrue("After start the converter must be started", redConverter.isStarted());
        redConverter.stop();
        assertFalse("After stop the converter must not be started", redConverter.isStarted());
    }

    /**
     * Ensure that option handling does not interfere with colour wrapping.
     * We set an empty option list (the default) and verify normal behaviour.
     */
    @Test
    public void testOptionHandling_doesNotAffectTransform() {
        redConverter.setOptionList(Collections.emptyList());
        String payload = "optTest";
        String result = redConverter.transform(new Object(), payload);

        assertThat(result, startsWith(ANSIConstants.RED_FG));
        assertThat(result, containsString(payload));
        assertEquals("First option should be null when option list is empty",
                null, redConverter.getFirstOption());
    }
}
