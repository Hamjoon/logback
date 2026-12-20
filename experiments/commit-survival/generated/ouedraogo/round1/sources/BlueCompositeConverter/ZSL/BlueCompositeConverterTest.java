package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.Context;
import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class BlueCompositeConverterTest {

    /**
     * Helper converter that simply returns the event string unchanged.
     */
    private static class EchoConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return event;
        }
    }

    /**
     * Retrieves a static String field from {@link ANSIConstants} via reflection.
     * If the field does not exist, the test will fail with a clear message.
     */
    private static String getAnsiConstant(String fieldName) {
        try {
            Field f = ANSIConstants.class.getDeclaredField(fieldName);
            f.setAccessible(true);
            Object value = f.get(null);
            assertTrue("ANSI constant '" + fieldName + "' should be a String", value instanceof String);
            return (String) value;
        } catch (NoSuchFieldException e) {
            fail("ANSIConstants does not contain field: " + fieldName);
            return null; // unreachable
        } catch (IllegalAccessException e) {
            fail("Unable to access ANSIConstants field: " + fieldName);
            return null; // unreachable
        }
    }

    /**
     * Invokes the protected {@code transform} method of {@link ForegroundCompositeConverterBase}
     * using reflection.
     */
    private static String invokeTransform(ForegroundCompositeConverterBase<String> converter,
                                          String event, String input) throws Exception {
        Method m = ForegroundCompositeConverterBase.class.getDeclaredMethod("transform", Object.class, String.class);
        m.setAccessible(true);
        return (String) m.invoke(converter, event, input);
    }

    @Test
    public void testGetForegroundColorCode_returnsBlueConstant() {
        BlueCompositeConverter<String> converter = new BlueCompositeConverter<>();
        String expectedBlue = getAnsiConstant("BLUE_FG");
        assertEquals("getForegroundColorCode should return BLUE_FG constant",
                expectedBlue, converter.getForegroundColorCode("any"));
    }

    @Test
    public void testTransformWrapsInputWithColorAndReset() throws Exception {
        BlueCompositeConverter<String> converter = new BlueCompositeConverter<>();
        // start the converter so that the base class treats it as started
        converter.start();

        String blue = getAnsiConstant("BLUE_FG");
        String reset = getAnsiConstant("DEFAULT_FG");

        String input = "payload";
        String transformed = invokeTransform(converter, "event", input);

        String expected = blue + input + reset;
        assertEquals("transform should wrap the input with blue code and reset code", expected, transformed);
    }

    @Test
    public void testConvertUsesChildAndColorWrapping() {
        BlueCompositeConverter<String> converter = new BlueCompositeConverter<>();
        EchoConverter child = new EchoConverter();

        // Wire the child converter
        converter.setChildConverter(child);
        converter.start(); // marks the converter as started

        String blue = getAnsiConstant("BLUE_FG");
        String reset = getAnsiConstant("DEFAULT_FG");

        String event = "myMessage";
        String result = converter.convert(event);

        String expected = blue + event + reset;
        assertEquals("convert should delegate to child and wrap result with color codes", expected, result);
    }

    @Test
    public void testLifecycleStartStop() {
        BlueCompositeConverter<String> converter = new BlueCompositeConverter<>();
        assertFalse("Initially not started", converter.isStarted());

        converter.start();
        assertTrue("After start() it should be started", converter.isStarted());

        converter.stop();
        assertFalse("After stop() it should not be started", converter.isStarted());
    }

    @Test
    public void testOptionHandling() {
        BlueCompositeConverter<String> converter = new BlueCompositeConverter<>();

        List<String> options = Collections.singletonList("opt1");
        converter.setOptionList(options);

        assertEquals("First option should be the one we set", "opt1", converter.getFirstOption());
        assertSame("Option list retrieved should be the same instance we set", options, converter.getOptionList());
    }

    @Test
    public void testToStringIncludesClassName() {
        BlueCompositeConverter<String> converter = new BlueCompositeConverter<>();
        String s = converter.toString();
        assertTrue("toString should contain class simple name", s.contains(BlueCompositeConverter.class.getSimpleName()));
    }
}
