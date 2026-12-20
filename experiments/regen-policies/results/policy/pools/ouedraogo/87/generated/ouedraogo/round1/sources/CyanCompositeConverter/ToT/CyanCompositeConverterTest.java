package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.color.CyanCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class CyanCompositeConverterTest {

    private static final String CHILD_OUTPUT = "child-output";

    private CyanCompositeConverter<Object> cyanConverter;
    private DummyConverter<Object> dummyChild;

    /** A minimal {@link Converter} implementation that simply returns a constant string. */
    private static class DummyConverter<E> extends Converter<E> {
        @Override
        public String convert(E event) {
            return CHILD_OUTPUT;
        }

        @Override
        public void write(StringBuilder buf, E event) {
            buf.append(convert(event));
        }
    }

    @Before
    public void setUp() {
        cyanConverter = new CyanCompositeConverter<>();
        dummyChild = new DummyConverter<>();
        cyanConverter.setChildConverter(dummyChild);
        // Most converters expect to be started before use.
        cyanConverter.start();
    }

    /**
     * Verifies that the protected {@code getForegroundColorCode} method returns the
     * cyan ANSI escape code defined in {@link ANSIConstants}.
     */
    @Test
    public void testGetForegroundColorCode_returnsCyanConstant() throws Exception {
        // Use reflection to access the protected method.
        Method method = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);
        String colorCode = (String) method.invoke(cyanConverter, (Object) null);
        assertEquals("Foreground color code must match ANSIConstants.CYAN_FG",
                ANSIConstants.CYAN_FG, colorCode);
    }

    /**
     * The {@code convert} method should delegate to the child converter and wrap the
     * resulting text with the cyan foreground ANSI escape code. The exact reset code
     * is implementation‑dependent; we therefore only assert that the result
     * <ul>
     *   <li>starts with the cyan code,</li>
     *   <li>contains the child's original output, and</li>
     *   <li>does not contain any unexpected nulls.</li>
     * </ul>
     */
    @Test
    public void testConvert_wrapsChildOutputWithCyanCode() {
        String result = cyanConverter.convert(null);
        assertNotNull("Result must not be null", result);
        assertTrue("Result should start with the cyan ANSI code",
                result.startsWith(ANSIConstants.CYAN_FG));
        assertTrue("Result should contain the child converter output",
                result.contains(CHILD_OUTPUT));
    }

    /**
     * When no child converter is set, {@code convert} should gracefully handle the
     * situation without throwing a {@link NullPointerException}. The expected
     * behaviour of the upstream library is to return {@code null} (or an empty
     * string). We assert that no exception is thrown and that the return value is
     * either {@code null} or empty.
     */
    @Test
    public void testConvert_withoutChildConverter_isGraceful() {
        CyanCompositeConverter<Object> converterWithoutChild = new CyanCompositeConverter<>();
        converterWithoutChild.start(); // start the converter even though it has no child
        try {
            String result = converterWithoutChild.convert(null);
            // Accept both null and empty string as valid "graceful" outcomes.
            assertTrue("Result should be null or empty when no child is present",
                    result == null || result.isEmpty());
        } catch (Exception e) {
            fail("convert() should not throw when child converter is missing, but got: " + e);
        }
    }

    /**
     * When the child converter returns {@code null}, the cyan wrapper should still
     * prepend the cyan ANSI code and return a non‑null string (the colour code
     * alone). This guards against unexpected NPEs in downstream processing.
     */
    @Test
    public void testConvert_childReturnsNull_isHandled() {
        // Child that returns null
        Converter<Object> nullReturningChild = new Converter<Object>() {
            @Override
            public String convert(Object event) {
                return null;
            }

            @Override
            public void write(StringBuilder buf, Object event) {
                // Do nothing – mimics a null return.
            }
        };
        cyanConverter.setChildConverter(nullReturningChild);
        cyanConverter.start();

        String result = cyanConverter.convert(null);
        assertNotNull("Result must not be null even if child returns null", result);
        assertTrue("Result should start with the cyan ANSI code even when child is null",
                result.startsWith(ANSIConstants.CYAN_FG));
    }
}
