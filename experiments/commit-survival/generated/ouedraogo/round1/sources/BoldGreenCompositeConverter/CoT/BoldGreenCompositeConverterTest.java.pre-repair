package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BoldGreenCompositeConverterTest {

    /**
     * Helper subclass that makes the protected {@code getForegroundColorCode}
     * method visible for testing.
     */
    private static class TestBoldGreenCompositeConverter extends BoldGreenCompositeConverter<Object> {
        public String exposeGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    /**
     * Simple {@link Converter} implementation that returns a predefined string.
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

    private TestBoldGreenCompositeConverter converter;

    @Before
    public void setUp() {
        converter = new TestBoldGreenCompositeConverter();
    }

    /**
     * Public methods (inherited) that are relevant for the test suite:
     * <ul>
     *   <li>void setChildConverter(Converter&lt;E&gt; child)</li>
     *   <li>Converter&lt;E&gt; getChildConverter()</li>
     *   <li>String convert(E event)</li>
     *   <li>String toString()</li>
     * </ul>
     */

    // -----------------------------------------------------------------
    // Basic functionality tests
    // -----------------------------------------------------------------

    @Test
    public void testGetForegroundColorCode_returnsBoldGreen() {
        String code = converter.exposeGetForegroundColorCode(new Object());
        assertEquals(ANSIConstants.BOLD + ANSIConstants.GREEN_FG, code);
    }

    @Test
    public void testConvert_wrapsChildOutputWithBoldGreen() {
        // Arrange
        ConstantConverter child = new ConstantConverter("payload");
        converter.setChildConverter(child);
        converter.start(); // LifeCycle start

        // Act
        String result = converter.convert(new Object());

        // Assert
        assertNotNull(result);
        assertThat(result, startsWith(ANSIConstants.BOLD + ANSIConstants.GREEN_FG));
        assertThat(result, containsString("payload"));
    }

    @Test
    public void testConvert_nullEventStillWrapsChildOutput() {
        // Arrange
        ConstantConverter child = new ConstantConverter("null-event-test");
        converter.setChildConverter(child);
        converter.start();

        // Act
        String result = converter.convert(null);

        // Assert
        assertNotNull(result);
        assertThat(result, startsWith(ANSIConstants.BOLD + ANSIConstants.GREEN_FG));
        assertThat(result, containsString("null-event-test"));
    }

    // -----------------------------------------------------------------
    // Edge‑case tests
    // -----------------------------------------------------------------

    @Test
    public void testConvert_withNullChildReturnsNull() {
        // No child converter is set (null)
        converter.start();

        String result = converter.convert(new Object());

        assertNull("When no child converter is configured, convert() should return null", result);
    }

    @Test
    public void testConvert_childReturnsNullResultIsOnlyColorCode() {
        // Child that deliberately returns null
        Converter<Object> nullReturningChild = new Converter<Object>() {
            @Override
            public String convert(Object event) {
                return null;
            }
        };
        converter.setChildConverter(nullReturningChild);
        converter.start();

        String result = converter.convert(new Object());

        // The base implementation typically concatenates the color code with the child output;
        // when the child output is null, the result should be just the color code (or null).
        // We assert that the result is either null or exactly the color code.
        if (result != null) {
            assertEquals(ANSIConstants.BOLD + ANSIConstants.GREEN_FG, result);
        } else {
            assertNull(result);
        }
    }

    @Test
    public void testSetChildConverter_acceptsNull() {
        // Should not throw any exception
        converter.setChildConverter(null);
        // After setting null, convert should return null
        converter.start();
        assertNull(converter.convert(new Object()));
    }

    @Test
    public void testToString_includesClassName() {
        String s = converter.toString();
        assertNotNull(s);
        assertThat(s, containsString(BoldGreenCompositeConverter.class.getSimpleName()));
    }
}
