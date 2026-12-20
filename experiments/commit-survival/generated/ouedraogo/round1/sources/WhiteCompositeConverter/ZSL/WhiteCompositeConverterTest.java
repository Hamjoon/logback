package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.WhiteCompositeConverter;
import ch.qos.logback.core.pattern.color.ForegroundCompositeConverterBase;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Unit tests for {@link WhiteCompositeConverter}.
 *
 * The tests verify:
 * <ul>
 *   <li>that the foreground colour code returned by {@code getForegroundColorCode}
 *       is the constant defined for white in {@link ANSIConstants}.</li>
 *   <li>that the {@code transform} implementation (inherited from
 *       {@link ForegroundCompositeConverterBase}) correctly wraps the output of
 *       the child converter with the white colour escape sequence and the reset
 *       sequence.</li>
 *   <li>that a {@code null} child conversion result propagates as {@code null}
 *       from {@code convert}.</li>
 * </ul>
 */
public class WhiteCompositeConverterTest {

    /**
     * Helper method to create a WhiteCompositeConverter instance with a simple
     * child converter that returns the supplied string.
     */
    private WhiteCompositeConverter<Object> createConverterWithChild(final String childOutput) {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<Object>();
        // Simple child converter that returns a fixed string (may be null)
        Converter<Object> child = new Converter<Object>() {
            @Override
            public String convert(Object event) {
                return childOutput;
            }
        };
        converter.setChildConverter(child);
        // No need to start the converter for these pure‑logic tests
        return converter;
    }

    /**
     * Exposes the protected {@code getForegroundColorCode} method via reflection.
     */
    private String invokeGetForegroundColorCode(WhiteCompositeConverter<Object> converter, Object event) throws Exception {
        Method m = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        m.setAccessible(true);
        return (String) m.invoke(converter, event);
    }

    @Test
    public void testGetForegroundColorCode_ReturnsWhiteConstant() throws Exception {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<Object>();
        String code = invokeGetForegroundColorCode(converter, new Object());
        assertEquals("Foreground colour code should be the WHITE constant",
                ANSIConstants.WHITE_FG, code);
    }

    @Test
    public void testConvert_WrapsChildOutputWithWhiteAndReset() {
        final String childMessage = "Hello‑World";
        WhiteCompositeConverter<Object> converter = createConverterWithChild(childMessage);

        // The event object is irrelevant for this converter – it never uses it.
        Object dummyEvent = new Object();

        String result = converter.convert(dummyEvent);
        // Expected format: WHITE_FG + childMessage + ANSI_RESET
        String expected = ANSIConstants.WHITE_FG + childMessage + ANSIConstants.ANSI_RESET;

        assertEquals("Converted string should be wrapped with white colour code and reset",
                expected, result);
    }

    @Test
    public void testConvert_ChildReturnsNull_PropagatesNull() {
        WhiteCompositeConverter<Object> converter = createConverterWithChild(null);
        Object dummyEvent = new Object();

        String result = converter.convert(dummyEvent);
        assertNull("When the child converter returns null, convert() should return null", result);
    }

    @Test
    public void testConvert_WithoutChildConverter_ReturnsNull() {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<Object>();
        // No child converter set – the base implementation should handle this safely.
        Object dummyEvent = new Object();

        String result = converter.convert(dummyEvent);
        assertNull("If no child converter is set, convert() should return null", result);
    }

    @Test
    public void testToString_IncludesClassName() {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<Object>();
        String s = converter.toString();
        // The default toString implementation in CompositeConverter usually returns the class name.
        // We assert that the returned string contains the simple class name.
        assertThat("toString() should contain the simple class name",
                s, Matchers.containsString(WhiteCompositeConverter.class.getSimpleName()));
    }

    @Test
    public void testLifecycle_IsStartedInitiallyFalse() {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<Object>();
        assertFalse("Converter should not be started before explicit start()", converter.isStarted());
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());
        converter.stop();
        assertFalse("Converter should not be started after stop()", converter.isStarted());
    }

    @Test
    public void testContextAware_SetAndGetContext() {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<Object>();
        Context dummyContext = new Context() {
            // Minimal stub implementation – all methods are no‑ops for the test.
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public String getName() { return "dummy"; }
            @Override public void setName(String name) {}
        };
        converter.setContext(dummyContext);
        assertSame("Context retrieved should be the same instance that was set", dummyContext, converter.getContext());
    }
}
