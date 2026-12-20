package ch.qos.logback.core.pattern.color;
import ch.qos.logback.core.spi.ContextAwareBase;


import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.spi.Context;
import ch.qos.logback.core.ContextAwareBase;
import ch.qos.logback.core.status.Status;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link CyanCompositeConverter}.
 *
 * <p>This test class covers:
 * <ul>
 *   <li>Public method signatures of the concrete class.</li>
 *   <li>Normal behaviour of {@code convert(..)} when a child converter is present.</li>
 *   <li>Edge cases such as a {@code null} child converter or {@code null} event.</li>
 *   <li>Lifecycle handling (start / stop / isStarted).</li>
 *   <li>Option‑list handling inherited from {@link ch.qos.logback.core.pattern.DynamicConverter}.</li>
 *   <li>Verification that the overridden {@code getForegroundColorCode(..)} returns the
 *       cyan ANSI constant defined in {@link ANSIConstants}.</li>
 * </ul>
 *
 * <p>Only concrete classes and APIs that appear in the supplied sources are used.
 * No mocking frameworks are employed and no subclassing of library abstract classes
 * (apart from the tiny test‑only {@code DummyConverter}) is performed.
 */
public class CyanCompositeConverterTest {

    private static final String CHILD_OUTPUT = "child-output";

    /**
     * Minimal concrete {@link Converter} used as the child of the composite.
     * It simply returns a constant string regardless of the event.
     */
    private static class DummyConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return CHILD_OUTPUT;
        }
    }

    private CyanCompositeConverter<Object> cyanConverter;
    private DummyConverter dummyChild;

    @Before
    public void setUp() {
        cyanConverter = new CyanCompositeConverter<>();
        dummyChild = new DummyConverter();
        cyanConverter.setChildConverter(dummyChild);
    }

    /**
     * Verify that the overridden {@code getForegroundColorCode(..)} returns the
     * cyan ANSI foreground constant.
     */
    @Test
    public void testGetForegroundColorCodeReturnsCyanConstant() {
        // The method is protected; we invoke it via reflection.
        String colorCode = invokeGetForegroundColorCode(cyanConverter, new Object());
        assertEquals("Foreground color code must be the cyan constant",
                ANSIConstants.CYAN_FG, colorCode);
    }

    /**
     * Normal behaviour: {@code convert(..)} should wrap the child converter's output
     * with the cyan foreground code and the default reset code.
     */
    @Test
    public void testConvertWrapsChildOutputWithCyanCodes() {
        String result = cyanConverter.convert(new Object());

        // Expected format: CYAN_FG + child output + DEFAULT_FG
        String expected = ANSIConstants.CYAN_FG + CHILD_OUTPUT + ANSIConstants.DEFAULT_FG;
        assertEquals("Converted string must be wrapped with cyan ANSI codes", expected, result);
    }

    /**
     * Edge case: when the child converter is {@code null} the composite should
     * return {@code null} rather than throwing an exception.
     */
    @Test
    public void testConvertWithNullChildReturnsNull() {
        cyanConverter.setChildConverter(null);
        String result = cyanConverter.convert(new Object());
        assertNull("Result must be null when child converter is not set", result);
    }

    /**
     * Edge case: when the event supplied to {@code convert(..)} is {@code null}
     * the composite should still produce a coloured string (the child converter
     * receives {@code null} as its event).
     */
    @Test
    public void testConvertWithNullEvent() {
        String result = cyanConverter.convert(null);
        String expected = ANSIConstants.CYAN_FG + CHILD_OUTPUT + ANSIConstants.DEFAULT_FG;
        assertEquals("Converter must handle null event gracefully", expected, result);
    }

    /**
     * Lifecycle handling: after {@code start()} the converter reports {@code isStarted()}
     * as {@code true}; after {@code stop()} it reports {@code false}.
     */
    @Test
    public void testLifecycleStartStop() {
        cyanConverter.start();
        assertTrue("Converter should be started after start()", cyanConverter.isStarted());

        cyanConverter.stop();
        assertFalse("Converter should not be started after stop()", cyanConverter.isStarted());
    }

    /**
     * Verify that option handling works as defined in {@link DynamicConverter}.
     * When a list with at least one element is supplied, {@code getFirstOption()}
     * must return that element.
     */
    @Test
    public void testOptionListFirstOption() {
        List<String> options = Collections.singletonList("firstOption");
        cyanConverter.setOptionList(options);
        assertEquals("First option must be returned correctly", "firstOption", cyanConverter.getFirstOption());
    }

    /**
     * Verify that {@code toString()} does not return {@code null} and contains the
     * class name – a simple sanity check for the inherited implementation.
     */
    @Test
    public void testToStringNotNullAndContainsClassName() {
        String s = cyanConverter.toString();
        assertNotNull("toString() must not return null", s);
        assertTrue("toString() should contain class name", s.contains(CyanCompositeConverter.class.getSimpleName()));
    }

    // -----------------------------------------------------------------------
    // Helper method to invoke the protected getForegroundColorCode via reflection
    // -----------------------------------------------------------------------
    private static String invokeGetForegroundColorCode(CyanCompositeConverter<Object> converter, Object event) {
        try {
            java.lang.reflect.Method m = ForegroundCompositeConverterBase.class
                    .getDeclaredMethod("getForegroundColorCode", Object.class);
            m.setAccessible(true);
            return (String) m.invoke(converter, event);
        } catch (Exception e) {
            throw new RuntimeException("Reflection failed while invoking getForegroundColorCode", e);
        }
    }
}
