package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.RedCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class RedCompositeConverterTest {

    /**
     * Verify that the {@code getForegroundColorCode} implementation returns the
     * constant defined in {@link ANSIConstants#RED_FG}. The method is protected,
     * therefore we invoke it via reflection.
     */
    @Test
    public void testGetForegroundColorCodeReturnsRed() throws Exception {
        RedCompositeConverter<Object> converter = new RedCompositeConverter<>();

        // Use reflection to obtain the protected method
        Method method = RedCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);

        String result = (String) method.invoke(converter, (Object) null);
        assertEquals("Foreground color code must be RED_FG", ANSIConstants.RED_FG, result);
    }

    /**
     * The {@code transform} method is responsible for wrapping the supplied
     * string with the appropriate ANSI escape sequences.  We verify that the
     * output matches the exact pattern:
     *
     * <pre>
     *   ESC + RED_FG + "m" + input + ESC + DEFAULT_FG + "m"
     * </pre>
     *
     * The method is protected, so we call it via reflection.
     */
    @Test
    public void testTransformWrapsInputCorrectly() throws Exception {
        RedCompositeConverter<Object> converter = new RedCompositeConverter<>();

        // Obtain the protected transform method from the superclass
        Method transformMethod = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("transform", Object.class, String.class);
        transformMethod.setAccessible(true);

        String payload = "sample-text";
        String transformed = (String) transformMethod.invoke(converter, null, payload);

        String expected = ANSIConstants.ESC + ANSIConstants.RED_FG + "m"
                + payload
                + ANSIConstants.ESC + ANSIConstants.DEFAULT_FG + "m";

        assertEquals("The transformed string should be wrapped with red ANSI codes", expected, transformed);
    }

    /**
     * When no child converter is attached, {@code convert} should still produce a
     * correctly colour‑wrapped empty string.  This test confirms that behaviour.
     */
    @Test
    public void testConvertWithoutChildProducesRedEmptyString() {
        RedCompositeConverter<Object> converter = new RedCompositeConverter<>();

        // The converter must be started before conversion
        assertFalse("Converter should not be started initially", converter.isStarted());
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // No child converter is set – convert should treat the inner text as empty
        String result = converter.convert(null);

        String expected = ANSIConstants.ESC + ANSIConstants.RED_FG + "m"
                + ANSIConstants.ESC + ANSIConstants.DEFAULT_FG + "m";

        assertEquals("convert() without a child must return an empty red‑wrapped string", expected, result);
    }

    /**
     * Checks the lifecycle contract (start/stop) inherited from {@link LifeCycle}.
     */
    @Test
    public void testLifecycleMethods() {
        RedCompositeConverter<Object> converter = new RedCompositeConverter<>();

        // Initially stopped
        assertFalse("Initially the converter must not be started", converter.isStarted());

        // Start it
        converter.start();
        assertTrue("After start() the converter must be started", converter.isStarted());

        // Stop it
        converter.stop();
        assertFalse("After stop() the converter must not be started", converter.isStarted());
    }

    /**
     * Guard against accidental NPEs when {@code transform} receives a {@code null}
     * input string.  According to the contract in {@code ForegroundCompositeConverterBase},
     * a {@code null} second argument should be treated as an empty string.
     */
    @Test
    public void testTransformHandlesNullInputGracefully() throws Exception {
        RedCompositeConverter<Object> converter = new RedCompositeConverter<>();

        Method transformMethod = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("transform", Object.class, String.class);
        transformMethod.setAccessible(true);

        // Pass null as the payload
        String transformed = (String) transformMethod.invoke(converter, null, null);

        String expected = ANSIConstants.ESC + ANSIConstants.RED_FG + "m"
                + ANSIConstants.ESC + ANSIConstants.DEFAULT_FG + "m";

        assertEquals("transform(null, null) should behave like an empty payload", expected, transformed);
    }
}
