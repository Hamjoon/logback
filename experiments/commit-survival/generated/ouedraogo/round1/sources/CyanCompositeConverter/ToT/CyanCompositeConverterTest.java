package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CyanCompositeConverterTest {

    /**
     * Helper method to create a fresh instance of the class under test.
     */
    private CyanCompositeConverter<Object> newConverter() {
        return new CyanCompositeConverter<>();
    }

    /**
     * The contract of {@link CyanCompositeConverter#getForegroundColorCode(Object)}
     * is to return the constant defined in {@link ANSIConstants#CYAN_FG}.
     * The method is protected, therefore we invoke it via reflection.
     */
    @Test
    public void testGetForegroundColorCodeReturnsCyanConstant() throws Exception {
        CyanCompositeConverter<Object> converter = newConverter();

        // Use reflection to make the protected method accessible
        java.lang.reflect.Method method =
                CyanCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);

        // Pass a null event – the implementation does not use the argument
        String result = (String) method.invoke(converter, (Object) null);

        assertThat("Foreground color code must be the cyan ANSI constant",
                result, is(equalTo(ANSIConstants.CYAN_FG)));
    }

    /**
     * Verify that the lifecycle methods delegated from {@link DynamicConverter}
     * behave as expected for a freshly created converter.
     */
    @Test
    public void testLifecycleStartStop() {
        CyanCompositeConverter<Object> converter = newConverter();

        // Initially the converter is not started
        assertFalse("Converter should not be started before start()", converter.isStarted());

        // Start it and verify the state
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // Stop it and verify the state again
        converter.stop();
        assertFalse("Converter should not be started after stop()", converter.isStarted());
    }

    /**
     * The option handling methods are defined in {@link DynamicConverter}.
     * When no options are supplied, {@code getFirstOption()} must return {@code null},
     * and {@code getOptionList()} must return an empty list.
     */
    @Test
    public void testOptionHandlingWhenNoOptionsProvided() {
        CyanCompositeConverter<Object> converter = newConverter();

        // No option list has been set yet
        assertNull("First option should be null when none are set", converter.getFirstOption());
        assertThat("Option list should be empty when none are set",
                converter.getOptionList(), is(empty()));

        // Set an explicit empty list and verify the behaviour again
        converter.setOptionList(Collections.emptyList());
        assertNull("First option should still be null after setting an empty list",
                converter.getFirstOption());
        assertThat("Option list should be exactly the empty list we set",
                converter.getOptionList(), is(empty()));
    }

    /**
     * When a non‑empty option list is supplied, {@code getFirstOption()} must
     * return the first element of that list.
     */
    @Test
    public void testOptionHandlingWithValues() {
        CyanCompositeConverter<Object> converter = newConverter();

        List<String> opts = new ArrayList<>();
        opts.add("first");
        opts.add("second");
        converter.setOptionList(opts);

        assertThat("First option must be the first element of the list",
                converter.getFirstOption(), is(equalTo("first")));
        assertThat("Option list must be the same instance we supplied",
                converter.getOptionList(), is(sameInstance(opts)));
    }

    /**
     * The {@code convert} method is defined in {@link CompositeConverter}.
     * With no child converter attached, the default implementation should
     * simply return {@code null} (or an empty string depending on the library
     * version). The important aspect for this test is that **no exception**
     * is thrown.
     */
    @Test
    public void testConvertWithoutChildDoesNotThrow() {
        CyanCompositeConverter<Object> converter = newConverter();

        // No child converter is set – this should be a safe no‑op
        try {
            String result = converter.convert(new Object());
            // The exact return value is implementation dependent; we only assert that it is null or empty
            assertTrue("Result should be null or empty when no child is present",
                    result == null || result.isEmpty());
        } catch (Throwable t) {
            fail("convert() threw an unexpected exception when no child converter was set: " + t);
        }
    }

    /**
     * Verify that {@code toString()} never returns {@code null} and contains the class name.
     */
    @Test
    public void testToStringContainsClassName() {
        CyanCompositeConverter<Object> converter = newConverter();

        String s = converter.toString();
        assertNotNull("toString() must never return null", s);
        assertThat("toString() should contain the simple class name",
                s, containsString(CyanCompositeConverter.class.getSimpleName()));
    }

    /**
     * The converter implements {@link ContextAware}. Setting and retrieving a
     * {@link Context} should work without side effects.
     */
    @Test
    public void testContextAwareSetGet() {
        CyanCompositeConverter<Object> converter = newConverter();

        // Use a minimal stub for Context – we can safely use a mock because Context is
        // an interface from the library, and the problem statement permits using Mockito.
        Context mockContext = Mockito.mock(Context.class);
        converter.setContext(mockContext);

        assertSame("The context retrieved must be the same instance that was set",
                mockContext, converter.getContext());
    }

    /**
     * Adding a {@link Status} via {@code addStatus} must not throw an exception.
     * The concrete implementation stores the status internally; we only verify that the call succeeds.
     */
    @Test
    public void testAddStatusDoesNotThrow() {
        CyanCompositeConverter<Object> converter = newConverter();

        // Create a simple stub Status – again we can use a mock because Status is an interface.
        Status mockStatus = Mockito.mock(Status.class);
        try {
            converter.addStatus(mockStatus);
        } catch (Throwable t) {
            fail("addStatus threw an unexpected exception: " + t);
        }
    }
}
