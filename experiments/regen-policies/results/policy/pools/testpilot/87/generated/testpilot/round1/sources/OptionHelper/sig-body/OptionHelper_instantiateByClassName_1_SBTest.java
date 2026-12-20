package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link OptionHelper#instantiateByClassName(String, Class, Context)}.
 */
public class OptionHelper_instantiateByClassName_1_SBTest {

    /**
     * Verifies that a class can be instantiated when it exists and matches the required
     * super‑type, and that appropriate exceptions are thrown for incompatible or missing
     * classes.
     */
    @Test
    public void testInstantiateByClassName() throws Exception {
        // Arrange
        Context mockContext = Mockito.mock(Context.class);
        String validClassName = DummyRunnable.class.getName();

        // Act – successful instantiation
        Object instance = OptionHelper.instantiateByClassName(validClassName, Runnable.class, mockContext);

        // Assert – instance is created and of the expected type
        assertNotNull("Instance should not be null", instance);
        assertTrue("Instance should implement Runnable", instance instanceof Runnable);
        assertThat("Instance should be of type DummyRunnable", instance,
                Matchers.instanceOf(DummyRunnable.class));

        // Act & Assert – incompatible super‑type should raise IncompatibleClassException
        try {
            OptionHelper.instantiateByClassName(validClassName, CharSequence.class, mockContext);
            fail("Expected IncompatibleClassException for incompatible super‑type");
        } catch (IncompatibleClassException expected) {
            // expected path
        }

        // Act & Assert – non‑existent class should raise DynamicClassLoadingException
        try {
            OptionHelper.instantiateByClassName("non.existent.ClassXYZ", Runnable.class, mockContext);
            fail("Expected DynamicClassLoadingException for missing class");
        } catch (DynamicClassLoadingException expected) {
            // expected path
        }
    }

    /**
     * Simple Runnable implementation used for the successful‑instantiation test case.
     */
    public static class DummyRunnable implements Runnable {
        @Override
        public void run() {
            // no‑op
        }
    }
}
