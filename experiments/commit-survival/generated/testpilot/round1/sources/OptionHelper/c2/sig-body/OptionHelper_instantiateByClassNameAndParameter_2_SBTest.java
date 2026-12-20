package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link OptionHelper#instantiateByClassNameAndParameter(String, Class, Context, Class, Object)}.
 */
public class OptionHelper_instantiateByClassNameAndParameter_2_SBTest {

    /**
     * Verifies that a class can be instantiated by name when it extends the required super‑class
     * and provides a constructor matching the supplied parameter type.
     */
    @Test
    public void testInstantiateByClassNameAndParameter() throws Exception {
        // Arrange
        Context mockContext = Mockito.mock(Context.class);
        String className = Dummy.class.getName();
        String expectedParam = "hello‑world";

        // Act
        Object instance = OptionHelper.instantiateByClassNameAndParameter(
                className,
                Base.class,
                mockContext,
                String.class,
                expectedParam);

        // Assert
        assertNotNull("The returned instance should not be null", instance);
        assertTrue("The instance should be of type Dummy", instance instanceof Dummy);
        Dummy dummy = (Dummy) instance;
        assertEquals("The constructor argument should be stored correctly", expectedParam, dummy.getValue());
    }

    // -------------------------------------------------------------------------
    // Helper types used by the test
    // -------------------------------------------------------------------------

    /** Simple super‑class required by the test. */
    public static class Base {
        // No behaviour needed for this test
    }

    /**
     * Concrete class that extends {@link Base} and has a single‑argument constructor
     * matching the parameter type used in the test.
     */
    public static class Dummy extends Base {
        private final String value;

        public Dummy(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }
}
