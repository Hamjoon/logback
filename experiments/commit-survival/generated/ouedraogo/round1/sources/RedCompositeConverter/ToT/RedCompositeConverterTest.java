package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.Context;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class RedCompositeConverterTest {

    /**
     * Helper method to obtain the value of {@code ANSIConstants.RED_FG} via reflection.
     */
    private static String getRedAnsiCode() throws Exception {
        Class<?> ansiClass = Class.forName("ch.qos.logback.core.pattern.color.ANSIConstants");
        Field redField = ansiClass.getField("RED_FG");
        return (String) redField.get(null);
    }

    /**
     * A minimal concrete {@link Converter} that simply returns a predefined string.
     */
    private static class DummyConverter extends Converter<Object> {
        private final String payload;

        DummyConverter(String payload) {
            this.payload = payload;
        }

        @Override
        public String convert(Object event) {
            return payload;
        }
    }

    @Test
    public void testGetForegroundColorCode_returnsRedConstant() throws Exception {
        RedCompositeConverter<Object> converter = new RedCompositeConverter<>();
        // The method is protected in the base class, so we invoke it via reflection.
        java.lang.reflect.Method method = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);
        String result = (String) method.invoke(converter, new Object());

        String expected = getRedAnsiCode();
        assertNotNull("RED ANSI code must not be null", expected);
        assertEquals("Foreground color code must match ANSIConstants.RED_FG", expected, result);
    }

    @Test
    public void testConvert_wrapsChildOutputWithRedAnsiCode() throws Exception {
        RedCompositeConverter<Object> redConverter = new RedCompositeConverter<>();
        DummyConverter child = new DummyConverter("hello-world");
        redConverter.setChildConverter(child);

        String output = redConverter.convert(new Object());

        String redCode = getRedAnsiCode();
        assertNotNull("Output should not be null", output);
        assertTrue("Output should start with the red ANSI code", output.startsWith(redCode));
        assertTrue("Output should contain the child converter's payload", output.contains("hello-world"));
    }

    @Test
    public void testConvert_withoutChild_returnsNull() {
        RedCompositeConverter<Object> redConverter = new RedCompositeConverter<>();
        // No child is set
        String result = redConverter.convert(new Object());
        assertNull("When no child converter is set, convert() should return null", result);
    }

    @Test
    public void testLifecycle_startAndStop() {
        RedCompositeConverter<Object> converter = new RedCompositeConverter<>();
        assertFalse("Initially the converter must not be started", converter.isStarted());

        converter.start();
        assertTrue("After start() the converter must be started", converter.isStarted());

        converter.stop();
        assertFalse("After stop() the converter must not be started", converter.isStarted());
    }

    @Test
    public void testOptionList_handling() {
        RedCompositeConverter<Object> converter = new RedCompositeConverter<>();
        List<String> options = Arrays.asList("firstOption", "secondOption");
        converter.setOptionList(options);

        assertEquals("First option should be returned correctly", "firstOption", converter.getFirstOption());
        assertEquals("Option list size should be preserved", 2, converter.getOptionList().size());
    }

    @Test
    public void testContextAware_setAndGetContext() {
        RedCompositeConverter<Object> converter = new RedCompositeConverter<>();
        Context dummyContext = new Context() {
            // Minimal stub implementation – all methods are no‑ops.
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public Context getContext() { return this; }
            @Override public void setContext(Context context) {}
        };

        converter.setContext(dummyContext);
        assertSame("Context retrieved must be the same instance that was set", dummyContext, converter.getContext());
    }

    @Test
    public void testToString_isNonNullAndContainsClassName() {
        RedCompositeConverter<Object> converter = new RedCompositeConverter<>();
        String description = converter.toString();
        assertNotNull("toString() must not return null", description);
        assertTrue("toString() should contain the simple class name",
                description.contains(RedCompositeConverter.class.getSimpleName()));
    }
}
