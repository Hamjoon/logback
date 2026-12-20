package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.RedCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link RedCompositeConverter}.
 *
 * The tests focus on the behaviour that is defined in the concrete class
 * (the colour code) as well as the protected behaviour inherited from
 * {@link ForegroundCompositeConverterBase} (the {@code transform} method)
 * and the public {@code convert} method provided by the {@link CompositeConverter}
 * hierarchy.
 *
 * No mocking or subclassing of library abstract classes is performed – real
 * objects are instantiated and reflection is used only to access the protected
 * members that are part of the class under test.
 */
public class RedCompositeConverterTest {

    /**
     * Helper to obtain a protected method via reflection.
     */
    private Method getProtectedMethod(Class<?> clazz, String name, Class<?>... parameterTypes) throws Exception {
        Method m = clazz.getDeclaredMethod(name, parameterTypes);
        m.setAccessible(true);
        return m;
    }

    /**
     * Verify that {@code getForegroundColorCode} returns the constant defined in
     * {@link ANSIConstants#RED_FG}.
     */
    @Test
    public void testGetForegroundColorCodeReturnsRedConstant() throws Exception {
        RedCompositeConverter<String> converter = new RedCompositeConverter<>();

        // The method is protected – obtain it reflectively.
        Method getCodeMethod = getProtectedMethod(ForegroundCompositeConverterBase.class,
                "getForegroundColorCode", Object.class);

        String colourCode = (String) getCodeMethod.invoke(converter, "any-event");
        assertEquals("The foreground colour code must be the RED constant",
                ANSIConstants.RED_FG, colourCode);
    }

    /**
     * Verify that the {@code transform} method wraps the supplied text with the
     * red foreground colour code and (if present) the default foreground reset
     * code.
     */
    @Test
    public void testTransformWrapsMessageWithRedCodes() throws Exception {
        RedCompositeConverter<String> converter = new RedCompositeConverter<>();

        // Obtain the protected transform method.
        Method transformMethod = getProtectedMethod(ForegroundCompositeConverterBase.class,
                "transform", Object.class, String.class);

        String original = "sample-message";
        String transformed = (String) transformMethod.invoke(converter, "event", original);

        // The result must start with the red colour code.
        assertTrue("Transformed output should start with RED colour code",
                transformed.startsWith(ANSIConstants.RED_FG));

        // The original payload must be present unchanged.
        assertTrue("Transformed output must contain the original message",
                transformed.contains(original));

        // If the library defines a default‑foreground reset constant, the output
        // should end with it.  The constant may not exist in older versions, so we
        // guard the check with reflection.
        try {
            String defaultFg = (String) ANSIConstants.class.getField("DEFAULT_FG").get(null);
            assertTrue("When DEFAULT_FG exists, output should end with it",
                    transformed.endsWith(defaultFg));
        } catch (NoSuchFieldException ignored) {
            // No default reset constant – nothing more to assert.
        }
    }

    /**
     * The public {@code convert} method delegates to {@code transform}.  When no
     * child converter is attached the base implementation supplies an empty
     * string to {@code transform}.  The test ensures that the colour code is
     * still applied.
     */
    @Test
    public void testConvertAppliesRedColourEvenWithoutChild() {
        RedCompositeConverter<String> converter = new RedCompositeConverter<>();

        // Start the converter – required before a conversion can take place.
        converter.start();
        assertTrue("Converter should be started after calling start()", converter.isStarted());

        // No child converter is set; convert should still return a coloured string.
        String result = converter.convert("event-with-no-child");

        assertNotNull("Result of convert must not be null", result);
        assertTrue("Result should start with the RED colour code", result.startsWith(ANSIConstants.RED_FG));

        // The result should contain the reset code if the library defines it.
        try {
            String defaultFg = (String) ANSIConstants.class.getField("DEFAULT_FG").get(null);
            assertTrue("Result should end with the DEFAULT_FG reset code when present",
                    result.endsWith(defaultFg));
        } catch (NoSuchFieldException ignored) {
            // No reset constant – the test only checks the presence of the opening code.
        }
    }

    /**
     * Verify that the converter correctly reports its lifecycle state before and
     * after {@code start()} and {@code stop()}.
     */
    @Test
    public void testLifecycleMethods() {
        RedCompositeConverter<String> converter = new RedCompositeConverter<>();

        assertFalse("Converter should not be started initially", converter.isStarted());

        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        converter.stop();
        assertFalse("Converter should not be started after stop()", converter.isStarted());
    }
}
