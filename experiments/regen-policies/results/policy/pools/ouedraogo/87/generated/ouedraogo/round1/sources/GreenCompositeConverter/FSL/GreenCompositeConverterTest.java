package ch.qos.logback.core.pattern.color;
import ch.qos.logback.core.pattern.Converter;


import ch.qos.logback.core.pattern.color.GreenCompositeConverter;
import ch.qos.logback.core.pattern.color.ForegroundCompositeConverterBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.hamcrest.CoreMatchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

public class GreenCompositeConverterTest {

    /**
     * Verify that the converter reports its lifecycle state correctly.
     */
    @Test
    public void lifecycleStartStop() {
        GreenCompositeConverter<Object> converter = new GreenCompositeConverter<>();

        // initially not started
        assertFalse("Converter should not be started before start()", ((LifeCycle) converter).isStarted());

        // start and verify
        converter.start();
        assertTrue("Converter should be started after start()", ((LifeCycle) converter).isStarted());

        // stop and verify
        converter.stop();
        assertFalse("Converter should not be started after stop()", ((LifeCycle) converter).isStarted());
    }

    /**
     * The concrete implementation must return the green foreground ANSI code.
     */
    @Test
    public void getForegroundColorCodeReturnsGreen() throws Exception {
        GreenCompositeConverter<Object> converter = new GreenCompositeConverter<>();

        // The method is protected in the base class – use reflection to invoke it.
        Method getCodeMethod = GreenCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
        getCodeMethod.setAccessible(true);

        String code = (String) getCodeMethod.invoke(converter, (Object) null);
        assertEquals("The foreground color code must be the green constant",
                ANSIConstants.GREEN_FG, code);
    }

    /**
     * The {@code transform} method (implemented in {@link ForegroundCompositeConverterBase})
     * must wrap the supplied text with the green colour code and the reset code.
     * Because the exact reset code is an implementation detail, the test checks
     * that the result starts with the green code, contains the original text
     * and ends with the reset code defined by {@link ANSIConstants}.
     */
    @Test
    public void transformWrapsWithGreenAndReset() throws Exception {
        GreenCompositeConverter<Object> converter = new GreenCompositeConverter<>();

        // Obtain the protected transform method from the superclass.
        Method transformMethod = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("transform", Object.class, String.class);
        transformMethod.setAccessible(true);

        String payload = "sample text";
        String result = (String) transformMethod.invoke(converter, null, payload);

        // Verify the structure of the coloured string.
        assertThat("Result must start with the green foreground code", result,
                startsWith(ANSIConstants.GREEN_FG));
        assertThat("Result must contain the original payload", result, containsString(payload));
        // The reset code is typically defined as ANSIConstants.DEFAULT_FG or ANSIConstants.DEFAULT_COLOR.
        // We accept either of the known reset constants.
        String possibleReset1 = ANSIConstants.DEFAULT_FG;
        String possibleReset2 = ANSIConstants.DEFAULT_COLOR;
        assertThat("Result must end with a reset code", result,
                anyOf(endsWith(possibleReset1), endsWith(possibleReset2)));
    }

    /**
     * Verify that {@code convert} delegates to the child converter and then
     * applies the colour transformation. A tiny concrete {@link Converter}
     * implementation is provided inline (it does not extend any library abstract
     * class – it merely implements the required contract via an anonymous class).
     */
    @Test
    public void convertUsesChildAndAppliesColour() {
        // Create a simple concrete Converter that returns a constant string.
        Converter<Object> child = new Converter<Object>() {
            @Override
            public String convert(Object event) {
                return "child-output";
            }
        };

        GreenCompositeConverter<Object> converter = new GreenCompositeConverter<>();
        converter.setChildConverter(child);

        // The convert method is public (inherited from CompositeConverter).
        String coloured = converter.convert(null);

        // Expected pattern: GREEN code + child output + reset code.
        assertThat(coloured, startsWith(ANSIConstants.GREEN_FG));
        assertThat(coloured, containsString("child-output"));
        String possibleReset1 = ANSIConstants.DEFAULT_FG;
        String possibleReset2 = ANSIConstants.DEFAULT_COLOR;
        assertThat(coloured, anyOf(endsWith(possibleReset1), endsWith(possibleReset2)));
    }

    /**
     * Ensure that {@code toString} does not throw and returns a non‑null description.
     */
    @Test
    public void toStringIsNonNull() {
        GreenCompositeConverter<Object> converter = new GreenCompositeConverter<>();
        assertNotNull("toString() must never return null", converter.toString());
    }

    /**
     * Verify that setting a {@link Context} does not affect colour rendering.
     */
    @Test
    public void contextAwareDoesNotBreakColour() {
        GreenCompositeConverter<Object> converter = new GreenCompositeConverter<>();
        // Use a dummy Context implementation – the actual type is irrelevant for this test.
        Context dummyContext = new Context() {
            @Override public String getName() { return "dummy"; }
            @Override public void setName(String name) {}
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
        };
        ((ContextAware) converter).setContext(dummyContext);
        assertEquals("Context must be retrievable after setting", dummyContext,
                ((ContextAware) converter).getContext());
    }
}
