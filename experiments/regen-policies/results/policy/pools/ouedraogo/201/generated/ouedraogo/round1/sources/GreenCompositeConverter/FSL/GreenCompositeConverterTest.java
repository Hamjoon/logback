package ch.qos.logback.core.pattern.color;
import ch.qos.logback.core.pattern.CompositeConverter;


import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class GreenCompositeConverterTest {

    /**
     * Helper subclass that exposes the protected {@code getForegroundColorCode}
     * method for direct testing.
     */
    private static class ExposedGreenCompositeConverter<E> extends GreenCompositeConverter<E> {
        public String exposeGetForegroundColorCode(E event) {
            return super.getForegroundColorCode(event);
        }

        public String exposeTransform(E event, String in) {
            // The {@code transform} method is protected in the superclass hierarchy.
            // We simply delegate to the inherited implementation.
            return super.transform(event, in);
        }
    }

    /**
     * Simple {@link Converter} implementation that returns a fixed string.
     */
    private static class FixedStringConverter<E> extends Converter<E> {
        private final String value;

        FixedStringConverter(String value) {
            this.value = value;
        }

        @Override
        public String convert(E event) {
            return value;
        }
    }

    @Test
    public void testGetForegroundColorCode_returnsGreenConstant() {
        ExposedGreenCompositeConverter<Object> converter = new ExposedGreenCompositeConverter<>();
        String code = converter.exposeGetForegroundColorCode(new Object());
        assertEquals("The foreground color code should be the GREEN constant",
                ANSIConstants.GREEN_FG, code);
    }

    @Test
    public void testTransform_wrapsInputWithGreenAndResetCodes() {
        ExposedGreenCompositeConverter<Object> converter = new ExposedGreenCompositeConverter<>();
        String original = "payload";
        String transformed = converter.exposeTransform(new Object(), original);

        // The transformed string must start with the green foreground code,
        // contain the original payload, and end with the reset code (or default foreground).
        assertTrue("Transformed string should start with GREEN_FG",
                transformed.startsWith(ANSIConstants.GREEN_FG));
        assertTrue("Transformed string should contain the original payload",
                transformed.contains(original));
        // The reset code is defined as ANSIConstants.DEFAULT_FG in Logback; fall back to RESET if not present.
        String resetCode = null;
        try {
            resetCode = (String) ANSIConstants.class.getField("DEFAULT_FG").get(null);
        } catch (NoSuchFieldException | IllegalAccessException ignored) {
            // If DEFAULT_FG does not exist, use the generic reset code.
            resetCode = ANSIConstants.DEFAULT_FG; // ANSIConstants typically defines DEFAULT_FG as the reset.
        }
        assertTrue("Transformed string should end with the reset/default code",
                transformed.endsWith(resetCode));
    }

    @Test
    public void testConvert_withChildConverter_returnsColoredOutput() {
        GreenCompositeConverter<Object> converter = new GreenCompositeConverter<>();
        FixedStringConverter<Object> child = new FixedStringConverter<>("hello world");
        converter.setChildConverter(child);

        String result = converter.convert(new Object());

        assertNotNull("Result should not be null when a child converter is present", result);
        assertTrue("Result should contain the original child output", result.contains("hello world"));
        assertTrue("Result should start with the green ANSI code", result.startsWith(ANSIConstants.GREEN_FG));

        // Verify that the string ends with the reset/default code.
        String resetCode = null;
        try {
            resetCode = (String) ANSIConstants.class.getField("DEFAULT_FG").get(null);
        } catch (NoSuchFieldException | IllegalAccessException ignored) {
            resetCode = ANSIConstants.DEFAULT_FG;
        }
        assertTrue("Result should end with the reset/default ANSI code", result.endsWith(resetCode));
    }

    @Test
    public void testConvert_withoutChildConverter_returnsNull() {
        GreenCompositeConverter<Object> converter = new GreenCompositeConverter<>();
        // Explicitly ensure no child is set.
        converter.setChildConverter(null);

        String result = converter.convert(new Object());

        assertNull("When no child converter is set, convert() should return null", result);
    }

    @Test
    public void testTransformViaReflection_matchesDirectCall() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        GreenCompositeConverter<Object> converter = new GreenCompositeConverter<>();
        // Use reflection to invoke the protected transform method.
        Method transformMethod = CompositeConverter.class.getDeclaredMethod("transform", Object.class, String.class);
        transformMethod.setAccessible(true);
        String payload = "reflective";
        String reflectedResult = (String) transformMethod.invoke(converter, new Object(), payload);
        String directResult = converter.transform(new Object(), payload);

        assertEquals("Result obtained via reflection should match direct call", directResult, reflectedResult);
        assertTrue("Result should be wrapped with green ANSI code", reflectedResult.startsWith(ANSIConstants.GREEN_FG));
    }
}
