package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.color.BoldCyanCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * JUnit‑4 tests for {@link BoldCyanCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>exposure of the protected {@code getForegroundColorCode} method</li>
 *   <li>normal conversion – child output should be wrapped with the bold‑cyan ANSI prefix</li>
 *   <li>edge cases such as a {@code null} child converter, a child that returns {@code null},
 *       and invoking {@code convert} before the converter is started.</li>
 * </ul>
 */
public class BoldCyanCompositeConverterTest {

    /**
     * Helper converter used in the tests. It simply returns the string supplied at construction
     * time (or {@code null} if that was the supplied value).
     */
    private static class StubConverter<E> extends Converter<E> {
        private final String result;

        StubConverter(String result) {
            this.result = result;
        }

        @Override
        public String convert(E event) {
            return result;
        }
    }

    /**
     * ----------------------------------------------------------------------
     * 1. Verify that the protected method {@code getForegroundColorCode}
     *    returns the expected concatenation of the ANSI constants.
     * ----------------------------------------------------------------------
     */
    @Test
    public void testGetForegroundColorCode_returnsBoldCyan() throws Exception {
        BoldCyanCompositeConverter<Object> converter = new BoldCyanCompositeConverter<>();

        // Use reflection to access the protected method.
        Method method = BoldCyanCompositeConverter.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);
        String colorCode = (String) method.invoke(converter, new Object());

        assertEquals("The ANSI prefix must be BOLD + CYAN_FG",
                ANSIConstants.BOLD + ANSIConstants.CYAN_FG, colorCode);
    }

    /**
     * ----------------------------------------------------------------------
     * 2. Normal conversion – a child converter that returns a non‑null string
     *    should be wrapped with the bold‑cyan ANSI prefix.
     * ----------------------------------------------------------------------
     */
    @Test
    public void testConvert_wrapsChildOutputWithBoldCyan() {
        BoldCyanCompositeConverter<Object> converter = new BoldCyanCompositeConverter<>();
        converter.setChildConverter(new StubConverter<>("payload"));
        converter.start(); // LifeCycle start

        String result = converter.convert(new Object());

        // Expected format: <BOLD><CYAN>payload
        assertNotNull("Result should never be null", result);
        assertTrue("Result must start with the ANSI bold‑cyan prefix",
                result.startsWith(ANSIConstants.BOLD + ANSIConstants.CYAN_FG));
        assertTrue("Result must contain the child output",
                result.contains("payload"));
    }

    /**
     * ----------------------------------------------------------------------
     * 3. Edge case – the child converter is {@code null}.
     *    The implementation in the super‑class should handle this gracefully
     *    (i.e. no {@link NullPointerException} is thrown) and simply return the
     *    colour code without any payload.
     * ----------------------------------------------------------------------
     */
    @Test
    public void testConvert_withNullChild_returnsOnlyColorCode() {
        BoldCyanCompositeConverter<Object> converter = new BoldCyanCompositeConverter<>();
        // explicitly leave child converter as null
        converter.start();

        String result = converter.convert(new Object());

        assertNotNull("Result should not be null even when child is null", result);
        assertEquals("When there is no child, only the colour code should be returned",
                ANSIConstants.BOLD + ANSIConstants.CYAN_FG, result);
    }

    /**
     * ----------------------------------------------------------------------
     * 4. Edge case – child converter returns {@code null}.
     *    The expected behaviour is that the colour code is still emitted,
     *    but no payload is appended.
     * ----------------------------------------------------------------------
     */
    @Test
    public void testConvert_childReturnsNull_returnsOnlyColorCode() {
        BoldCyanCompositeConverter<Object> converter = new BoldCyanCompositeConverter<>();
        converter.setChildConverter(new StubConverter<>(null));
        converter.start();

        String result = converter.convert(new Object());

        assertNotNull("Result should not be null when child returns null", result);
        assertEquals("When child returns null, only the colour code should be emitted",
                ANSIConstants.BOLD + ANSIConstants.CYAN_FG, result);
    }

    /**
     * ----------------------------------------------------------------------
     * 5. Edge case – invoking {@code convert} before the converter has been
     *    started. According to the {@link LifeCycle} contract the converter
     *    should behave as a no‑op and return {@code null}.
     * ----------------------------------------------------------------------
     */
    @Test
    public void testConvert_beforeStart_returnsNull() {
        BoldCyanCompositeConverter<Object> converter = new BoldCyanCompositeConverter<>();
        converter.setChildConverter(new StubConverter<>("any"));

        // Do NOT call start()
        String result = converter.convert(new Object());

        assertNull("convert() should return null when the converter is not started", result);
    }

    /**
     * ----------------------------------------------------------------------
     * 6. Verify that the {@code toString()} implementation (inherited from
     *    {@link CompositeConverter}) does not throw and contains the class name.
     * ----------------------------------------------------------------------
     */
    @Test
    public void testToString_containsClassName() {
        BoldCyanCompositeConverter<Object> converter = new BoldCyanCompositeConverter<>();
        String description = converter.toString();

        assertNotNull("toString() must not return null", description);
        assertTrue("toString() should contain the simple class name",
                description.contains(BoldCyanCompositeConverter.class.getSimpleName()));
    }
}
