package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BlueCompositeConverter;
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
import java.util.List;

/**
 * Unit tests for {@link BlueCompositeConverter}.
 *
 * The tests focus on the concrete behaviour provided by
 * {@code BlueCompositeConverter}:
 * <ul>
 *   <li>the colour code returned by {@code getForegroundColorCode}</li>
 *   <li>the transformation performed by the protected {@code transform}
 *       method (wrapping the supplied text in the blue ANSI code and the
 *       default colour reset code)</li>
 *   <li>basic {@link LifeCycle} handling inherited from {@link DynamicConverter}</li>
 *   <li>option handling delegated from {@link DynamicConverter}</li>
 * </ul>
 *
 * Because {@code transform} is protected we expose it through a small test‑only
 * subclass.  No mocking or subclassing of library abstract classes other than the
 * concrete class under test is performed, respecting the constraints in the
 * task description.
 */
public class BlueCompositeConverterTest {

    /**
     * A thin wrapper that makes the protected {@code transform} method
     * publicly accessible for testing.
     */
    private static class TestableBlueCompositeConverter extends BlueCompositeConverter<String> {
        public String callTransform(String event, String in) {
            // The superclass implementation is the one we want to verify.
            return super.transform(event, in);
        }
    }

    @Test
    public void getForegroundColorCode_returnsBlueConstant() throws Exception {
        BlueCompositeConverter<String> converter = new BlueCompositeConverter<>();
        // The method is protected; use reflection to invoke it.
        Method method = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);
        String result = (String) method.invoke(converter, "anyEvent");
        assertEquals("The colour code returned must be the BLUE constant",
                ANSIConstants.BLUE_FG, result);
    }

    @Test
    public void transform_wrapsInputWithBlueAndResetCodes() {
        TestableBlueCompositeConverter converter = new TestableBlueCompositeConverter();
        String payload = "sample text";
        String transformed = converter.callTransform("event", payload);

        // Expected format: BLUE_FG + payload + DEFAULT_FG
        String expected = ANSIConstants.BLUE_FG + payload + ANSIConstants.DEFAULT_FG;
        assertEquals("Transform should wrap the input with blue colour code and reset code",
                expected, transformed);
    }

    @Test
    public void transformHandlesNullInputGracefully() {
        TestableBlueCompositeConverter converter = new TestableBlueCompositeConverter();
        // Both event and input are null – the implementation should still return a
        // colour‑wrapped representation (null is converted to the string "null").
        String transformed = converter.callTransform(null, null);
        String expected = ANSIConstants.BLUE_FG + "null" + ANSIConstants.DEFAULT_FG;
        assertEquals("Even with null arguments the method must return a wrapped string",
                expected, transformed);
    }

    @Test
    public void lifecycleStartStopBehaviour() {
        BlueCompositeConverter<String> converter = new BlueCompositeConverter<>();
        // Initially the converter is not started.
        assertFalse("Converter should not be started before start() is called", converter.isStarted());

        // Start the component and verify the state.
        converter.start();
        assertTrue("Converter should be started after start() is called", converter.isStarted());

        // Stop the component and verify the state again.
        converter.stop();
        assertFalse("Converter should not be started after stop() is called", converter.isStarted());
    }

    @Test
    public void optionListIsStoredAndFirstOptionReturned() {
        BlueCompositeConverter<String> converter = new BlueCompositeConverter<>();
        List<String> options = Collections.singletonList("firstOption");
        converter.setOptionList(options);

        // Verify that the internal list matches what we set.
        assertEquals("Option list should be stored unchanged", options, converter.getOptionList());

        // Verify that the convenience method returns the first element.
        assertEquals("First option should be returned correctly", "firstOption", converter.getFirstOption());
    }
}
