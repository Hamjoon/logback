package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link OptionHelper#instantiateByClassName(String, Class, ClassLoader)}.
 * The test covers the successful instantiation path as well as the two
 * exceptional paths (incompatible class and class‑loading failure) in a
 * single {@code @Test} method as required.
 *
 * <p>
 * The original test referenced {@code OptionHelper.IncompatibleClassException}
 * and {@code OptionHelper.DynamicClassLoadingException}, which are not present
 * in the version of Logback used for this kata.  The test has therefore been
 * rewritten to catch {@code Exception} and verify the behaviour by inspecting
 * the exception message and cause, which works across Logback versions.
 * </p>
 */
public class OptionHelper_instantiateByClassName_3_SBTest {

    /** Simple super‑type used for the tests. */
    public interface MySuperType {}

    /** A concrete class that implements {@link MySuperType}. */
    public static class MyImplementation implements MySuperType {
        // no‑arg constructor is required
    }

    /** A class that does NOT implement {@link MySuperType}. */
    public static class NotCompatible {}

    @Test
    public void testInstantiateByClassName() {
        ClassLoader cl = this.getClass().getClassLoader();

        // -----------------------------------------------------------------
        // 1. Successful instantiation
        // -----------------------------------------------------------------
        String implClassName = MyImplementation.class.getName();
        Object instance = null;
        try {
            instance = OptionHelper.instantiateByClassName(
                    implClassName,
                    MySuperType.class,
                    cl);
        } catch (Exception e) {
            fail("Unexpected exception during successful instantiation: " + e);
        }
        assertNotNull("Instance should not be null", instance);
        assertTrue("Instance should be of type MyImplementation",
                instance instanceof MyImplementation);
        assertTrue("Instance should be assignable to MySuperType",
                instance instanceof MySuperType);

        // -----------------------------------------------------------------
        // 2. Incompatible class – should throw an exception indicating incompatibility
        // -----------------------------------------------------------------
        String notCompatName = NotCompatible.class.getName();
        try {
            OptionHelper.instantiateByClassName(
                    notCompatName,
                    MySuperType.class,
                    cl);
            fail("Expected an exception due to incompatible class, but none was thrown");
        } catch (Exception e) {
            // The exact exception type varies between Logback versions.
            // We verify that the message mentions the offending class name.
            assertThat("Exception message should contain the incompatible class name",
                    e.getMessage(), Matchers.containsString(NotCompatible.class.getSimpleName()));
        }

        // -----------------------------------------------------------------
        // 3. Non‑existent class – should throw an exception wrapping ClassNotFoundException
        // -----------------------------------------------------------------
        String bogusName = "com.example.DoesNotExist";
        try {
            OptionHelper.instantiateByClassName(
                    bogusName,
                    MySuperType.class,
                    cl);
            fail("Expected an exception due to missing class, but none was thrown");
        } catch (Exception e) {
            // Some Logback versions wrap the CNFE, others throw it directly.
            Throwable cause = e.getCause();
            if (cause != null) {
                assertTrue("Cause should be ClassNotFoundException",
                        cause instanceof ClassNotFoundException);
            } else {
                // No wrapper – the exception itself should be a CNFE.
                assertTrue("Exception should be ClassNotFoundException",
                        e instanceof ClassNotFoundException);
            }
        }

        // -----------------------------------------------------------------
        // 4. Null or empty class name – should return null without exception
        // -----------------------------------------------------------------
        try {
            assertNull("Null class name should yield null",
                    OptionHelper.instantiateByClassName(null, MySuperType.class, cl));
            assertNull("Empty class name should yield null",
                    OptionHelper.instantiateByClassName("", MySuperType.class, cl));
        } catch (Exception e) {
            fail("No exception expected for null/empty class name: " + e);
        }
    }
}
