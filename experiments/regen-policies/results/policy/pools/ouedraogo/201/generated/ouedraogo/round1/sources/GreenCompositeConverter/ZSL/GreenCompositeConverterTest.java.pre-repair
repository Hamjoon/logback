package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.GreenCompositeConverter;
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

/**
 * Unit tests for {@link GreenCompositeConverter}.
 *
 * The tests focus on the concrete behaviour provided by {@code GreenCompositeConverter}
 * – namely that it supplies the correct ANSI colour code and that the inherited
 * {@code transform} logic correctly wraps the output of a child converter with that
 * colour code and the default foreground reset code.
 *
 * Only public API and the classes explicitly listed in the problem statement are used.
 * No mocking frameworks are employed; a tiny concrete {@link Converter} implementation
 * is created to act as the child converter.
 */
public class GreenCompositeConverterTest {

    /**
     * Simple {@link Converter} implementation that returns the event string unchanged.
     * This allows us to verify how the parent {@code GreenCompositeConverter} decorates
     * the child output.
     */
    private static class EchoConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return event;
        }
    }

    /**
     * Verify that the protected {@code getForegroundColorCode} method of
     * {@code GreenCompositeConverter} returns the expected ANSI constant
     * {@link ANSIConstants#GREEN_FG}.
     */
    @Test
    public void getForegroundColorCode_returnsGreenConstant() throws Exception {
        GreenCompositeConverter<String> converter = new GreenCompositeConverter<>();

        // Access the protected method via reflection
        Method method = GreenCompositeConverter.class.getDeclaredMethod(
                "getForegroundColorCode", Object.class);
        method.setAccessible(true);
        String result = (String) method.invoke(converter, (Object) null);

        assertEquals("Foreground colour code must be GREEN_FG",
                ANSIConstants.GREEN_FG, result);
    }

    /**
     * The {@code convert} method (inherited from {@link CompositeConverter})
     * should invoke the child converter, then apply the colour codes around the
     * child output. The expected format is:
     *
     * <pre>
     *   GREEN_FG + childOutput + ANSIConstants.DEFAULT_FG
     * </pre>
     */
    @Test
    public void convert_wrapsChildOutputWithGreenAndReset() {
        // Arrange
        GreenCompositeConverter<String> converter = new GreenCompositeConverter<>();
        EchoConverter child = new EchoConverter();
        converter.setChildConverter(child);
        converter.start(); // ensure the lifecycle is started

        String event = "payload";

        // Act
        String result = converter.convert(event);

        // Assert
        String expected = ANSIConstants.GREEN_FG + event + ANSIConstants.DEFAULT_FG;
        assertEquals("Converted string should be wrapped with green colour and reset codes",
                expected, result);
    }

    /**
     * Directly test the protected {@code transform} method to ensure it produces
     * the same result as the public {@code convert} path when supplied with a
     * pre‑computed child string.
     */
    @Test
    public void transform_decoratesGivenStringCorrectly() throws Exception {
        // Arrange
        GreenCompositeConverter<String> converter = new GreenCompositeConverter<>();
        // No child needed for this test – we call transform directly.
        String childResult = "inner";

        // Access the protected transform method via reflection
        Method transformMethod = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("transform", Object.class, String.class);
        transformMethod.setAccessible(true);

        // Act
        String transformed = (String) transformMethod.invoke(converter, "anyEvent", childResult);

        // Assert
        String expected = ANSIConstants.GREEN_FG + childResult + ANSIConstants.DEFAULT_FG;
        assertEquals("transform should wrap the supplied string with green colour and reset codes",
                expected, transformed);
    }

    /**
     * Ensure that the converter follows the LifeCycle contract – after {@code start}
     * it reports {@code isStarted}=true and after {@code stop} it reports false.
     */
    @Test
    public void lifecycle_startAndStopBehaviour() {
        GreenCompositeConverter<String> converter = new GreenCompositeConverter<>();

        assertFalse("Initially not started", converter.isStarted());

        converter.start();
        assertTrue("Should be started after start()", converter.isStarted());

        converter.stop();
        assertFalse("Should not be started after stop()", converter.isStarted());
    }
}
