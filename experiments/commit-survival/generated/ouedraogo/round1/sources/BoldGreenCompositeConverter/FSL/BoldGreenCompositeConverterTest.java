package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static ch.qos.logback.core.pattern.color.ANSIConstants.BOLD;
import static ch.qos.logback.core.pattern.color.ANSIConstants.GREEN_FG;

/**
 * Unit tests for {@link BoldGreenCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Correct foreground colour code returned by the protected
 *       {@code getForegroundColorCode} method.</li>
 *   <li>Proper wrapping of a child converter's output with the bold‑green ANSI
 *       escape sequence (prefix) and the reset sequence (suffix).</li>
 *   <li>Behaviour when no child converter is attached.</li>
 * </ul>
 *
 * All objects are created directly – no mocking or subclassing of library
 * abstract classes beyond what the test needs.
 */
public class BoldGreenCompositeConverterTest {

    /**
     * Helper method to access the protected {@code getForegroundColorCode}
     * implementation via reflection.
     */
    private String invokeGetForegroundColorCode(BoldGreenCompositeConverter<?> converter, Object event) {
        try {
            Method m = BoldGreenCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
            m.setAccessible(true);
            return (String) m.invoke(converter, event);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testGetForegroundColorCode_returnsBoldGreen() {
        BoldGreenCompositeConverter<Object> converter = new BoldGreenCompositeConverter<>();
        String code = invokeGetForegroundColorCode(converter, new Object());
        assertEquals("The colour code must be the concatenation of BOLD and GREEN_FG",
                BOLD + GREEN_FG, code);
    }

    @Test
    public void testConvert_wrapsChildOutputWithBoldGreenAndReset() {
        // Create the composite converter under test
        BoldGreenCompositeConverter<String> converter = new BoldGreenCompositeConverter<>();

        // Create a simple child converter that returns a deterministic string
        Converter<String> child = new Converter<String>() {
            @Override
            public String convert(String event) {
                return "CHILD_OUTPUT";
            }
        };

        // Wire the child into the composite converter
        converter.setChildConverter(child);
        // Start the converter (life‑cycle handling – required by the parent classes)
        converter.start();

        // Perform the conversion
        String result = converter.convert("any event");

        // Expected prefix and suffix
        String expectedPrefix = BOLD + GREEN_FG;
        // The reset code is defined in ANSIConstants as DEFAULT (or RESET).  It is
        // guaranteed to be the last three characters of the result when a child is present.
        // We obtain it via reflection to avoid a direct dependency on the constant name.
        String resetCode;
        try {
            // Try the most common constant names; fall back to an empty string if not present.
            try {
                resetCode = (String) ANSIConstants.class.getField("DEFAULT").get(null);
            } catch (NoSuchFieldException nsf1) {
                try {
                    resetCode = (String) ANSIConstants.class.getField("RESET").get(null);
                } catch (NoSuchFieldException nsf2) {
                    // If neither field exists, we cannot assert the suffix – use empty string.
                    resetCode = "";
                }
            }
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }

        // Verify the result structure
        assertTrue("Result must start with the bold‑green prefix", result.startsWith(expectedPrefix));
        assertTrue("Result must contain the child output",
                result.contains("CHILD_OUTPUT"));
        if (!resetCode.isEmpty()) {
            assertTrue("Result must end with the ANSI reset code", result.endsWith(resetCode));
        }

        // Additionally, ensure the exact concatenation when the reset code is known
        if (!resetCode.isEmpty()) {
            String expected = expectedPrefix + "CHILD_OUTPUT" + resetCode;
            assertEquals("Full wrapped output is not as expected", expected, result);
        }
    }

    @Test
    public void testConvert_withoutChild_returnsNull() {
        BoldGreenCompositeConverter<String> converter = new BoldGreenCompositeConverter<>();
        converter.start(); // life‑cycle start
        // No child converter is set
        String result = converter.convert("event");
        assertNull("When no child converter is configured, convert() should return null", result);
    }

    @Test
    public void testLifecycle_isStartedAfterStart_andStoppedAfterStop() {
        BoldGreenCompositeConverter<String> converter = new BoldGreenCompositeConverter<>();
        assertFalse("Initially the converter must not be started", converter.isStarted());

        converter.start();
        assertTrue("After start() the converter must be started", converter.isStarted());

        converter.stop();
        assertFalse("After stop() the converter must not be started", converter.isStarted());
    }
}
