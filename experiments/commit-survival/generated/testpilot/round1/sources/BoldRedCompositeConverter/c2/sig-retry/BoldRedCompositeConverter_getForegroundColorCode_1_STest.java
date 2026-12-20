package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldRedCompositeConverter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class BoldRedCompositeConverter_getForegroundColorCode_1_STest {

    /**
     * Retrieves the ANSI red foreground constant from {@link ANSIConstants}.
     * The actual name of the constant varies between Logback versions
     * (e.g. {@code RED}, {@code RED_FG}, etc.). This helper uses reflection
     * to locate the appropriate field at runtime, making the test robust
     * across different library releases.
     *
     * @return the ANSI red foreground code (e.g. "\u001b[31m")
     * @throws IllegalStateException if no suitable constant can be found
     */
    private static String getRedForegroundCode() {
        for (Field field : ANSIConstants.class.getDeclaredFields()) {
            // we are only interested in public static final String fields
            if (Modifier.isStatic(field.getModifiers())
                    && Modifier.isPublic(field.getModifiers())
                    && field.getType() == String.class) {

                String name = field.getName();
                // Accept the historic name "RED" as well as the newer "RED_FG"
                if ("RED".equals(name) || "RED_FG".equals(name)) {
                    try {
                        return (String) field.get(null);
                    } catch (IllegalAccessException e) {
                        // should never happen for public fields
                        throw new IllegalStateException(e);
                    }
                }
            }
        }
        throw new IllegalStateException("Unable to locate the red foreground ANSI constant in ANSIConstants");
    }

    @Test
    public void testGetForegroundColorCode() {
        // Create a converter instance (generic type is irrelevant for this test)
        BoldRedCompositeConverter<Object> converter = new BoldRedCompositeConverter<>();

        // The method is protected, but we are in the same package, so we can call it directly.
        String actualCode = converter.getForegroundColorCode(null);

        // Build the expected ANSI sequence using the dynamically‑resolved red constant.
        String expectedCode = ANSIConstants.BOLD + getRedForegroundCode();

        // Verify that the returned code matches the expected ANSI sequence.
        assertEquals("The foreground color code should be bold red", expectedCode, actualCode);

        // Additional sanity checks.
        assertNotNull("The returned code should not be null", actualCode);
        assertFalse("The returned code should not be empty", actualCode.isEmpty());
    }
}
