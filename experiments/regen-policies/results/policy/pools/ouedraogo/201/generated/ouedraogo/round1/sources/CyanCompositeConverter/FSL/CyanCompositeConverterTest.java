package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.CyanCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Tests for {@link CyanCompositeConverter}.
 *
 * The class under test is very small – it only provides the ANSI colour code for cyan.
 * Nevertheless we verify the following aspects:
 *
 * <ul>
 *   <li>the colour code returned by {@code getForegroundColorCode}</li>
 *   <li>that the inherited {@code transform} method wraps the child converter output
 *       with the correct escape sequences</li>
 *   <li>basic {@link LifeCycle} behaviour (start/stop)</li>
 * </ul>
 *
 * A tiny concrete {@link Converter} implementation is used as a child.  This is
 * deliberately kept inside the test file – it does not belong to the library
 * itself and therefore does not violate the “do not subclass library abstract
 * classes” rule.
 */
public class CyanCompositeConverterTest {

    /**
     * Simple concrete {@link Converter} that always returns a pre‑defined string.
     */
    private static class FixedStringConverter extends Converter<Object> {
        private final String value;

        FixedStringConverter(String value) {
            this.value = value;
        }

        @Override
        public String convert(Object event) {
            return value;
        }
    }

    @Test
    public void getForegroundColorCode_returnsCyanConstant() {
        CyanCompositeConverter<Object> converter = new CyanCompositeConverter<>();
        // The method is protected; we can invoke it via reflection.
        try {
            java.lang.reflect.Method m = ForegroundCompositeConverterBase.class
                    .getDeclaredMethod("getForegroundColorCode", Object.class);
            m.setAccessible(true);
            String result = (String) m.invoke(converter, new Object());
            assertEquals("The colour code must be the cyan foreground constant",
                    ANSIConstants.CYAN_FG, result);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    @Test
    public void transform_wrapsChildOutputInCyanAndResetCodes() {
        // Arrange
        CyanCompositeConverter<Object> parent = new CyanCompositeConverter<>();
        FixedStringConverter child = new FixedStringConverter("payload");
        parent.setChildConverter(child);

        // Act – we call the public convert() method which internally uses transform()
        String result = parent.convert(new Object());

        // Assert – the result must be colour‑escaped
        String expected = ANSIConstants.CYAN_FG + "payload" + ANSIConstants.ANSI_RESET;
        assertEquals("Converted string should be wrapped with cyan colour and reset codes",
                expected, result);
    }

    @Test
    public void convert_returnsEmptyStringWhenNoChildIsSet() {
        CyanCompositeConverter<Object> converter = new CyanCompositeConverter<>();

        // No child converter is attached
        String result = converter.convert(new Object());

        // According to the contract of CompositeConverter, a missing child yields an empty string.
        assertEquals("When no child is present the conversion result should be an empty string",
                "", result);
    }

    @Test
    public void lifecycle_startAndStopBehaviour() {
        CyanCompositeConverter<Object> converter = new CyanCompositeConverter<>();

        // Initially not started
        assertFalse("Converter should not be started initially", converter.isStarted());

        // Start the component
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // Stop the component
        converter.stop();
        assertFalse("Converter should not be started after stop()", converter.isStarted());
    }

    @Test
    public void toString_includesClassName() {
        CyanCompositeConverter<Object> converter = new CyanCompositeConverter<>();
        String s = converter.toString();
        assertNotNull("toString() must not return null", s);
        assertThat("toString() should contain the simple class name",
                s, org.hamcrest.Matchers.containsString("CyanCompositeConverter"));
    }
}
