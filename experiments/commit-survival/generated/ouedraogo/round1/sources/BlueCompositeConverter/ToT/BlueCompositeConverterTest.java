package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import java.lang.reflect.Method;
import java.util.Collections;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BlueCompositeConverterTest {

    /**
     * Helper method to invoke the protected {@code getForegroundColorCode}
     * on a {@link BlueCompositeConverter} instance via reflection.
     */
    private String invokeGetForegroundColorCode(BlueCompositeConverter<String> converter, String event) throws Exception {
        Method method = BlueCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);
        return (String) method.invoke(converter, event);
    }

    /**
     * Helper method to invoke the protected {@code transform}
     * on a {@link BlueCompositeConverter} instance via reflection.
     */
    private String invokeTransform(BlueCompositeConverter<String> converter, String event, String input) throws Exception {
        Method method = BlueCompositeConverter.class.getDeclaredMethod("transform", Object.class, String.class);
        method.setAccessible(true);
        return (String) method.invoke(converter, event, input);
    }

    /**
     * A very small concrete {@link Converter} implementation that simply
     * returns a pre‑defined string (or {@code null}) when {@code convert}
     * is called.
     */
    private static class SimpleStringConverter implements Converter<String> {
        private final String result;

        SimpleStringConverter(String result) {
            this.result = result;
        }

        @Override
        public String convert(String event) {
            return result;
        }
    }

    /*** 1. Verify that the overridden method returns the BLUE ANSI code ***/
    @Test
    public void getForegroundColorCode_returnsBlueConstant() throws Exception {
        BlueCompositeConverter<String> converter = new BlueCompositeConverter<>();
        String code = invokeGetForegroundColorCode(converter, "any-event");
        assertThat("The foreground color code must be the BLUE constant",
                code, is(ANSIConstants.BLUE_FG));
    }

    /*** 2. Verify that {@code transform} wraps the supplied text with the
     *     correct ANSI start and reset codes. ***/
    @Test
    public void transform_wrapsInputWithAnsiCodes() throws Exception {
        BlueCompositeConverter<String> converter = new BlueCompositeConverter<>();
        String payload = "payload-text";
        String transformed = invokeTransform(converter, "event", payload);

        // Expected format: BLUE_FG + payload + DEFAULT_FG
        String expected = ANSIConstants.BLUE_FG + payload + ANSIConstants.DEFAULT_FG;
        assertEquals("Transform should prepend BLUE_FG and append DEFAULT_FG", expected, transformed);
    }

    /*** 3. Verify that {@code convert} delegates to the child converter,
     *     then applies the colour wrapping. ***/
    @Test
    public void convert_delegatesToChildAndAppliesColour() {
        BlueCompositeConverter<String> converter = new BlueCompositeConverter<>();

        // child converter that returns a known string
        Converter<String> child = new SimpleStringConverter("child-output");
        converter.setChildConverter(child);
        converter.start(); // Lifecycle start – required before convert

        String result = converter.convert("event");
        String expected = ANSIConstants.BLUE_FG + "child-output" + ANSIConstants.DEFAULT_FG;
        assertEquals("convert() should wrap child's output with BLUE ANSI codes", expected, result);
    }

    /*** 4. When no child converter is set, {@code convert} should return {@code null}. ***/
    @Test
    public void convert_withoutChild_returnsNull() {
        BlueCompositeConverter<String> converter = new BlueCompositeConverter<>();
        converter.start();

        assertNull("convert() must return null when no child converter is present",
                converter.convert("event"));
    }

    /*** 5. When the child converter returns {@code null}, the overall result should also be {@code null}. ***/
    @Test
    public void convert_childReturnsNull_returnsNull() {
        BlueCompositeConverter<String> converter = new BlueCompositeConverter<>();

        // child converter that deliberately returns null
        Converter<String> child = new SimpleStringConverter(null);
        converter.setChildConverter(child);
        converter.start();

        assertNull("convert() must return null when child converter returns null",
                converter.convert("event"));
    }

    /*** 6. Ensure that the converter correctly handles a {@code null} event object. ***/
    @Test
    public void convert_nullEventHandledGracefully() {
        BlueCompositeConverter<String> converter = new BlueCompositeConverter<>();

        // child converter that ignores the event and returns a constant
        Converter<String> child = new SimpleStringConverter("constant");
        converter.setChildConverter(child);
        converter.start();

        // Passing null as the event should not cause NPE; colour wrapping is still applied.
        String result = converter.convert(null);
        String expected = ANSIConstants.BLUE_FG + "constant" + ANSIConstants.DEFAULT_FG;
        assertEquals("convert(null) should still wrap the child's output", expected, result);
    }

    /*** 7. Verify that lifecycle methods behave as expected (isStarted). ***/
    @Test
    public void lifecycle_startStop_isStartedReflectsState() {
        BlueCompositeConverter<String> converter = new BlueCompositeConverter<>();
        assertFalse("Initially the converter must not be started", converter.isStarted());

        converter.start();
        assertTrue("After start() the converter must be started", converter.isStarted());

        converter.stop();
        assertFalse("After stop() the converter must not be started", converter.isStarted());
    }

    /*** 8. Test that option handling (inherited from DynamicConverter) does not interfere with colour logic. ***/
    @Test
    public void optionHandling_doesNotAffectColourWrapping() {
        BlueCompositeConverter<String> converter = new BlueCompositeConverter<>();
        converter.setOptionList(Collections.singletonList("unused-option"));
        converter.start();

        // Child converter returning a simple string
        converter.setChildConverter(new SimpleStringConverter("opt"));
        String result = converter.convert("event");
        String expected = ANSIConstants.BLUE_FG + "opt" + ANSIConstants.DEFAULT_FG;
        assertEquals("Options should not change colour wrapping", expected, result);
    }
}
