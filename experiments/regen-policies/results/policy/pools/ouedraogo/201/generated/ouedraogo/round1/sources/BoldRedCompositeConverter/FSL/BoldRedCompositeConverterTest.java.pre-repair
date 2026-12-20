package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import java.lang.reflect.Method;

import static ch.qos.logback.core.pattern.color.ANSIConstants.*;
import static org.junit.Assert.*;

public class BoldRedCompositeConverterTest {

    /**
     * A very small {@link Converter} implementation that simply returns a constant string.
     */
    private static class ConstantConverter<E> extends Converter<E> {
        private final String value;

        ConstantConverter(String value) {
            this.value = value;
        }

        @Override
        public String convert(E event) {
            return value;
        }
    }

    /**
     * Helper to invoke the protected {@code getForegroundColorCode} method via reflection.
     */
    private static <E> String invokeGetForegroundColorCode(BoldRedCompositeConverter<E> converter, E event) throws Exception {
        Method m = BoldRedCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
        m.setAccessible(true);
        return (String) m.invoke(converter, event);
    }

    @Test
    public void testGetForegroundColorCode_returnsBoldRed() throws Exception {
        BoldRedCompositeConverter<Object> converter = new BoldRedCompositeConverter<>();
        String code = invokeGetForegroundColorCode(converter, new Object());
        assertEquals("Foreground color code must be BOLD + RED_FG", BOLD + RED_FG, code);
    }

    @Test
    public void testConvert_wrapsChildOutputWithAnsiCodes() {
        // arrange
        BoldRedCompositeConverter<Object> converter = new BoldRedCompositeConverter<>();
        String childMessage = "Hello‑World";
        ConstantConverter<Object> child = new ConstantConverter<>(childMessage);
        converter.setChildConverter(child);

        // act
        String result = converter.convert(new Object());

        // assert
        assertNotNull("Result must not be null when a child converter is present", result);
        // the result should start with the bold‑red prefix
        assertTrue("Result should start with the bold‑red prefix",
                result.startsWith(BOLD + RED_FG));
        // the result should contain the original child output
        assertTrue("Result should contain the child output",
                result.contains(childMessage));
        // if the library defines a reset/default code, it should appear at the end.
        // Many ANSI implementations end with the reset code; we check for its presence
        // but do not fail the test if it is absent (different library versions).
        if (DEFAULT != null && !DEFAULT.isEmpty()) {
            assertTrue("Result should end with the default reset code",
                    result.endsWith(DEFAULT));
        }
    }

    @Test
    public void testConvert_withEmptyChildOutput() {
        BoldRedCompositeConverter<Object> converter = new BoldRedCompositeConverter<>();
        ConstantConverter<Object> child = new ConstantConverter<>("");
        converter.setChildConverter(child);

        String result = converter.convert(new Object());

        assertNotNull(result);
        // prefix must still be present
        assertTrue(result.startsWith(BOLD + RED_FG));
        // the payload part should be empty
        String payload = result.substring(BOLD.length() + RED_FG.length(),
                result.length() - (DEFAULT != null ? DEFAULT.length() : 0));
        assertEquals("Payload should be empty when child returns empty string", "", payload);
    }

    @Test
    public void testConvert_withoutChildConverter_returnsNull() {
        BoldRedCompositeConverter<Object> converter = new BoldRedCompositeConverter<>();
        // No child converter is set
        String result = converter.convert(new Object());
        // The base implementation returns null when there is no child
        assertNull("When no child converter is set, convert() should return null", result);
    }

    @Test
    public void testTransform_isAppliedThroughConvert() throws Exception {
        // This test verifies that the protected transform method (in the superclass)
        // is invoked by convert() and that it uses the foreground colour code.
        BoldRedCompositeConverter<Object> converter = new BoldRedCompositeConverter<>();
        ConstantConverter<Object> child = new ConstantConverter<>("payload");
        converter.setChildConverter(child);

        // Use reflection to call the protected transform method directly
        Method transformMethod = CompositeConverter.class.getDeclaredMethod("transform", Object.class, String.class);
        transformMethod.setAccessible(true);
        String transformed = (String) transformMethod.invoke(converter, new Object(), "payload");

        assertNotNull(transformed);
        assertTrue(transformed.startsWith(BOLD + RED_FG));
        assertTrue(transformed.contains("payload"));
        if (DEFAULT != null && !DEFAULT.isEmpty()) {
            assertTrue(transformed.endsWith(DEFAULT));
        }
    }
}
