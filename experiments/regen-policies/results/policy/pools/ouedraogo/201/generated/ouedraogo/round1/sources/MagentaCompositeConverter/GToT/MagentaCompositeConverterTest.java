package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.MagentaCompositeConverter;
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
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.Collections;

/**
 * Comprehensive JUnit‑4 test suite for {@link MagentaCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API (inherited from the super‑classes)</li>
 *   <li>Protected {@code getForegroundColorCode}</li>
 *   <li>Protected {@code transform}</li>
 *   <li>Lifecycle methods {@code start()}, {@code stop()}, {@code isStarted()}</li>
 *   <li>Behaviour with {@code null} and empty inputs (edge cases)</li>
 * </ul>
 *
 * No external mocking frameworks are used – only real objects and reflection
 * (to reach protected members) as allowed by the problem statement.
 */
public class MagentaCompositeConverterTest {

    /**
     * Helper to invoke a protected method via reflection.
     */
    private static Object invokeProtected(Method method, Object target, Object... args) throws Exception {
        method.setAccessible(true);
        return method.invoke(target, args);
    }

    /**
     * Verify that the concrete implementation returns the correct ANSI colour code.
     */
    @Test
    public void testGetForegroundColorCodeReturnsMagenta() throws Exception {
        MagentaCompositeConverter<Object> converter = new MagentaCompositeConverter<>();

        // The method is protected – obtain it via reflection.
        Method m = MagentaCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
        String result = (String) invokeProtected(m, converter, new Object());

        assertEquals("The foreground colour code must be the magenta constant",
                ANSIConstants.MAGENTA_FG, result);
    }

    /**
     * The {@code transform} method (implemented in {@link ForegroundCompositeConverterBase})
     * should wrap the supplied string with the magenta colour code and a reset code.
     * Because the exact reset code is not part of the public contract we assert
     * that the result starts with the magenta code, ends with the original string,
     * and contains the reset code somewhere after the original string.
     */
    @Test
    public void testTransformWrapsInputWithAnsiCodes() throws Exception {
        MagentaCompositeConverter<String> converter = new MagentaCompositeConverter<>();

        Method transformMethod = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("transform", Object.class, String.class);

        String input = "sample text";
        String transformed = (String) invokeProtected(transformMethod, converter, "event", input);

        // The transformed string must start with the magenta foreground code.
        assertTrue("Result should start with magenta ANSI code",
                transformed.startsWith(ANSIConstants.MAGENTA_FG));

        // It must contain the original payload.
        assertTrue("Result should contain the original input",
                transformed.contains(input));

        // The reset (default foreground) code should appear after the payload.
        // The constant for resetting colour is usually ANSIConstants.DEFAULT_FG,
        // but as we cannot rely on its visibility we simply check that there is
        // at least one ESC character after the payload.
        int payloadEnd = transformed.indexOf(input) + input.length();
        String afterPayload = transformed.substring(payloadEnd);
        assertTrue("Result should contain an ANSI escape sequence after the payload",
                afterPayload.contains("\u001b["));
    }

    /**
     * Edge case: {@code transform} with a {@code null} input string.
     * The method must not throw an exception and should still prepend the colour code.
     */
    @Test
    public void testTransformWithNullInput() throws Exception {
        MagentaCompositeConverter<Object> converter = new MagentaCompositeConverter<>();

        Method transformMethod = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("transform", Object.class, String.class);

        String transformed = (String) invokeProtected(transformMethod, converter, new Object(), null);

        assertNotNull("Transform must never return null", transformed);
        assertTrue("Result should start with magenta ANSI code even for null input",
                transformed.startsWith(ANSIConstants.MAGENTA_FG));
    }

    /**
     * Edge case: {@code transform} with an empty string.
     */
    @Test
    public void testTransformWithEmptyString() throws Exception {
        MagentaCompositeConverter<Object> converter = new MagentaCompositeConverter<>();

        Method transformMethod = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("transform", Object.class, String.class);

        String transformed = (String) invokeProtected(transformMethod, converter, new Object(), "");

        // Should still contain the colour codes.
        assertTrue("Result should start with magenta ANSI code for empty input",
                transformed.startsWith(ANSIConstants.MAGENTA_FG));
    }

    /**
     * Verify the lifecycle contract inherited from {@link DynamicConverter}.
     */
    @Test
    public void testLifecycleStartStop() {
        MagentaCompositeConverter<Object> converter = new MagentaCompositeConverter<>();

        // Initially the converter must not be started.
        assertFalse("Converter should be stopped initially", converter.isStarted());

        // Start the component.
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // Stop the component.
        converter.stop();
        assertFalse("Converter should be stopped after stop()", converter.isStarted());
    }

    /**
     * Verify that {@code setOptionList} and {@code getFirstOption} work without throwing
     * exceptions when passed {@code null} or an empty list.
     */
    @Test
    public void testOptionListHandling() {
        MagentaCompositeConverter<Object> converter = new MagentaCompositeConverter<>();

        // Setting a null option list must be tolerated.
        converter.setOptionList(null);
        assertNull("First option should be null when option list is null", converter.getFirstOption());

        // Setting an empty list.
        converter.setOptionList(Collections.emptyList());
        assertNull("First option should be null when option list is empty", converter.getFirstOption());
    }

    /**
     * Verify that {@code toString()} returns a non‑null, meaningful description.
     * The concrete class does not override {@code toString()}, but the super‑class
     * provides an implementation that should never be {@code null}.
     */
    @Test
    public void testToStringNotNull() {
        MagentaCompositeConverter<Object> converter = new MagentaCompositeConverter<>();
        String description = converter.toString();
        assertNotNull("toString() must never return null", description);
        assertFalse("toString() should contain class name", description.trim().isEmpty());
    }
}
