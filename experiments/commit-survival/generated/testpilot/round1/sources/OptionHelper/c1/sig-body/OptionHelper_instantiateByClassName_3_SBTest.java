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
        // 2. Incompatible class – should throw IncompatibleClassException
        // -----------------------------------------------------------------
        String notCompatName = NotCompatible.class.getName();
        try {
            OptionHelper.instantiateByClassName(
                    notCompatName,
                    MySuperType.class,
                    cl);
            fail("Expected IncompatibleClassException was not thrown");
        } catch (OptionHelper.IncompatibleClassException e) {
            // expected path – verify message contains the offending class name
            assertThat(e.getMessage(), Matchers.containsString(NotCompatible.class.getSimpleName()));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }

        // -----------------------------------------------------------------
        // 3. Non‑existent class – should throw DynamicClassLoadingException
        // -----------------------------------------------------------------
        String bogusName = "com.example.DoesNotExist";
        try {
            OptionHelper.instantiateByClassName(
                    bogusName,
                    MySuperType.class,
                    cl);
            fail("Expected DynamicClassLoadingException was not thrown");
        } catch (OptionHelper.DynamicClassLoadingException e) {
            // expected path – verify that the cause is a ClassNotFoundException
            assertNotNull("Cause should be present", e.getCause());
            assertTrue("Cause should be ClassNotFoundException",
                    e.getCause() instanceof ClassNotFoundException);
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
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
