package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.CoreMatchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link GrayCompositeConverter}.
 *
 * <p>The tests cover:</p>
 * <ul>
 *   <li>Correctness of the protected {@code getForegroundColorCode} implementation.</li>
 *   <li>Behaviour of {@code convert(..)} when a child converter is present.</li>
 *   <li>Behaviour when no child converter is configured.</li>
 *   <li>Interaction with the LifeCycle start/stop contract.</li>
 *   <li>Ensuring that option handling does not interfere with colourisation.</li>
 * </ul>
 *
 * <p>Only the public API (and protected members accessed via reflection) that are
 * declared in the supplied source snippets are used – no external mocking
 * frameworks or library versions are required.</p>
 */
public class GrayCompositeConverterTest {

    /**
     * Simple {@link Converter} implementation that returns a constant string.
     */
    private static class ConstantConverter extends Converter<Object> {
        private final String constant;

        ConstantConverter(String constant) {
            this.constant = constant;
        }

        @Override
        public String convert(Object event) {
            return constant;
        }
    }

    /**
     * Helper to invoke the protected {@code getForegroundColorCode} method
     * via reflection.
     */
    private String invokeGetForegroundColorCode(GrayCompositeConverter<Object> converter, Object event)
            throws Exception {
        Method m = GrayCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
        m.setAccessible(true);
        return (String) m.invoke(converter, event);
    }

    @Test
    public void getForegroundColorCode_returnsBoldBlack() throws Exception {
        GrayCompositeConverter<Object> converter = new GrayCompositeConverter<>();
        // The method is protected; we reach it via reflection.
        String code = invokeGetForegroundColorCode(converter, null);
        assertThat("Foreground colour code must be BOLD + BLACK_FG",
                code, is(ANSIConstants.BOLD + ANSIConstants.BLACK_FG));
    }

    @Test
    public void convert_wrapsChildOutputWithAnsiCodes_whenChildIsPresent() {
        GrayCompositeConverter<Object> converter = new GrayCompositeConverter<>();

        // Create a child that simply returns "payload".
        ConstantConverter child = new ConstantConverter("payload");
        converter.setChildConverter(child);

        // According to the contract of DynamicConverter, start() must be called
        // before conversion.
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        String result = converter.convert(new Object());

        // Verify the result is not null and contains the expected parts.
        assertNotNull("Result of convert must not be null when a child is set", result);

        // Expected prefix and suffix based on ANSIConstants.
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.BLACK_FG;
        String expectedSuffix = ANSIConstants.DEFAULT; // Reset code

        assertThat("Result should start with the colour prefix", result, startsWith(expectedPrefix));
        assertThat("Result should end with the reset suffix", result, endsWith(expectedSuffix));
        assertThat("Result should contain the child output", result, containsString("payload"));
    }

    @Test
    public void convert_returnsNull_whenNoChildConverter() {
        GrayCompositeConverter<Object> converter = new GrayCompositeConverter<>();
        // No child is set.
        converter.start();

        String result = converter.convert(new Object());
        assertNull("When no child converter is configured, convert should return null", result);
    }

    @Test
    public void lifecycle_startAndStop_behaveAccordingToLifeCycleContract() {
        GrayCompositeConverter<Object> converter = new GrayCompositeConverter<>();

        // Initially not started.
        assertFalse("Converter must be stopped initially", converter.isStarted());

        // Start and verify.
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // Stop and verify.
        converter.stop();
        assertFalse("Converter should be stopped after stop()", converter.isStarted());
    }

    @Test
    public void optionListDoesNotAffectColourisation() {
        GrayCompositeConverter<Object> converter = new GrayCompositeConverter<>();
        ConstantConverter child = new ConstantConverter("optPayload");
        converter.setChildConverter(child);

        // Provide a dummy option list – the GrayCompositeConverter does not use it.
        List<String> dummyOptions = Collections.singletonList("unusedOption");
        converter.setOptionList(dummyOptions);
        assertEquals("First option should be the one we set", "unusedOption", converter.getFirstOption());

        converter.start();
        String result = converter.convert(new Object());

        // The presence of options must not change the colour wrapper.
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.BLACK_FG;
        String expectedSuffix = ANSIConstants.DEFAULT;

        assertThat(result, startsWith(expectedPrefix));
        assertThat(result, endsWith(expectedSuffix));
        assertThat(result, containsString("optPayload"));
    }

    @Test
    public void transform_isDelegatedCorrectlyViaConvert() {
        // This test indirectly validates the protected transform method by
        // exercising the public convert(..) path with a child converter that
        // returns a multi‑character string.
        GrayCompositeConverter<Object> converter = new GrayCompositeConverter<>();
        ConstantConverter child = new ConstantConverter("XYZ");
        converter.setChildConverter(child);
        converter.start();

        String output = converter.convert(new Object());

        // Expected format: <prefix>XYZ<reset>
        String expected = ANSIConstants.BOLD + ANSIConstants.BLACK_FG + "XYZ" + ANSIConstants.DEFAULT;
        assertEquals("Full output should match the exact colourised format", expected, output);
    }
}
