package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.color.BoldBlueCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class BoldBlueCompositeConverterTest {

    /**
     * Helper that creates a fresh instance of the class under test.
     */
    private BoldBlueCompositeConverter<Object> createConverter() {
        return new BoldBlueCompositeConverter<>();
    }

    /**
     * Uses reflection to invoke the protected {@code getForegroundColorCode}
     * method. The method does not depend on the event instance, therefore a
     * {@code null} argument is sufficient for the test.
     */
    @Test
    public void getForegroundColorCode_returnsBoldBlue() throws Exception {
        BoldBlueCompositeConverter<Object> converter = createConverter();

        // Access the protected method via reflection
        Method method = BoldBlueCompositeConverter.class.getDeclaredMethod(
                "getForegroundColorCode", Object.class);
        method.setAccessible(true);

        String result = (String) method.invoke(converter, (Object) null);

        // The expected value is the concatenation of the bold and blue ANSI codes
        String expected = ANSIConstants.BOLD + ANSIConstants.BLUE_FG;
        assertEquals("Foreground color code should be bold + blue", expected, result);
    }

    /**
     * Verifies that the {@code transform} implementation (inherited from
     * {@link ForegroundCompositeConverterBase}) correctly wraps the supplied
     * text with the colour codes returned by {@code getForegroundColorCode}.
     *
     * Because {@code transform} is protected we also reach it via reflection.
     * The exact reset code used by the base class is not part of the public
     * contract, therefore the test asserts only the parts we can guarantee:
     *
     * <ul>
     *   <li>The result must start with the colour code (bold + blue).</li>
     *   <li>The original input text must appear exactly once in the result.</li>
     *   <li>The result must be longer than the raw input (i.e. colour codes were added).</li>
     * </ul>
     */
    @Test
    public void transform_wrapsInputWithBoldBlueCodes() throws Exception {
        BoldBlueCompositeConverter<Object> converter = createConverter();

        String raw = "sample-text";

        // Access the protected method via reflection
        Method transformMethod = BoldBlueCompositeConverter.class.getSuperclass()
                .getDeclaredMethod("transform", Object.class, String.class);
        transformMethod.setAccessible(true);

        String transformed = (String) transformMethod.invoke(converter, null, raw);

        // Verify that the colour prefix is present
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.BLUE_FG;
        assertTrue("Transformed string should start with the bold‑blue prefix",
                transformed.startsWith(expectedPrefix));

        // Verify that the original text is present exactly once
        int firstIdx = transformed.indexOf(raw);
        int lastIdx = transformed.lastIndexOf(raw);
        assertEquals("Original text should appear exactly once in the transformed output",
                firstIdx, lastIdx);
        assertTrue("Original text must be present in the transformed output", firstIdx >= 0);

        // The transformed string must be longer than the raw input (colour codes added)
        assertTrue("Transformed output should be longer than the raw input",
                transformed.length() > raw.length());
    }

    /**
     * The {@code convert} method of {@link CompositeConverter} delegates to the
     * child converter (if any) and then to {@code transform}. When no child
     * converter is set, the base implementation simply returns the result of
     * {@code transform} applied to an empty string. This test confirms that
     * behaviour does not throw an exception and that the colour codes are still
     * applied.
     */
    @Test
    public void convert_withoutChildConverter_returnsBoldBlueWrappedEmptyString() {
        BoldBlueCompositeConverter<Object> converter = createConverter();

        // No child converter is set; invoke convert directly
        String result = converter.convert(null);

        // The result must still contain the colour prefix
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.BLUE_FG;
        assertTrue("Result should start with the bold‑blue prefix even without a child",
                result.startsWith(expectedPrefix));

        // Since the input to transform is an empty string, the result should be
        // exactly the prefix followed by the reset code (if any). At a minimum,
        // the length must be greater than the prefix length.
        assertTrue("Result should be longer than just the prefix",
                result.length() > expectedPrefix.length());
    }

    /**
     * Verifies that the lifecycle methods inherited from {@link LifeCycle}
     * can be called without error. The concrete implementation in the
     * Logback hierarchy toggles an internal flag, but the contract only requires
     * that the methods exist and do not throw. This test therefore checks that
     * {@code isStarted()} reflects the state after {@code start()} and {@code stop()}.
     */
    @Test
    public void lifecycle_startAndStopBehaveAsExpected() {
        BoldBlueCompositeConverter<Object> converter = createConverter();

        // Initially the converter should not be started
        assertFalse("Converter should be stopped initially", converter.isStarted());

        // Start the component
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // Stop the component
        converter.stop();
        assertFalse("Converter should be stopped after stop()", converter.isStarted());
    }
}
