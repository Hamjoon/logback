package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link YellowCompositeConverter}.
 * <p>
 * The tests verify that:
 * <ul>
 *   <li>The ANSI foreground colour code for yellow is correctly applied.</li>
 *   <li>The colour code is wrapped around the output of the child converter.</li>
 *   <li>The implementation correctly handles a child converter that returns {@code null}.</li>
 *   <li>The protected {@code getForegroundColorCode} method returns the expected constant.</li>
 * </ul>
 * No external mocking frameworks are used; concrete helper classes are created
 * directly in the test code.
 */
public class YellowCompositeConverterTest {

    /**
     * Simple {@link Converter} implementation that always returns a fixed string.
     */
    private static class ConstantConverter extends Converter<Object> {
        private final String value;

        ConstantConverter(String value) {
            this.value = value;
        }

        @Override
        public String convert(Object event) {
            return value;
        }
    }

    /**
     * Simple {@link Converter} implementation that returns {@code null}.
     */
    private static class NullReturningConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return null;
        }
    }

    /**
     * Helper subclass that exposes the protected {@code getForegroundColorCode}
     * method for verification.
     */
    private static class ExposedYellowCompositeConverter extends YellowCompositeConverter<Object> {
        @Override
        public String getForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    /**
     * Test that the converter wraps the child output with the yellow foreground
     * ANSI code and the default reset code.
     */
    @Test
    public void testConvertWrapsWithYellowAndReset() {
        // Arrange
        YellowCompositeConverter<Object> converter = new YellowCompositeConverter<>();
        converter.setChildConverter(new ConstantConverter("payload"));

        // Act
        String result = converter.convert(null);

        // Assert
        // Expected format: YELLOW_FG + "payload" + DEFAULT_FG
        String expectedPrefix = ANSIConstants.YELLOW_FG;
        String expectedSuffix = ANSIConstants.DEFAULT_FG;

        assertNotNull("Result should not be null", result);
        assertTrue("Result should start with the yellow foreground code",
                result.startsWith(expectedPrefix));
        assertTrue("Result should end with the default foreground reset code",
                result.endsWith(expectedSuffix));
        assertTrue("Result should contain the child's payload",
                result.contains("payload"));
    }

    /**
     * Test that a child converter returning {@code null} yields only the colour
     * codes (no payload) but still respects the wrapping order.
     */
    @Test
    public void testConvertWhenChildReturnsNull() {
        // Arrange
        YellowCompositeConverter<Object> converter = new YellowCompositeConverter<>();
        converter.setChildConverter(new NullReturningConverter());

        // Act
        String result = converter.convert(null);

        // Assert
        // The expected output is just the colour codes with an empty payload.
        String expected = ANSIConstants.YELLOW_FG + ANSIConstants.DEFAULT_FG;
        assertEquals("When child returns null, only the colour codes should be present", expected, result);
    }

    /**
     * Verify that the protected {@code getForegroundColorCode} method returns
     * the exact constant defined in {@link ANSIConstants}.
     */
    @Test
    public void testGetForegroundColorCodeReturnsYellowConstant() {
        // Arrange
        ExposedYellowCompositeConverter converter = new ExposedYellowCompositeConverter();

        // Act
        String colorCode = converter.getForegroundColorCode(null);

        // Assert
        assertEquals("The colour code must be the YELLOW_FG constant",
                ANSIConstants.YELLOW_FG, colorCode);
    }

    /**
     * Ensure that the converter works with a non‑null event object even though
     * the implementation ignores the event. This guards against accidental
     * NPEs if the base class ever forwards the event to the child.
     */
    @Test
    public void testConvertWithNonNullEvent() {
        // Arrange
        Object dummyEvent = new Object(); // any non‑null event
        YellowCompositeConverter<Object> converter = new YellowCompositeConverter<>();
        converter.setChildConverter(new ConstantConverter("eventBased"));

        // Act
        String result = converter.convert(dummyEvent);

        // Assert
        assertNotNull("Result should not be null for non‑null event", result);
        assertTrue("Result should contain the child's payload",
                result.contains("eventBased"));
        assertTrue("Result should start with the yellow colour code",
                result.startsWith(ANSIConstants.YELLOW_FG));
        assertTrue("Result should end with the default reset code",
                result.endsWith(ANSIConstants.DEFAULT_FG));
    }
}
