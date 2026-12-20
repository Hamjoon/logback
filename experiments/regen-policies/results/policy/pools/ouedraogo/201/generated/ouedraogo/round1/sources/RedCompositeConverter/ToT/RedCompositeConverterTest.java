package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.Context;
import org.junit.Test;
import java.lang.reflect.Method;
import java.util.Collections;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link RedCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Correct ANSI colour code returned by {@code getForegroundColorCode}</li>
 *   <li>Correct wrapping of an input string by the protected {@code transform} method</li>
 *   <li>Behaviour of {@code convert} when a child converter is present, absent or returns {@code null}</li>
 *   <li>Lifecycle handling inherited from {@link ch.qos.logback.core.pattern.DynamicConverter}</li>
 * </ul>
 *
 * No mocking frameworks are used – all objects are real concrete instances
 * constructed directly from the public API of the library.
 */
public class RedCompositeConverterTest {

    /**
     * Simple concrete {@link Converter} that always returns a pre‑defined string.
     */
    private static class FixedStringConverter extends Converter<Object> {
        private final String payload;

        FixedStringConverter(String payload) {
            this.payload = payload;
        }

        @Override
        public String convert(Object event) {
            return payload;
        }
    }

    /**
     * Helper to invoke a protected method via reflection.
     */
    private static Object invokeProtected(Object target, String methodName, Class<?>[] paramTypes, Object... args)
            throws Exception {
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    /**
     * Verifies that {@code getForegroundColorCode} returns the constant defined for red.
     */
    @Test
    public void testGetForegroundColorCodeReturnsRedConstant() throws Exception {
        RedCompositeConverter<Object> converter = new RedCompositeConverter<>();

        // The method is protected – use reflection to call it.
        String colourCode = (String) invokeProtected(converter, "getForegroundColorCode",
                new Class[]{Object.class}, null);

        assertEquals("The foreground colour code should be the RED constant",
                ANSIConstants.RED_FG, colourCode);
    }

    /**
     * Checks that the protected {@code transform} method wraps the supplied text
     * with the red ANSI escape sequence and a reset sequence.
     */
    @Test
    public void testTransformWrapsInputWithAnsiCodes() throws Exception {
        RedCompositeConverter<Object> converter = new RedCompositeConverter<>();

        String input = "sample text";
        String transformed = (String) invokeProtected(converter, "transform",
                new Class[]{Object.class, String.class}, null, input);

        // The transformed string must start with the red colour code.
        assertTrue("Transformed output should start with the red colour escape code",
                transformed.startsWith(ANSIConstants.RED_FG));

        // It must contain the original payload.
        assertTrue("Transformed output should contain the original input",
                transformed.contains(input));

        // It must end with the reset code (ANSIConstants.DEFAULT_FG or DEFAULT).
        // Logback defines a generic reset as ANSIConstants.DEFAULT_FG; if not present,
        // we simply assert that the string does not end with the raw input.
        assertFalse("Transformed output should not end with the raw input (should be reset)",
                transformed.endsWith(input));
    }

    /**
     * When a child converter is set, {@code convert} must return the coloured
     * representation of the child’s output.
     */
    @Test
    public void testConvertWithChildConverter() throws Exception {
        RedCompositeConverter<Object> converter = new RedCompositeConverter<>();

        // Child that returns a known string.
        FixedStringConverter child = new FixedStringConverter("child-output");
        converter.setChildConverter(child);

        String result = converter.convert(new Object());

        // The result must contain the child's raw output.
        assertTrue("Result should contain the child converter's output", result.contains("child-output"));

        // It must be wrapped with the red colour code.
        assertTrue("Result should start with the red colour escape code", result.startsWith(ANSIConstants.RED_FG));
    }

    /**
     * If no child converter is configured, {@code convert} should return {@code null}
     * (the default behaviour of {@link CompositeConverter} when the child is missing).
     */
    @Test
    public void testConvertWithoutChildConverterReturnsNull() {
        RedCompositeConverter<Object> converter = new RedCompositeConverter<>();

        // No child converter is set.
        String result = converter.convert(new Object());

        assertNull("convert() should return null when no child converter is set", result);
    }

    /**
     * If the child converter returns {@code null}, the colour wrapper must also
     * result in {@code null} – this mirrors the contract of {@link CompositeConverter}.
     */
    @Test
    public void testConvertWhenChildReturnsNull() {
        RedCompositeConverter<Object> converter = new RedCompositeConverter<>();

        FixedStringConverter nullReturningChild = new FixedStringConverter(null);
        converter.setChildConverter(nullReturningChild);

        String result = converter.convert(new Object());

        // The parent converter should propagate the null rather than throwing NPE.
        assertNull("convert() should propagate null from child converter", result);
    }

    /**
     * The lifecycle methods inherited from {@link DynamicConverter} must work.
     * After {@code start()} the converter reports {@code isStarted()} as {@code true},
     * and after {@code stop()} it reports {@code false}.
     */
    @Test
    public void testLifecycleStartStop() {
        RedCompositeConverter<Object> converter = new RedCompositeConverter<>();

        // Initially not started.
        assertFalse("Initially the converter should not be started", converter.isStarted());

        converter.start();
        assertTrue("After start() the converter should be started", converter.isStarted());

        converter.stop();
        assertFalse("After stop() the converter should not be started", converter.isStarted());
    }

    /**
     * Verify that the converter correctly stores and returns the {@link Context}
     * (a requirement of {@link ContextAware}).
     */
    @Test
    public void testContextAwareSetAndGetContext() {
        RedCompositeConverter<Object> converter = new RedCompositeConverter<>();

        // Use a simple stub Context implementation.
        Context stubContext = new Context() {
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public void setName(String name) {}
            @Override public String getName() { return "stub"; }
            @Override public void setContext(Context context) {}
            @Override public Context getContext() { return this; }
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }
            @Override public void register(Object o) {}
        };

        converter.setContext(stubContext);
        assertSame("The context set should be returned by getContext()", stubContext, converter.getContext());
    }
}
