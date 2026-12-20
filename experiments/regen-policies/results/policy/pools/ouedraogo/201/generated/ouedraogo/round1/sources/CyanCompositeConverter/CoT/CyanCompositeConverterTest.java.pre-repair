package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.CyanCompositeConverter;
import ch.qos.logback.core.pattern.color.ForegroundCompositeConverterBase;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormattingConverter;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CyanCompositeConverterTest {

    /**
     * Helper to obtain a fresh instance of the class under test.
     */
    private CyanCompositeConverter<Object> createInstance() {
        return new CyanCompositeConverter<>();
    }

    /**
     * Uses reflection to invoke the protected {@code getForegroundColorCode} method.
     */
    private String invokeGetForegroundColorCode(CyanCompositeConverter<Object> converter, Object event) throws Exception {
        Method m = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        m.setAccessible(true);
        return (String) m.invoke(converter, event);
    }

    /**
     * Uses reflection to invoke the protected {@code transform} method defined in
     * {@link ForegroundCompositeConverterBase}.
     */
    private String invokeTransform(CyanCompositeConverter<Object> converter, Object event, String input) throws Exception {
        Method m = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("transform", Object.class, String.class);
        m.setAccessible(true);
        return (String) m.invoke(converter, event, input);
    }

    // -----------------------------------------------------------------
    //  Basic functionality tests
    // -----------------------------------------------------------------

    @Test
    public void testGetForegroundColorCodeReturnsCyanConstant() throws Exception {
        CyanCompositeConverter<Object> converter = createInstance();

        // The method is protected – we call it via reflection.
        String code = invokeGetForegroundColorCode(converter, new Object());

        // Verify that the returned code matches the constant defined in ANSIConstants.
        assertThat("Foreground color code should be the cyan ANSI constant",
                code, equalTo(ANSIConstants.CYAN_FG));
    }

    @Test
    public void testTransformWrapsNonEmptyStringWithCyanAndReset() throws Exception {
        CyanCompositeConverter<Object> converter = createInstance();

        String payload = "test-message";
        String result = invokeTransform(converter, new Object(), payload);

        // Expected format: <cyan code><payload><default (reset) code>
        String expected = ANSIConstants.CYAN_FG + payload + ANSIConstants.DEFAULT_FG;

        assertThat("Transform should wrap the input with cyan code and reset code", result, equalTo(expected));
    }

    @Test
    public void testTransformReturnsEmptyStringWhenInputIsEmpty() throws Exception {
        CyanCompositeConverter<Object> converter = createInstance();

        String result = invokeTransform(converter, new Object(), "");

        assertThat("Transform should return the empty string unchanged", result, equalTo(""));
    }

    // -----------------------------------------------------------------
    //  Edge‑case / exception tests
    // -----------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testTransformThrowsNPEWhenInputIsNull() throws Exception {
        CyanCompositeConverter<Object> converter = createInstance();

        // The base implementation does not guard against a null `in` argument,
        // so a NullPointerException is the expected behaviour.
        invokeTransform(converter, new Object(), null);
    }

    @Test
    public void testGetForegroundColorCodeAcceptsNullEvent() throws Exception {
        CyanCompositeConverter<Object> converter = createInstance();

        // Passing null as the event should still return the cyan constant
        // because the implementation does not use the event argument.
        String code = invokeGetForegroundColorCode(converter, null);

        assertThat("Foreground color code should be cyan even when event is null",
                code, equalTo(ANSIConstants.CYAN_FG));
    }
}
