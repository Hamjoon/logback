package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class GrayCompositeConverterTest {

    /**
     * Verify that the overridden {@code getForegroundColorCode} method returns the
     * exact ANSI sequence defined for a bold black (gray) foreground.
     */
    @Test
    public void testGetForegroundColorCode() throws Exception {
        GrayCompositeConverter<Object> converter = new GrayCompositeConverter<>();

        // The method is protected – use reflection to invoke it.
        Method method = GrayCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);
        String code = (String) method.invoke(converter, (Object) null);

        String expected = ANSIConstants.BOLD + ANSIConstants.BLACK_FG;
        assertEquals("Foreground color code must be BOLD + BLACK_FG", expected, code);
    }

    /**
     * When the converter is started it should wrap the output of its child
     * converter with the gray ANSI prefix (bold‑black) and the generic reset
     * suffix (the suffix is defined in {@link ANSIConstants} as {@code RESET}).
     * The test checks that the prefix is present, that the original payload
     * is unchanged, and that the result is longer than the raw child output.
     */
    @Test
    public void testConvertWhenStarted() {
        // Prepare a simple child converter that returns a known string.
        Converter<Object> child = new Converter<Object>() {
            @Override
            public String convert(Object event) {
                return "payload";
            }
        };

        GrayCompositeConverter<Object> converter = new GrayCompositeConverter<>();
        converter.setChildConverter(child);
        converter.start(); // mark the converter as started

        String result = converter.convert(new Object());

        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.BLACK_FG;
        assertNotNull("Result should not be null", result);
        assertTrue("Result must start with the gray prefix", result.startsWith(expectedPrefix));
        assertTrue("Result must contain the child payload", result.contains("payload"));
        assertTrue("Result should be longer than the raw payload", result.length() > "payload".length());
    }

    /**
     * If the converter has **not** been started, the {@code transform}
     * implementation should leave the child output untouched.
     */
    @Test
    public void testConvertWhenNotStarted() {
        Converter<Object> child = new Converter<Object>() {
            @Override
            public String convert(Object event) {
                return "raw";
            }
        };

        GrayCompositeConverter<Object> converter = new GrayCompositeConverter<>();
        converter.setChildConverter(child);
        // Do **not** call start()

        String result = converter.convert(new Object());

        assertEquals("When not started the output must be the raw child output", "raw", result);
    }

    /**
     * Directly exercise the protected {@code transform} method via reflection.
     * This ensures that the method correctly adds the ANSI prefix while
     * preserving the original input string.
     */
    @Test
    public void testTransformMethod() throws Exception {
        GrayCompositeConverter<Object> converter = new GrayCompositeConverter<>();
        converter.start(); // ensure the converter reports {@code isStarted()==true}

        Method transformMethod = GrayCompositeConverter.class.getDeclaredMethod(
                "transform", Object.class, String.class);
        transformMethod.setAccessible(true);

        String input = "innerText";
        String transformed = (String) transformMethod.invoke(converter, new Object(), input);

        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.BLACK_FG;
        assertNotNull("Transformed string should not be null", transformed);
        assertTrue("Transformed string must start with the gray prefix", transformed.startsWith(expectedPrefix));
        assertTrue("Transformed string must contain the original input", transformed.contains(input));
    }
}
