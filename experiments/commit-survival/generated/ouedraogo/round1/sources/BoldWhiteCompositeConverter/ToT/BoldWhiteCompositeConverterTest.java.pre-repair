package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Unit tests for {@link BoldWhiteCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Correct ANSI colour code generation via {@code getForegroundColorCode}</li>
 *   <li>Correct wrapping of input text via the protected {@code transform} method</li>
 *   <li>Behaviour of {@code convert} when no child converter is attached</li>
 *   <li>Lifecycle handling ({@code start}, {@code stop}, {@code isStarted})</li>
 *   <li>Edge cases such as {@code null} events and empty input strings</li>
 * </ul>
 *
 * No external mocking frameworks are used – only the real classes supplied by the
 * Logback core API are instantiated. Access to protected members is performed
 * through reflection, which is allowed because the members exist in the class
 * under test.
 */
public class BoldWhiteCompositeConverterTest {

    private BoldWhiteCompositeConverter<Object> converter;

    @Before
    public void setUp() {
        converter = new BoldWhiteCompositeConverter<>();
    }

    /**
     * Verify that the ANSI colour code returned by {@code getForegroundColorCode}
     * is exactly the concatenation of {@code BOLD} and {@code WHITE_FG}.
     */
    @Test
    public void testGetForegroundColorCode() throws Exception {
        // The method is protected – obtain it via reflection.
        Method getCodeMethod = BoldWhiteCompositeConverter.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        getCodeMethod.setAccessible(true);

        // Use a dummy event (null is acceptable because the implementation ignores it).
        String result = (String) getCodeMethod.invoke(converter, (Object) null);

        // Expected value is the static constants from ANSIConstants.
        String expected = ANSIConstants.BOLD + ANSIConstants.WHITE_FG;
        assertEquals("Foreground colour code should be BOLD + WHITE_FG", expected, result);
    }

    /**
     * Verify that {@code transform} correctly wraps the supplied text with the
     * ANSI colour codes returned by {@code getForegroundColorCode} and also
     * appends the reset code (ANSIConstants.DEFAULT).
     *
     * The expected format is:
     *   BOLD + WHITE_FG + <input> + ANSIConstants.DEFAULT
     */
    @Test
    public void testTransformWrapsInputWithAnsiCodes() throws Exception {
        Method transformMethod = BoldWhiteCompositeConverter.class
                .getDeclaredMethod("transform", Object.class, String.class);
        transformMethod.setAccessible(true);

        String input = "sample text";
        String transformed = (String) transformMethod.invoke(converter, (Object) "anyEvent", input);

        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.WHITE_FG;
        String expectedSuffix = ANSIConstants.DEFAULT; // reset code
        assertTrue("Transformed text should start with the colour prefix",
                transformed.startsWith(expectedPrefix));
        assertTrue("Transformed text should end with the reset suffix",
                transformed.endsWith(expectedSuffix));
        // Ensure the original payload appears unchanged between the codes.
        assertTrue("Transformed text should contain the original payload",
                transformed.contains(input));
    }

    /**
     * Edge case: {@code transform} with a {@code null} input string should still
     * return a non‑null string containing only the ANSI escape sequence (the
     * payload becomes the string "null").
     */
    @Test
    public void testTransformWithNullInput() throws Exception {
        Method transformMethod = BoldWhiteCompositeConverter.class
                .getDeclaredMethod("transform", Object.class, String.class);
        transformMethod.setAccessible(true);

        String transformed = (String) transformMethod.invoke(converter, (Object) null, null);

        assertNotNull("Transform result must never be null", transformed);
        // The payload part will be the string "null".
        assertTrue("Result should contain the string \"null\" as payload",
                transformed.contains("null"));
    }

    /**
     * Edge case: {@code transform} with an empty string should still produce the
     * colour codes surrounding an empty payload.
     */
    @Test
    public void testTransformWithEmptyString() throws Exception {
        Method transformMethod = BoldWhiteCompositeConverter.class
                .getDeclaredMethod("transform", Object.class, String.class);
        transformMethod.setAccessible(true);

        String transformed = (String) transformMethod.invoke(converter, new Object(), "");

        String expected = ANSIConstants.BOLD + ANSIConstants.WHITE_FG + "" + ANSIConstants.DEFAULT;
        assertEquals("Empty payload should be wrapped only by the ANSI codes", expected, transformed);
    }

    /**
     * Ensure that {@code convert} returns {@code null} when no child converter
     * has been attached. This is the default behaviour of {@link CompositeConverter}
     * when {@code getChildConverter()} is {@code null}.
     */
    @Test
    public void testConvertWithoutChildConverterReturnsNull() {
        // No child converter is set.
        String result = converter.convert(new Object());
        assertNull("convert() should return null when child converter is absent", result);
    }

    /**
     * Verify the lifecycle methods work as expected: after {@code start()} the
     * converter reports {@code isStarted()==true}; after {@code stop()} it reports
     * {@code false}.
     */
    @Test
    public void testLifecycleStartStop() {
        assertFalse("Initially the converter must not be started", converter.isStarted());

        converter.start();
        assertTrue("After start() the converter must be started", converter.isStarted());

        converter.stop();
        assertFalse("After stop() the converter must not be started", converter.isStarted());
    }
}
