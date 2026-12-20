package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;

import static org.junit.Assert.*;

public class WhiteCompositeConverterTest {

    /**
     * Helper concrete {@link Converter} that simply returns a predefined string.
     */
    private static class StubConverter extends Converter<Object> {
        private final String payload;

        StubConverter(String payload) {
            this.payload = payload;
        }

        @Override
        public String convert(Object event) {
            return payload;
        }
    }

    /**
     * Exposes the protected {@code getForegroundColorCode} method so that it can be
     * exercised from a test.
     */
    private static class ExposedWhiteCompositeConverter<E> extends WhiteCompositeConverter<E> {
        @Override
        public String getForegroundColorCode(E event) {
            // delegate to the original implementation
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void getForegroundColorCode_returnsWhiteConstant() {
        ExposedWhiteCompositeConverter<Object> converter = new ExposedWhiteCompositeConverter<>();
        // The method is protected in the original class; the subclass makes it public for testing.
        String colorCode = converter.getForegroundColorCode(new Object());
        assertEquals("Foreground color code should be the white ANSI constant",
                ANSIConstants.WHITE_FG, colorCode);
    }

    @Test
    public void convert_wrapsChildOutputWithWhiteAndResetCodes() {
        // Arrange
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();
        StubConverter child = new StubConverter("hello");
        converter.setChildConverter(child);

        // Both the parent and the child need to be started because the
        // CompositeConverter implementation checks the LifeCycle state.
        child.start();
        converter.start();

        // Act
        String result = converter.convert(new Object());

        // Assert
        String expected = ANSIConstants.WHITE_FG + "hello" + ANSIConstants.DEFAULT_FG;
        assertEquals("The output must be wrapped with white foreground and reset codes",
                expected, result);
    }

    @Test
    public void convert_returnsOnlyColorCodesWhenChildProducesEmptyString() {
        // Arrange
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();
        StubConverter child = new StubConverter("");
        converter.setChildConverter(child);
        child.start();
        converter.start();

        // Act
        String result = converter.convert(new Object());

        // Assert – the empty payload should still be surrounded by the colour codes
        String expected = ANSIConstants.WHITE_FG + "" + ANSIConstants.DEFAULT_FG;
        assertEquals("Even an empty child payload must be wrapped by colour codes",
                expected, result);
    }

    @Test
    public void convert_returnsNullWhenNoChildConverterIsSet() {
        // Arrange
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();
        converter.start();

        // Act
        String result = converter.convert(new Object());

        // Assert
        assertNull("When no child converter is configured, convert() should return null", result);
    }

    @Test
    public void convert_isNullSafeForNullEvent() {
        // Arrange
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();
        StubConverter child = new StubConverter("payload");
        converter.setChildConverter(child);
        child.start();
        converter.start();

        // Act – pass a null event to the converter
        String result = converter.convert(null);

        // Assert – the behaviour should be identical to a non‑null event because the colour
        // code does not depend on the event object.
        String expected = ANSIConstants.WHITE_FG + "payload" + ANSIConstants.DEFAULT_FG;
        assertEquals("Null event should not affect the colour wrapping", expected, result);
    }
}
