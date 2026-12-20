package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.subst.NodeToStringTransformer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link OptionHelper#instantiateByClassNameAndParameter(String, Class, ClassLoader, Class, Object)}.
 */
public class OptionHelper_instantiateByClassNameAndParameter_4_SBTest {

    // Simple hierarchy used for the tests
    public static class BaseClass {
        // marker base class
    }

    public static class NoArgClass extends BaseClass {
        // default constructor only
    }

    public static class WithArgClass extends BaseClass {
        final String value;

        public WithArgClass(String value) {
            this.value = value;
        }
    }

    public static class UnrelatedClass {
        // does NOT extend BaseClass
    }

    @Test
    public void testInstantiateByClassNameAndParameter() {
        ClassLoader cl = this.getClass().getClassLoader();

        // 1. instantiate a class with a no‑arg constructor (type == null)
        Object noArgInstance = OptionHelper.instantiateByClassNameAndParameter(
                NoArgClass.class.getName(),
                BaseClass.class,
                cl,
                null,
                null);
        assertNotNull(noArgInstance);
        assertTrue(noArgInstance instanceof NoArgClass);
        assertTrue(noArgInstance instanceof BaseClass);

        // 2. instantiate a class with a single‑argument constructor (type != null)
        String expected = "hello‑world";
        Object withArgInstance = OptionHelper.instantiateByClassNameAndParameter(
                WithArgClass.class.getName(),
                BaseClass.class,
                cl,
                String.class,
                expected);
        assertNotNull(withArgInstance);
        assertTrue(withArgInstance instanceof WithArgClass);
        assertTrue(withArgInstance instanceof BaseClass);
        // verify that the constructor argument was correctly passed
        assertEquals(expected, ((WithArgClass) withArgInstance).value);

        // 3. verify that an incompatible class triggers IncompatibleClassException
        try {
            OptionHelper.instantiateByClassNameAndParameter(
                    UnrelatedClass.class.getName(),
                    BaseClass.class,
                    cl,
                    null,
                    null);
            fail("Expected IncompatibleClassException to be thrown");
        } catch (IncompatibleClassException ice) {
            // expected path – verify that the exception message mentions both classes
            String msg = ice.getMessage();
            assertNotNull(msg);
            assertThat(msg, Matchers.containsString(BaseClass.class.getName()));
            assertThat(msg, Matchers.containsString(UnrelatedClass.class.getName()));
        } catch (Throwable t) {
            fail("Unexpected exception type: " + t);
        }

        // 4. verify that a null className results in NullPointerException
        try {
            OptionHelper.instantiateByClassNameAndParameter(
                    null,
                    BaseClass.class,
                    cl,
                    null,
                    null);
            fail("Expected NullPointerException for null className");
        } catch (NullPointerException npe) {
            // expected
        } catch (Throwable t) {
            fail("Unexpected exception type for null className: " + t);
        }
    }
}
