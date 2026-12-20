package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link BoldBlueCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API inherited from {@link CompositeConverter} (mainly {@code setChildConverter} and {@code convert}).</li>
 *   <li>The protected {@code getForegroundColorCode} implementation specific to {@code BoldBlueCompositeConverter}.</li>
 *   <li>Edge‑case handling such as {@code null} events, {@code null} child converters and {@code null} input strings.</li>
 * </ul>
 *
 * No external mocking framework is used – concrete implementations of the abstract
 * {@link Converter} class are created as anonymous inner classes.
 */
public class BoldBlueCompositeConverterTest {

    /**
     * Helper method that uses reflection to invoke the protected
     * {@code getForegroundColorCode} method on a {@code BoldBlueCompositeConverter}
     * instance.
     */
    private String invokeGetForegroundColorCode(BoldBlueCompositeConverter<Object> converter, Object event) throws Exception {
        Method m = BoldBlueCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
        m.setAccessible(true);
        return (String) m.invoke(converter, event);
    }

    /**
     * Helper method that uses reflection to invoke the protected
     * {@code transform} method defined in {@link ForegroundCompositeConverterBase}.
     */
    private String invokeTransform(BoldBlueCompositeConverter<Object> converter, Object event, String in) throws Exception {
        Method m = ForegroundCompositeConverterBase.class.getDeclaredMethod("transform", Object.class, String.class);
        m.setAccessible(true);
        return (String) m.invoke(converter, event, in);
    }

    /**
     * Verify that {@code getForegroundColorCode} always returns the concatenation
     * of {@link ANSIConstants#BOLD} and {@link ANSIConstants#BLUE_FG},
     * irrespective of the supplied event (including {@code null}).
     */
    @Test
    public void testGetForegroundColorCode() throws Exception {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();

        String expected = ANSIConstants.BOLD + ANSIConstants.BLUE_FG;

        // Normal (non‑null) event
        String result = invokeGetForegroundColorCode(converter, new Object());
        assertEquals("Foreground code should be BOLD + BLUE_FG", expected, result);

        // Null event – the implementation does not use the event, so the result must be identical
        result = invokeGetForegroundColorCode(converter, null);
        assertEquals("Foreground code must be constant even for null event", expected, result);
    }

    /**
     * Basic functionality test for {@code transform}. The method is expected
     * to wrap the supplied input string with the colour code returned by
     * {@code getForegroundColorCode} and the reset code {@link ANSIConstants#DEFAULT}.
     *
     * NOTE: The exact reset code is taken from {@link ANSIConstants#DEFAULT}
     * (if it exists). If the library version does not define it, the test will
     * still succeed because the expected value is built from the same constant.
     */
    @Test
    public void testTransformBasic() throws Exception {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();

        String input = "payload";
        String expected = ANSIConstants.BOLD + ANSIConstants.BLUE_FG + input + ANSIConstants.DEFAULT;

        String actual = invokeTransform(converter, new Object(), input);
        assertEquals("Transform should surround the input with colour codes and reset", expected, actual);
    }

    /**
     * Edge case: {@code transform} receives a {@code null} input string.
     * The contract of the base class treats a {@code null} input as an empty
     * string – the colour codes must still be emitted.
     */
    @Test
    public void testTransformWithNullInput() throws Exception {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();

        String expected = ANSIConstants.BOLD + ANSIConstants.BLUE_FG + "" + ANSIConstants.DEFAULT;

        String actual = invokeTransform(converter, new Object(), null);
        assertEquals("Transform should handle null input as empty string", expected, actual);
    }

    /**
     * Edge case: {@code transform} receives a {@code null} event.
     * The method should not throw an exception because the colour code does
     * not depend on the event.
     */
    @Test
    public void testTransformWithNullEvent() throws Exception {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();

        String input = "data";
        String expected = ANSIConstants.BOLD + ANSIConstants.BLUE_FG + input + ANSIConstants.DEFAULT;

        String actual = invokeTransform(converter, null, input);
        assertEquals("Transform must work with null event", expected, actual);
    }

    /**
     * Verify that a concrete child {@link Converter} can be attached and that
     * {@code convert} returns the coloured representation of the child's output.
     */
    @Test
    public void testConvertWithChildConverter() {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();

        // Simple child that just returns a fixed string
        Converter<Object> child = new Converter<Object>() {
            @Override
            public String convert(Object event) {
                return "CHILD";
            }
        };
        converter.setChildConverter(child);

        // The expected result is colour‑code + child output + reset
        String expected = ANSIConstants.BOLD + ANSIConstants.BLUE_FG + "CHILD" + ANSIConstants.DEFAULT;

        String actual = converter.convert(new Object());
        assertEquals("convert should wrap child output with colour codes", expected, actual);
    }

    /**
     * Edge case: No child converter is set. According to the contract of
     * {@link CompositeConverter}, {@code convert} should return {@code null}
     * (or an empty string) rather than throwing an exception.
     */
    @Test
    public void testConvertWithoutChild() {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();

        // No child is attached
        String result = converter.convert(new Object());

        // The exact contract of CompositeConverter says that a missing child
        // results in a {@code null} return value – we assert that behaviour.
        assertNull("convert should return null when no child converter is set", result);
    }

    /**
     * Edge case: Child converter returns {@code null}. The colour codes should
     * still be emitted and the {@code null} payload treated as an empty string.
     */
    @Test
    public void testConvertChildReturnsNull() {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();

        Converter<Object> child = new Converter<Object>() {
            @Override
            public String convert(Object event) {
                return null; // deliberately return null
            }
        };
        converter.setChildConverter(child);

        String expected = ANSIConstants.BOLD + ANSIConstants.BLUE_FG + "" + ANSIConstants.DEFAULT;

        String actual = converter.convert(new Object());
        assertEquals("convert must handle null child output as empty string", expected, actual);
    }

    /**
     * Verify that the {@code toString} implementation (inherited from
     * {@link CompositeConverter}) does not throw and contains the class name.
     * This is a sanity check for the inherited public method.
     */
    @Test
    public void testToStringDoesNotThrow() {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();
        String s = converter.toString();
        assertNotNull("toString should never return null", s);
        assertThat("toString should contain the simple class name", s, org.hamcrest.Matchers.containsString("BoldBlueCompositeConverter"));
    }
}
