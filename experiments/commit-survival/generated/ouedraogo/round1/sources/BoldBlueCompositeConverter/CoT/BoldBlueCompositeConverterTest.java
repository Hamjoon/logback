package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.color.BoldBlueCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link BoldBlueCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API inherited from {@link CompositeConverter} and {@link ForegroundCompositeConverterBase}.</li>
 *   <li>The protected {@code getForegroundColorCode} implementation.</li>
 *   <li>Normal conversion flow with a child converter.</li>
 *   <li>Edge cases such as {@code null} child converter, {@code null} event and empty child output.</li>
 * </ul>
 */
public class BoldBlueCompositeConverterTest {

    /**
     * Simple concrete {@link Converter} that returns a constant string.
     */
    private static class ConstantStringConverter extends Converter<Object> {
        private final String value;

        ConstantStringConverter(String value) {
            this.value = value;
        }

        @Override
        public String convert(Object event) {
            return value;
        }
    }

    /**
     * Verify that the protected {@code getForegroundColorCode} method returns the expected ANSI code
     * (bold + blue foreground).
     */
    @Test
    public void testGetForegroundColorCode() {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();
        // The method is protected; we can invoke it via reflection.
        try {
            java.lang.reflect.Method m = BoldBlueCompositeConverter.class
                    .getDeclaredMethod("getForegroundColorCode", Object.class);
            m.setAccessible(true);
            String result = (String) m.invoke(converter, new Object());
            assertEquals("Foreground colour code should be BOLD + BLUE_FG",
                    ANSIConstants.BOLD + ANSIConstants.BLUE_FG, result);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    /**
     * Normal conversion: a child converter returns a non‑null string.
     * Expected result: BOLD + BLUE_FG + child output + ANSI reset code.
     */
    @Test
    public void testConvertWithChildConverter() {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();

        // child that returns "hello"
        ConstantStringConverter child = new ConstantStringConverter("hello");
        converter.setChildConverter(child);

        String result = converter.convert(new Object());

        String expected = ANSIConstants.BOLD + ANSIConstants.BLUE_FG + "hello" + ANSIConstants.DEFAULT;
        assertEquals("Converted output should be wrapped in bold blue ANSI codes", expected, result);
    }

    /**
     * Edge case: child converter returns {@code null}.
     * The base class treats a {@code null} child output as an empty string,
     * therefore the result should be just the colour codes with no payload.
     */
    @Test
    public void testConvertWhenChildReturnsNull() {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();

        ConstantStringConverter child = new ConstantStringConverter(null);
        converter.setChildConverter(child);

        String result = converter.convert(new Object());

        String expected = ANSIConstants.BOLD + ANSIConstants.BLUE_FG + ANSIConstants.DEFAULT;
        assertEquals("When child returns null, only colour codes should be present", expected, result);
    }

    /**
     * Edge case: child converter returns an empty string.
     */
    @Test
    public void testConvertWhenChildReturnsEmptyString() {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();

        ConstantStringConverter child = new ConstantStringConverter("");
        converter.setChildConverter(child);

        String result = converter.convert(new Object());

        String expected = ANSIConstants.BOLD + ANSIConstants.BLUE_FG + "" + ANSIConstants.DEFAULT;
        assertEquals("Empty child output should still be wrapped by colour codes", expected, result);
    }

    /**
     * Edge case: no child converter is set.
     * According to the contract of {@link CompositeConverter}, if the child is {@code null}
     * the {@code convert} method should return {@code null}.
     */
    @Test
    public void testConvertWithoutChildConverter() {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();
        // Do NOT set a child converter.
        String result = converter.convert(new Object());
        assertNull("Convert should return null when no child converter is set", result);
    }

    /**
     * Edge case: passing a {@code null} event to {@code convert}.
     * The child converter receives the same {@code null} event.
     * The expected behaviour is that the colour codes are still applied to the child output.
     */
    @Test
    public void testConvertWithNullEvent() {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();

        ConstantStringConverter child = new ConstantStringConverter("payload");
        converter.setChildConverter(child);

        String result = converter.convert(null);

        String expected = ANSIConstants.BOLD + ANSIConstants.BLUE_FG + "payload" + ANSIConstants.DEFAULT;
        assertEquals("Null event should not break conversion", expected, result);
    }

    /**
     * Verify that {@code getChildConverter} returns the object previously set with {@code setChildConverter}.
     */
    @Test
    public void testChildConverterGetterSetter() {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();

        ConstantStringConverter child = new ConstantStringConverter("x");
        converter.setChildConverter(child);

        assertSame("Getter should return the same instance set via setter", child, converter.getChildConverter());
    }

    /**
     * Verify that {@code toString} returns a non‑null, non‑empty description.
     * The exact format is not specified, but it must contain the class name.
     */
    @Test
    public void testToStringNotEmpty() {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();
        String description = converter.toString();
        assertNotNull("toString must not return null", description);
        assertTrue("toString should contain class name",
                description.contains(BoldBlueCompositeConverter.class.getSimpleName()));
    }
}
