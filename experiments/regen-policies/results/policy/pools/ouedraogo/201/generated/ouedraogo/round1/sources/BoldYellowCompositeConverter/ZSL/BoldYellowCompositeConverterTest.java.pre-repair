package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldYellowCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BoldYellowCompositeConverterTest {

    /**
     * Helper to invoke a protected method via reflection.
     */
    private static Object invokeProtected(Object target, String methodName, Class<?>[] paramTypes, Object... args)
            throws Exception {
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    @Test
    public void testGetForegroundColorCode_returnsBoldYellow() throws Exception {
        // Arrange
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();

        // Act
        String colorCode = (String) invokeProtected(converter, "getForegroundColorCode",
                new Class[]{Object.class}, new Object[]{null});

        // Assert
        assertNotNull("Color code must not be null", colorCode);
        assertEquals("BoldYellowCompositeConverter should return BOLD + YELLOW_FG",
                ANSIConstants.BOLD + ANSIConstants.YELLOW_FG, colorCode);
    }

    @Test
    public void testTransformPrefixesInputWithBoldYellowCode() throws Exception {
        // Arrange
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();
        String sampleInput = "sample text";

        // Act
        String transformed = (String) invokeProtected(converter, "transform",
                new Class[]{Object.class, String.class}, new Object[]{null, sampleInput});

        // Assert
        assertNotNull("Transformed string must not be null", transformed);
        // The transformed string must start with the ANSI bold‑yellow prefix
        assertThat(transformed, startsWith(ANSIConstants.BOLD + ANSIConstants.YELLOW_FG));
        // The original payload must appear exactly once and immediately after the prefix
        String expected = ANSIConstants.BOLD + ANSIConstants.YELLOW_FG + sampleInput;
        assertThat(transformed, is(expected));
    }

    @Test
    public void testLifecycle_startAndStopBehavior() {
        // Arrange
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();

        // Pre‑condition: not started
        assertFalse("Converter should not be started before start() is called", converter.isStarted());

        // Act: start
        converter.start();

        // Assert: started
        assertTrue("Converter should be started after start() is called", converter.isStarted());

        // Act: stop
        converter.stop();

        // Assert: stopped
        assertFalse("Converter should not be started after stop() is called", converter.isStarted());
    }

    @Test
    public void testConvertReturnsNullWhenNoChildConverterIsSet() {
        // Arrange
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();
        converter.start(); // start the converter to make it operational

        // Act
        String result = converter.convert(new Object());

        // Assert
        // With no child converter, the base implementation should return null (or empty string);
        // we assert that it is null to reflect the default behaviour of CompositeConverter when child is absent.
        assertNull("convert() should return null when no child converter is configured", result);
    }

    @Test
    public void testSetAndGetChildConverterPreservesInstance() {
        // Arrange
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();
        // Create a minimal concrete Converter implementation using an anonymous class.
        // This is allowed because we are constructing a real object, not mocking.
        Converter<Object> dummyChild = new Converter<Object>() {
            @Override
            public String convert(Object event) {
                return "child-output";
            }
        };

        // Act
        converter.setChildConverter(dummyChild);
        Converter<Object> retrieved = converter.getChildConverter();

        // Assert
        assertSame("The retrieved child converter must be the same instance that was set", dummyChild, retrieved);
    }
}
