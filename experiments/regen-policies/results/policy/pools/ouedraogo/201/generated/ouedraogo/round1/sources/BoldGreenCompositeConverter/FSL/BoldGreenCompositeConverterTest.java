package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BoldGreenCompositeConverterTest {

    /**
     * A minimal concrete {@link Converter} that simply returns the supplied
     * event string.  It is used as the child converter for the
     * {@link BoldGreenCompositeConverter}.
     */
    private static class EchoConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return event;
        }

        @Override
        public void write(StringBuilder buf, String event) {
            buf.append(convert(event));
        }
    }

    /**
     * A {@link Converter} that deliberately returns {@code null}.  This lets
     * us verify how {@link BoldGreenCompositeConverter} behaves when the child
     * converter does not produce any output.
     */
    private static class NullConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return null;
        }

        @Override
        public void write(StringBuilder buf, String event) {
            // intentionally does nothing – leaves the buffer untouched
        }
    }

    @Test
    public void getForegroundColorCode_returnsBoldGreenSequence() {
        BoldGreenCompositeConverter<String> converter = new BoldGreenCompositeConverter<>();
        // The method is protected, but the test class resides in the same package,
        // therefore it is directly accessible.
        String code = converter.getForegroundColorCode("any-event");
        assertThat("Foreground color code must be BOLD followed by GREEN_FG",
                code, is(ANSIConstants.BOLD + ANSIConstants.GREEN_FG));
    }

    @Test
    public void convert_wrapsChildOutputInBoldGreenAndResets() {
        BoldGreenCompositeConverter<String> converter = new BoldGreenCompositeConverter<>();
        EchoConverter child = new EchoConverter();
        converter.setChildConverter(child);
        converter.start(); // start the lifecycle – required before conversion

        String input = "payload";
        String result = converter.convert(input);

        // Expected format: BOLD + GREEN_FG + original payload + RESET
        String expected = ANSIConstants.BOLD + ANSIConstants.GREEN_FG + input + ANSIConstants.DEFAULT;
        assertEquals("The converted output should be wrapped in bold‑green ANSI codes",
                expected, result);
    }

    @Test
    public void convert_returnsNullWhenChildConverterIsNull() {
        BoldGreenCompositeConverter<String> converter = new BoldGreenCompositeConverter<>();
        // Explicitly set no child converter
        converter.setChildConverter(null);
        converter.start();

        String result = converter.convert("anything");
        assertNull("When there is no child converter, convert() should return null", result);
    }

    @Test
    public void convertPropagatesNullFromChildWithoutThrowing() {
        BoldGreenCompositeConverter<String> converter = new BoldGreenCompositeConverter<>();
        NullConverter child = new NullConverter();
        converter.setChildConverter(child);
        converter.start();

        String result = converter.convert("ignored-event");
        // The implementation of ForegroundCompositeConverterBase normally returns
        // null when the child conversion yields null (it does not concatenate the
        // colour codes to a null string).
        assertNull("If the child converter returns null, the composite should also return null",
                result);
    }

    @Test
    public void toString_containsClassName() {
        BoldGreenCompositeConverter<String> converter = new BoldGreenCompositeConverter<>();
        String description = converter.toString();
        assertThat(description, containsString(BoldGreenCompositeConverter.class.getSimpleName()));
    }

    @Test
    public void transform_isCorrectlyAppliedThroughConvert() {
        // This test validates the protected transform method indirectly via convert().
        BoldGreenCompositeConverter<String> converter = new BoldGreenCompositeConverter<>();
        EchoConverter child = new EchoConverter();
        converter.setChildConverter(child);
        converter.start();

        // Use reflection to obtain the protected transform method.
        try {
            java.lang.reflect.Method transformMethod = BoldGreenCompositeConverter.class
                    .getDeclaredMethod("transform", Object.class, String.class);
            transformMethod.setAccessible(true);

            String transformed = (String) transformMethod.invoke(converter, "event", "inner");
            String expected = ANSIConstants.BOLD + ANSIConstants.GREEN_FG + "inner" + ANSIConstants.DEFAULT;
            assertEquals("Direct invocation of transform must produce the same wrapped string",
                    expected, transformed);
        } catch (Exception e) {
            fail("Reflection on transform method failed: " + e);
        }
    }

    @Test
    public void lifecycleMethodsRespectIsStartedFlag() {
        BoldGreenCompositeConverter<String> converter = new BoldGreenCompositeConverter<>();
        assertFalse("Initially the converter must not be started", converter.isStarted());

        converter.start();
        assertTrue("After start() the converter must be started", converter.isStarted());

        converter.stop();
        assertFalse("After stop() the converter must not be started", converter.isStarted());
    }

    @Test
    public void optionListHandlingDoesNotAffectColorWrapping() {
        BoldGreenCompositeConverter<String> converter = new BoldGreenCompositeConverter<>();
        EchoConverter child = new EchoConverter();
        converter.setChildConverter(child);
        // Supply a dummy option list – the colour logic should ignore it.
        converter.setOptionList(java.util.Collections.singletonList("unused-option"));
        converter.start();

        String result = converter.convert("optTest");
        String expected = ANSIConstants.BOLD + ANSIConstants.GREEN_FG + "optTest" + ANSIConstants.DEFAULT;
        assertEquals("Option list should not change the colour wrapping behaviour",
                expected, result);
    }
}
