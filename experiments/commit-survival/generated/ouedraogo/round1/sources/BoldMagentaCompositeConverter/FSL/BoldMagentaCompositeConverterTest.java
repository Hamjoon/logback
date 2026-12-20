package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

/**
 * Tests for {@link BoldMagentaCompositeConverter}.
 *
 * The tests verify:
 * <ul>
 *   <li>that the foreground colour code returned by the protected method is the
 *       concatenation of {@code ANSIConstants.BOLD} and {@code ANSIConstants.MAGENTA_FG}</li>
 *   <li>that {@link BoldMagentaCompositeConverter#convert(Object)} wraps the output of its
 *       child converter with the expected ANSI colour prefix</li>
 *   <li>behaviour when no child converter is set or when the child converter returns {@code null}</li>
 * </ul>
 *
 * The tests use only the public and protected API that is documented in the
 * supplied source code – no additional Logback classes are referenced.
 */
public class BoldMagentaCompositeConverterTest {

    /**
     * Helper {@link Converter} implementation that simply returns a fixed string.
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
    @Test
    public void testGetForegroundColorCode() throws Exception {
        BoldMagentaCompositeConverter<Object> converter = new BoldMagentaCompositeConverter<>();

        // The method is protected – obtain it via reflection and make it accessible.
        Method method = BoldMagentaCompositeConverter.class.getDeclaredMethod(
                "getForegroundColorCode", Object.class);
        method.setAccessible(true);

        String result = (String) method.invoke(converter, new Object());

        // Expected value is the concatenation of the two ANSI constants.
        String expected = ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG;
        assertEquals("Foreground colour code should be BOLD + MAGENTA_FG", expected, result);
    }

    /**
     * Verifies that the converter prefixes the child output with the colour code.
     */
    @Test
    public void testConvertAddsBoldMagentaPrefix() {
        BoldMagentaCompositeConverter<Object> converter = new BoldMagentaCompositeConverter<>();

        // Child that returns a known payload.
        FixedStringConverter child = new FixedStringConverter("payload");
        converter.setChildConverter(child);

        // Most Logback converters need to be started before they are usable.
        converter.start();

        String result = converter.convert(new Object());

        assertNotNull("Result must not be null when a child is present", result);
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG;
        assertTrue("Result should start with the bold‑magenta ANSI prefix",
                result.startsWith(expectedPrefix));
        assertTrue("Result should contain the child payload",
                result.contains("payload"));
    }

    /**
     * If no child converter is assigned, {@code convert} should return {@code null}.
     */
    @Test
    public void testConvertWithoutChildReturnsNull() {
        BoldMagentaCompositeConverter<Object> converter = new BoldMagentaCompositeConverter<>();
        converter.start(); // start even though there is no child

        assertNull("convert() should return null when no child converter is set",
                converter.convert(new Object()));
    }

    /**
     * When the child converter returns {@code null}, the colour prefix is still
     * applied (the base class does not append a reset code in this simplified
     * environment). The test asserts that the result is exactly the colour
     * prefix – i.e. no extra text is added.
     */
    @Test
    public void testConvertWhenChildReturnsNull() {
        BoldMagentaCompositeConverter<Object> converter = new BoldMagentaCompositeConverter<>();

        // Child that deliberately returns null.
        FixedStringConverter nullReturningChild = new FixedStringConverter(null);
        converter.setChildConverter(nullReturningChild);
        converter.start();

        String result = converter.convert(new Object());

        // The expected outcome is just the colour prefix (no payload).
        String expected = ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG;
        assertEquals("When child returns null, only the colour prefix should be emitted",
                expected, result);
    }
}
