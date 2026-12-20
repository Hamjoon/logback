package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.*;
import ch.qos.logback.core.pattern.Converter;

/**
 * Comprehensive JUnit‑4 test suite for {@link GreenCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Verification that the foreground colour code supplied by the
 *       converter is the expected ANSI green constant.</li>
 *   <li>Normal operation of {@code convert(..)} – the child converter’s
 *       output must be wrapped with the green colour code.</li>
 *   <li>Edge cases such as empty payloads, {@code null} events and the
 *       situation where no child converter has been supplied.</li>
 *   <li>Lifecycle handling (start/stop) inherited from {@link DynamicConverter}.</li>
 * </ul>
 *
 * No external mocking frameworks are used; a tiny concrete
 * {@link Converter} implementation is created locally to act as the child
 * converter.
 */
public class GreenCompositeConverterTest {

    /** Simple concrete Converter that always returns a predefined string. */
    private static class SimpleConverter extends Converter<Object> {
        private final String result;

        SimpleConverter(String result) {
            this.result = result;
        }

        @Override
        public String convert(Object event) {
            return result;
        }
    }

    /**
     * The protected {@code getForegroundColorCode(..)} method is the only
     * behaviour that GreenCompositeConverter adds.  Because it is protected we
     * reach it via reflection.
     */
    @Test
    public void testForegroundColorCodeIsGreen() throws Exception {
        GreenCompositeConverter<Object> gc = new GreenCompositeConverter<>();

        // Access the protected method defined in ForegroundCompositeConverterBase
        java.lang.reflect.Method method =
                ForegroundCompositeConverterBase.class
                        .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);

        String colourCode = (String) method.invoke(gc, new Object());
        assertEquals("Foreground colour code should be the ANSI green constant",
                ANSIConstants.GREEN_FG, colourCode);
    }

    /**
     * Normal case – the child converter returns a non‑empty string.  The result
     * must start with the green colour code and contain the original payload.
     */
    @Test
    public void testConvertWrapsChildOutputWithGreenCode() {
        GreenCompositeConverter<Object> gc = new GreenCompositeConverter<>();
        gc.setChildConverter(new SimpleConverter("hello world"));

        String result = gc.convert(new Object());

        assertNotNull("Result must not be null", result);
        assertTrue("Result must start with the green ANSI code",
                result.startsWith(ANSIConstants.GREEN_FG));
        assertTrue("Result must contain the original child output",
                result.contains("hello world"));
    }

    /**
     * Edge case – child converter returns an empty string.  The converter should
     * still emit the colour codes (the exact reset code is implementation
     * dependent, therefore we only check the prefix and that the string is
     * at least as long as the colour code).
     */
    @Test
    public void testConvertWithEmptyChildOutput() {
        GreenCompositeConverter<Object> gc = new GreenCompositeConverter<>();
        gc.setChildConverter(new SimpleConverter(""));

        String result = gc.convert(new Object());

        assertNotNull("Result must not be null", result);
        assertTrue("Result must start with the green ANSI code",
                result.startsWith(ANSIConstants.GREEN_FG));
        assertTrue("Result length must be at least the length of the colour code",
                result.length() >= ANSIConstants.GREEN_FG.length());
    }

    /**
     * Edge case – no child converter has been set.  According to the contract
     * of {@link CompositeConverter}, a {@code NullPointerException} is expected
     * when {@code convert(..)} attempts to delegate to a missing child.
     */
    @Test(expected = NullPointerException.class)
    public void testConvertWithoutChildThrowsNPE() {
        GreenCompositeConverter<Object> gc = new GreenCompositeConverter<>();
        // No child converter assigned
        gc.convert(new Object());
    }

    /**
     * Edge case – the event supplied to {@code convert(..)} is {@code null}.
     * The implementation should not throw; the child converter in this test
     * does not depend on the event, so the colour wrapping must still occur.
     */
    @Test
    public void testConvertWithNullEventDoesNotThrow() {
        GreenCompositeConverter<Object> gc = new GreenCompositeConverter<>();
        gc.setChildConverter(new SimpleConverter("payload"));

        String result = gc.convert(null);

        assertNotNull("Result must not be null even for a null event", result);
        assertTrue("Result must start with the green ANSI code",
                result.startsWith(ANSIConstants.GREEN_FG));
        assertTrue("Result must contain the child payload",
                result.contains("payload"));
    }

    /**
     * Verify that the lifecycle methods inherited from {@link DynamicConverter}
     * behave as expected.
     */
    @Test
    public void testLifecycleStartStop() {
        GreenCompositeConverter<Object> gc = new GreenCompositeConverter<>();

        gc.start();
        assertTrue("Converter should report started after start()", gc.isStarted());

        gc.stop();
        assertFalse("Converter should report not started after stop()", gc.isStarted());
    }
}
