package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class IdentityCompositeConverterTest {

    /**
     * Helper to invoke the protected {@code transform} method via reflection.
     */
    private String invokeTransform(IdentityCompositeConverter<String> converter, String event, String input) throws Exception {
        Method m = IdentityCompositeConverter.class.getDeclaredMethod("transform", Object.class, String.class);
        m.setAccessible(true);
        return (String) m.invoke(converter, event, input);
    }

    /**
     * Verify that the {@code transform} method returns the input string unchanged.
     */
    @Test
    public void testTransformReturnsInputUnchanged() throws Exception {
        IdentityCompositeConverter<String> converter = new IdentityCompositeConverter<>();

        String in = "sample text";
        String out = invokeTransform(converter, "anyEvent", in);
        assertEquals("transform should return the exact same string it receives", in, out);

        // edge case – null input
        String nullOut = invokeTransform(converter, "anyEvent", null);
        assertNull("transform should return null when the input string is null", nullOut);
    }

    /**
     * When no child converter is set, {@code convert} should fall back to {@code transform}
     * with a {@code null} input string (the default behaviour of CompositeConverter).
     * Because {@code transform} simply returns its second argument, the result must be {@code null}.
     */
    @Test
    public void testConvertWithoutChildReturnsNull() {
        IdentityCompositeConverter<String> converter = new IdentityCompositeConverter<>();
        // No child converter is set – default state.
        String result = converter.convert("event");
        assertNull("convert should return null when there is no child converter", result);
    }

    /**
     * Verify that {@code setOptionList} and {@code getFirstOption} work together.
     * The option list handling is defined in {@link DynamicConverter}.
     */
    @Test
    public void testOptionListFirstOption() {
        IdentityCompositeConverter<String> converter = new IdentityCompositeConverter<>();
        List<String> options = Collections.singletonList("firstOption");
        converter.setOptionList(options);
        assertEquals("getFirstOption should return the first element of the option list", "firstOption", converter.getFirstOption());
    }

    /**
     * Lifecycle methods: start, stop and isStarted should behave consistently.
     * Even though the concrete implementation lives in the abstract superclass,
     * we can still assert the typical contract: after start() the converter reports
     * it is started, and after stop() it reports it is not started.
     */
    @Test
    public void testLifecycleStartStop() {
        IdentityCompositeConverter<String> converter = new IdentityCompositeConverter<>();
        // Initially not started
        assertFalse("Converter should not be started before start() is called", converter.isStarted());

        // Start it
        converter.start();
        assertTrue("Converter should be started after start() is called", converter.isStarted());

        // Stop it
        converter.stop();
        assertFalse("Converter should not be started after stop() is called", converter.isStarted());
    }

    /**
     * Context handling – the converter should accept a Context object and return the same instance.
     * This tests the {@code setContext} / {@code getContext} contract from {@link ContextAware}.
     */
    @Test
    public void testContextAware() {
        IdentityCompositeConverter<String> converter = new IdentityCompositeConverter<>();
        Context mockContext = new Context() {
            // Minimal stub implementation – all methods are no‑ops or return null.
            @Override public String getName() { return "testContext"; }
            @Override public void setName(String name) {}
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
        };

        converter.setContext(mockContext);
        assertSame("getContext should return the same Context that was set", mockContext, converter.getContext());
    }

    /**
     * The {@code toString} method is inherited from {@link Object} (or possibly overridden
     * in a superclass). The test simply ensures that calling it does not throw and returns
     * a non‑null string.
     */
    @Test
    public void testToStringNotNull() {
        IdentityCompositeConverter<String> converter = new IdentityCompositeConverter<>();
        String s = converter.toString();
        assertNotNull("toString() should never return null", s);
    }

    /**
     * Edge case: passing a null event to {@code convert}. The expected behaviour
     * (according to the base class contract) is that the method safely returns null
     * rather than throwing a {@link NullPointerException}.
     */
    @Test
    public void testConvertWithNullEvent() {
        IdentityCompositeConverter<String> converter = new IdentityCompositeConverter<>();
        String result = converter.convert(null);
        assertNull("convert(null) should safely return null", result);
    }
}
