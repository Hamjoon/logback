package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class WhiteCompositeConverterTest {

    /**
     * Helper child converter that simply returns a fixed string.
     */
    private static class FixedStringConverter extends Converter<String> {
        private final String toReturn;

        FixedStringConverter(String toReturn) {
            this.toReturn = toReturn;
        }

        @Override
        public String convert(String event) {
            return toReturn;
        }
    }

    /**
     * Helper child converter that returns {@code null}.
     */
    private static class NullReturningConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return null;
        }
    }

    /**
     * Helper child converter that throws a runtime exception.
     */
    private static class ExceptionThrowingConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            throw new IllegalStateException("forced exception");
        }
    }

    /**
     * Verify that the protected {@code getForegroundColorCode} method
     * returns the constant defined for white foreground.
     */
    @Test
    public void testGetForegroundColorCodeReturnsWhite() throws Exception {
        WhiteCompositeConverter<String> converter = new WhiteCompositeConverter<>();

        // Use reflection to access the protected method
        java.lang.reflect.Method method = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);
        String code = (String) method.invoke(converter, "anyEvent");

        assertEquals("Foreground color code should be WHITE_FG",
                ANSIConstants.WHITE_FG, code);
    }

    /**
     * When no child converter is set, {@code convert} should return {@code null}.
     */
    @Test
    public void testConvertWithoutChild() {
        WhiteCompositeConverter<String> converter = new WhiteCompositeConverter<>();
        converter.setChildConverter(null); // explicit, though default is null
        assertNull("convert() should return null when child converter is absent",
                converter.convert("any"));
    }

    /**
     * Normal path – child converter returns a string, which must be wrapped
     * with the white foreground ANSI code and the default reset code.
     */
    @Test
    public void testConvertWithChild() {
        WhiteCompositeConverter<String> converter = new WhiteCompositeConverter<>();
        converter.setChildConverter(new FixedStringConverter("payload"));
        String result = converter.convert("ignoredEvent");

        // Expected format: WHITE_FG + payload + DEFAULT_FG
        String expected = ANSIConstants.WHITE_FG + "payload" + ANSIConstants.DEFAULT_FG;
        assertEquals("Converted string should be wrapped with white color codes", expected, result);
    }

    /**
     * Child converter returns {@code null}. The base implementation should treat
     * the inner string as empty, resulting only in the opening and closing color codes.
     */
    @Test
    public void testConvertWhenChildReturnsNull() {
        WhiteCompositeConverter<String> converter = new WhiteCompositeConverter<>();
        converter.setChildConverter(new NullReturningConverter());
        String result = converter.convert("event");

        String expected = ANSIConstants.WHITE_FG + ANSIConstants.DEFAULT_FG;
        assertEquals("When child returns null, only the color codes should appear",
                expected, result);
    }

    /**
     * Passing a {@code null} event should not cause a failure as long as the child
     * converter can handle it (our FixedStringConverter ignores the event).
     */
    @Test
    public void testConvertWithNullEvent() {
        WhiteCompositeConverter<String> converter = new WhiteCompositeConverter<>();
        converter.setChildConverter(new FixedStringConverter("nullEventHandled"));
        String result = converter.convert(null);

        String expected = ANSIConstants.WHITE_FG + "nullEventHandled" + ANSIConstants.DEFAULT_FG;
        assertEquals("Conversion should succeed even when the event is null", expected, result);
    }

    /**
     * If the child converter throws a runtime exception, the exception should
     * propagate out of {@code convert}.
     */
    @Test(expected = IllegalStateException.class)
    public void testConvertWhenChildThrowsException() {
        WhiteCompositeConverter<String> converter = new WhiteCompositeConverter<>();
        converter.setChildConverter(new ExceptionThrowingConverter());
        // This call must throw IllegalStateException
        converter.convert("any");
    }

    /**
     * Verify that the {@code toString} method (inherited from CompositeConverter)
     * does not return {@code null} after a child is set.
     */
    @Test
    public void testToStringAfterSettingChild() {
        WhiteCompositeConverter<String> converter = new WhiteCompositeConverter<>();
        converter.setChildConverter(new FixedStringConverter("x"));
        String description = converter.toString();
        assertNotNull("toString() should never return null", description);
        assertThat(description, containsString("WhiteCompositeConverter"));
    }
}
