package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class BoldGreenCompositeConverterTest {

    /**
     * Simple concrete {@link Converter} that returns a constant string.
     */
    private static class ConstantConverter extends Converter<String> {
        private final String value;

        ConstantConverter(String value) {
            this.value = value;
        }

        @Override
        public String convert(String event) {
            return value;
        }
    }

    /**
     * Verify that {@code getForegroundColorCode(..)} returns the exact
     * concatenation of {@link ANSIConstants#BOLD} and {@link ANSIConstants#GREEN_FG},
     * regardless of the event object (including {@code null}).
     */
    @Test
    public void testGetForegroundColorCode_nonNullEvent() {
        BoldGreenCompositeConverter<String> converter = new BoldGreenCompositeConverter<>();
        String code = converter.getForegroundColorCode("any-event");
        assertEquals("Foreground color code must be BOLD + GREEN_FG",
                ANSIConstants.BOLD + ANSIConstants.GREEN_FG, code);
    }

    @Test
    public void testGetForegroundColorCode_nullEvent() {
        BoldGreenCompositeConverter<String> converter = new BoldGreenCompositeConverter<>();
        String code = converter.getForegroundColorCode(null);
        assertEquals("Foreground color code must be BOLD + GREEN_FG even for null event",
                ANSIConstants.BOLD + ANSIConstants.GREEN_FG, code);
    }

    /**
     * The {@code convert(..)} method (inherited from {@link CompositeConverter})
     * delegates to {@code transform(..)} which, in {@link ForegroundCompositeConverterBase},
     * wraps the child output with the colour code and the reset code.
     *
     * This test supplies a child converter that returns a known string and checks
     * that the final result is:
     *
     * <pre>
     * BOLD + GREEN_FG + childOutput + DEFAULT
     * </pre>
     */
    @Test
    public void testConvertWithChildConverter() {
        // Arrange
        BoldGreenCompositeConverter<String> converter = new BoldGreenCompositeConverter<>();
        ConstantConverter child = new ConstantConverter("payload");
        converter.setChildConverter(child);
        converter.start(); // lifecycle start – no‑op for this class but required by contract

        // Act
        String result = converter.convert("ignored-event");

        // Assert
        String expected = ANSIConstants.BOLD + ANSIConstants.GREEN_FG + "payload" + ANSIConstants.DEFAULT;
        assertEquals("Converted string must be wrapped in bold‑green ANSI codes", expected, result);
    }

    /**
     * When no child converter is attached, {@code convert(..)} should return {@code null}
     * (the behaviour defined in {@link CompositeConverter}). The test ensures that the
     * method does not throw an exception in this situation.
     */
    @Test
    public void testConvertWithoutChildConverter() {
        BoldGreenCompositeConverter<String> converter = new BoldGreenCompositeConverter<>();
        converter.start();

        String result = converter.convert("any-event");
        assertNull("Result should be null when no child converter is set", result);
    }

    /**
     * Verify that the lifecycle methods are functional – calling {@code start()},
     * {@code isStarted()}, and {@code stop()} should not throw and should reflect
     * the started state correctly.
     */
    @Test
    public void testLifecycleMethods() {
        BoldGreenCompositeConverter<String> converter = new BoldGreenCompositeConverter<>();

        // initially not started
        assertFalse("Converter must be not started initially", converter.isStarted());

        // start
        converter.start();
        assertTrue("Converter must be started after start()", converter.isStarted());

        // stop
        converter.stop();
        assertFalse("Converter must be not started after stop()", converter.isStarted());
    }
}
