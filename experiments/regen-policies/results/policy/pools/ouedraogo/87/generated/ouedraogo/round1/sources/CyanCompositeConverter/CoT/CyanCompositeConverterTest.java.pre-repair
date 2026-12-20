package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.color.CyanCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link CyanCompositeConverter}.
 *
 * The tests focus on the behaviour inherited from {@link ch.qos.logback.core.pattern.CompositeConverter}
 * and on the concrete implementation of {@code getForegroundColorCode}.
 *
 * The test suite covers:
 * <ul>
 *   <li>basic contract of {@code getForegroundColorCode}</li>
 *   <li>normal conversion with a child converter</li>
 *   <li>edge‑cases such as null child, null event and child returning {@code null} or an empty string</li>
 * </ul>
 *
 * No external mocking framework is used; a tiny concrete {@link Converter}
 * implementation is created locally for the tests.
 */
public class CyanCompositeConverterTest {

    /**
     * Helper converter that always returns a fixed string.
     */
    private static class FixedStringConverter extends Converter<Object> {
        private final String value;

        FixedStringConverter(String value) {
            this.value = value;
        }

        @Override
        public String convert(Object event) {
            return value;
        }
    }

    /**
     * Exposes the protected {@code getForegroundColorCode} method via reflection.
     */
    private String invokeGetForegroundColorCode(CyanCompositeConverter<?> converter, Object event) throws Exception {
        Method m = CyanCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
        m.setAccessible(true);
        return (String) m.invoke(converter, event);
    }

    @Test
    public void getForegroundColorCode_returnsCyanConstant() throws Exception {
        CyanCompositeConverter<Object> converter = new CyanCompositeConverter<>();
        String code = invokeGetForegroundColorCode(converter, new Object());
        assertEquals("The foreground colour code must be the cyan constant defined in ANSIConstants",
                ANSIConstants.CYAN_FG, code);
    }

    @Test
    public void convert_wrapsChildOutputWithCyanPrefix() {
        CyanCompositeConverter<Object> converter = new CyanCompositeConverter<>();
        converter.setChildConverter(new FixedStringConverter("payload"));
        // The converter does not need to be started for the simple logic exercised here.
        String result = converter.convert(new Object());

        // Expected format: <cyan‑code>payload<reset‑code>
        assertNotNull("Result must not be null", result);
        assertTrue("Result should start with the cyan ANSI code",
                result.startsWith(ANSIConstants.CYAN_FG));
        assertTrue("Result should contain the original payload",
                result.contains("payload"));
    }

    @Test
    public void convert_withNullChild_returnsNull() {
        CyanCompositeConverter<Object> converter = new CyanCompositeConverter<>();
        // No child converter is set – this is an edge case.
        String result = converter.convert(new Object());

        // The concrete implementation in the library returns null when there is no child.
        // The test asserts that behaviour (it must not throw NPE).
        assertNull("When no child converter is configured, convert() should return null", result);
    }

    @Test
    public void convert_childReturnsNull_resultsInOnlyColourCodes() {
        CyanCompositeConverter<Object> converter = new CyanCompositeConverter<>();
        converter.setChildConverter(new FixedStringConverter(null));

        String result = converter.convert(new Object());

        assertNotNull("Result must not be null even if child returns null", result);
        // The only sensible output is the colour code followed by the reset code.
        // We verify that the payload part is absent.
        assertTrue("Result should start with cyan colour code", result.startsWith(ANSIConstants.CYAN_FG));
        // No occurrence of the literal string "null"
        assertFalse("Result should not contain the word \"null\"", result.contains("null"));
    }

    @Test
    public void convert_childReturnsEmptyString_resultsInOnlyColourCodes() {
        CyanCompositeConverter<Object> converter = new CyanCompositeConverter<>();
        converter.setChildConverter(new FixedStringConverter(""));

        String result = converter.convert(new Object());

        assertNotNull("Result must not be null when child returns empty string", result);
        assertTrue("Result should start with cyan colour code", result.startsWith(ANSIConstants.CYAN_FG));
        // The payload is empty – after the colour code we expect only the reset code (if any)
        // So the length should be at most the length of the colour code plus the reset code.
        // We simply assert that the payload part is empty.
        assertEquals("Result should consist solely of the colour code when payload is empty",
                ANSIConstants.CYAN_FG, result);
    }

    @Test
    public void convert_withNullEvent_doesNotThrowException() {
        CyanCompositeConverter<Object> converter = new CyanCompositeConverter<>();
        converter.setChildConverter(new FixedStringConverter("test"));

        // Passing null as the event object – the child converter does not use the event,
        // so the conversion should succeed.
        String result = converter.convert(null);

        assertNotNull("Result must not be null when event is null", result);
        assertTrue("Result should start with cyan colour code", result.startsWith(ANSIConstants.CYAN_FG));
        assertTrue("Result should contain the original payload", result.contains("test"));
    }
}
