package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.util.OptionHelper.IncompatibleClassException;
import ch.qos.logback.core.util.OptionHelper.DynamicClassLoadingException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link OptionHelper#instantiateByClassNameAndParameter(String, Class, Context, Class, Object)}.
 */
public class OptionHelper_instantiateByClassNameAndParameter_2_SBTest {

    /**
     * Verifies that a class can be instantiated when the supplied class name,
     * super‑class constraint and constructor parameter type are compatible,
     * and that appropriate exceptions are thrown for incompatible usages.
     */
    @Test
    public void testInstantiateByClassNameAndParameter() throws Exception {
        // ------------------------------------------------------------
        // Arrange
        // ------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        String className = Dummy.class.getName();

        // ------------------------------------------------------------
        // Act – successful instantiation
        // ------------------------------------------------------------
        Object instance = OptionHelper.instantiateByClassNameAndParameter(
                className,
                Object.class,          // super‑class constraint – Dummy extends Object
                mockContext,
                String.class,          // constructor parameter type
                "expectedValue");      // constructor argument

        // ------------------------------------------------------------
        // Assert – success path
        // ------------------------------------------------------------
        assertThat(instance, Matchers.instanceOf(Dummy.class));
        assertEquals("expectedValue", ((Dummy) instance).getValue());

        // ------------------------------------------------------------
        // Act & Assert – incompatible super‑class
        // ------------------------------------------------------------
        try {
            OptionHelper.instantiateByClassNameAndParameter(
                    className,
                    Number.class,      // Dummy does NOT extend Number
                    mockContext,
                    String.class,
                    "value");
            fail("Expected IncompatibleClassException because Dummy is not a subclass of Number");
        } catch (IncompatibleClassException e) {
            // expected
        }

        // ------------------------------------------------------------
        // Act & Assert – constructor parameter type mismatch
        // ------------------------------------------------------------
        try {
            OptionHelper.instantiateByClassNameAndParameter(
                    className,
                    Object.class,
                    mockContext,
                    Integer.class,     // Dummy has a constructor taking String, not Integer
                    42);
            fail("Expected IncompatibleClassException because no matching constructor for Integer");
        } catch (IncompatibleClassException e) {
            // expected
        }
    }

    /**
     * Simple class used for the reflection‑based instantiation test.
     * It has a single‑argument constructor that matches the test scenario.
     */
    public static class Dummy {
        private final String value;

        public Dummy(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }
}
