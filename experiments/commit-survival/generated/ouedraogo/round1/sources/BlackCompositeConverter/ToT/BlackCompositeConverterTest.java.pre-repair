package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.color.BlackCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class BlackCompositeConverterTest {

    /**
     * Helper that invokes the protected {@code getForegroundColorCode} method
     * via reflection. The method is defined in {@link ForegroundCompositeConverterBase}
     * and overridden in {@link BlackCompositeConverter}.
     *
     * @param converter the converter instance
     * @param event     the event argument (may be {@code null})
     * @return the colour code returned by the method
     * @throws Exception if reflection fails
     */
    private String invokeGetForegroundColorCode(BlackCompositeConverter<?> converter, Object event) throws Exception {
        Method method = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);
        return (String) method.invoke(converter, event);
    }

    @Test
    public void testGetForegroundColorCodeReturnsBlackConstant() throws Exception {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();

        // The method should return the constant defined in ANSIConstants
        String colourCode = invokeGetForegroundColorCode(converter, null);
        assertEquals("The colour code should be the black foreground constant",
                ANSIConstants.BLACK_FG, colourCode);
    }

    @Test
    public void testGetForegroundColorCodeIgnoresEvent() throws Exception {
        BlackCompositeConverter<String> converter = new BlackCompositeConverter<>();

        // Pass a non‑null event; the implementation does not use the event,
        // it must still return the same constant.
        String colourCode = invokeGetForegroundColorCode(converter, "any event");
        assertEquals("Even with a non‑null event the colour code must be constant",
                ANSIConstants.BLACK_FG, colourCode);
    }

    @Test
    public void testIsSubclassOfForegroundCompositeConverterBase() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();
        assertTrue("BlackCompositeConverter must extend ForegroundCompositeConverterBase",
                converter instanceof ForegroundCompositeConverterBase);
    }

    @Test
    public void testLifecycleStartStop() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();

        // Initially the converter is not started
        assertFalse("Converter should not be started before start() is called", converter.isStarted());

        // After start() it must report as started
        converter.start();
        assertTrue("Converter should be started after start() is called", converter.isStarted());

        // After stop() it must report as not started
        converter.stop();
        assertFalse("Converter should not be started after stop() is called", converter.isStarted());
    }

    @Test
    public void testContextAwareDefaults() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();

        // By default no context is associated
        assertNull("Context should be null before it is set", converter.getContext());

        // Setting a dummy context should be reflected back
        Context dummyContext = new Context() {
            // Minimal stub implementation – only the methods required by the interface
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public String getName() { return "dummy"; }
            @Override public void setName(String name) {}
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }
        };

        converter.setContext(dummyContext);
        assertSame("The context set must be returned by getContext()", dummyContext, converter.getContext());
    }

    @Test
    public void testOptionListBehaviour() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();

        // No options set initially – getFirstOption should return null
        assertNull("First option should be null when no options are supplied", converter.getFirstOption());

        // Set a single option and verify retrieval
        java.util.List<String> options = java.util.Collections.singletonList("myOption");
        converter.setOptionList(options);
        assertEquals("First option should match the supplied value", "myOption", converter.getFirstOption());

        // Verify that the internal list is the same reference (defensive copy is not guaranteed)
        assertSame("Option list returned by getOptionList should be the same instance set",
                options, converter.getOptionList());
    }

    @Test
    public void testToStringInheritance() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();

        // The default implementation of toString() in CompositeConverter returns a
        // string that contains the class name; we just verify that it does not throw
        // and contains the simple class name.
        String description = converter.toString();
        assertNotNull("toString() must not return null", description);
        assertThat("toString() should contain the simple class name",
                description, org.hamcrest.Matchers.containsString(BlackCompositeConverter.class.getSimpleName()));
    }
}
