package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.Context;
import org.junit.Test;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class CyanCompositeConverterTest {

    /**
     * Simple concrete {@link Converter} that always returns a constant string.
     */
    private static class ConstantConverter<E> extends Converter<E> {
        private final String constant;

        ConstantConverter(String constant) {
            this.constant = constant;
        }

        @Override
        public String convert(E event) {
            return constant;
        }
    }

    @Test
    public void testGetForegroundColorCode_returnsCyanConstant() {
        CyanCompositeConverter<Object> converter = new CyanCompositeConverter<>();
        // protected method – accessible because the test class is in the same package
        String code = converter.getForegroundColorCode(new Object());
        assertEquals("Foreground color code must be the cyan constant defined in ANSIConstants",
                ANSIConstants.CYAN_FG, code);
    }

    @Test
    public void testTransformWrapsInputWithCyanAndResetCodes() {
        CyanCompositeConverter<Object> converter = new CyanCompositeConverter<>();
        String payload = "payload";
        // directly invoke the protected transform method
        String transformed = converter.transform(new Object(), payload);

        // The transformed string must start with the cyan code
        assertTrue("Result should start with the cyan foreground code",
                transformed.startsWith(ANSIConstants.CYAN_FG));

        // It must contain the original payload
        assertTrue("Result should contain the original payload",
                transformed.contains(payload));

        // It should end with the default (reset) foreground code if such a constant exists
        // Logback defines DEFAULT_FG as the reset code – we verify that it is present at the end.
        assertTrue("Result should end with the default (reset) foreground code",
                transformed.endsWith(ANSIConstants.DEFAULT_FG));
    }

    @Test
    public void testConvertUsesChildConverterAndAddsColorCodes() {
        CyanCompositeConverter<Object> converter = new CyanCompositeConverter<>();
        ConstantConverter<Object> child = new ConstantConverter<>("child-output");
        converter.setChildConverter(child);

        String result = converter.convert(new Object());

        // Result must be coloured
        assertTrue("Result should start with cyan code", result.startsWith(ANSIConstants.CYAN_FG));
        assertTrue("Result should contain the child converter output", result.contains("child-output"));
        assertTrue("Result should end with the default (reset) code", result.endsWith(ANSIConstants.DEFAULT_FG));
    }

    @Test
    public void testConvertReturnsNullWhenNoChildConverter() {
        CyanCompositeConverter<Object> converter = new CyanCompositeConverter<>();
        // No child converter is set
        assertNull("convert() should return null when there is no child converter", converter.convert(new Object()));
    }

    @Test
    public void testLifecycleStartStop() {
        CyanCompositeConverter<Object> converter = new CyanCompositeConverter<>();

        assertFalse("Initially the converter must not be started", converter.isStarted());

        converter.start();
        assertTrue("After start() the converter must be started", converter.isStarted());

        converter.stop();
        assertFalse("After stop() the converter must not be started", converter.isStarted());
    }

    @Test
    public void testOptionListHandling() {
        CyanCompositeConverter<Object> converter = new CyanCompositeConverter<>();
        List<String> options = Arrays.asList("firstOption", "secondOption");
        converter.setOptionList(options);

        assertEquals("getFirstOption() must return the first element of the option list",
                "firstOption", converter.getFirstOption());

        assertSame("getOptionList() must return the same list instance that was set",
                options, converter.getOptionList());
    }

    @Test
    public void testContextAwareMethodsDelegateWithoutException() {
        CyanCompositeConverter<Object> converter = new CyanCompositeConverter<>();

        // Use a dummy Context implementation – a real Context is not required for this test.
        Context dummyContext = new Context() {
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public void setName(String name) {}
            @Override public String getName() { return "dummy"; }
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }
            @Override public void setStatusManager(ch.qos.logback.core.status.StatusManager sm) {}
            @Override public ch.qos.logback.core.status.StatusManager getStatusManager() { return null; }
            @Override public void setObject(String key, Object value) {}
            @Override public Object getObject(String key) { return null; }
            @Override public void putObject(String key, Object value) {}
            @Override public Object getObject(String key, Object defaultValue) { return defaultValue; }
        };

        // The methods are part of ContextAware; they should simply accept the call.
        converter.setContext(dummyContext);
        assertSame("getContext() should return the context that was set", dummyContext, converter.getContext());

        // The following calls are void; we just ensure they do not throw.
        converter.addInfo("info message");
        converter.addWarn("warn message");
        converter.addError("error message");
    }
}
