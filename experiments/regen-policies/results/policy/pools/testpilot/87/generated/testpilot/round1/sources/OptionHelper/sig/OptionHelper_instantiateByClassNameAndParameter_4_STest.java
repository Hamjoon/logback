package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.util.OptionHelper.DynamicClassLoadingException;
import ch.qos.logback.core.util.OptionHelper.IncompatibleClassException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.Serializable;

/**
 * Tests for {@link OptionHelper#instantiateByClassNameAndParameter(String, Class, ClassLoader, Class, Object)}.
 */
public class OptionHelper_instantiateByClassNameAndParameter_4_STest {

    /**
     * A simple class used for successful instantiation. It implements {@link Serializable}
     * and has a single-argument constructor that accepts a {@link String}.
     */
    public static class Dummy implements Serializable {
        private static final long serialVersionUID = 1L;
        private final String value;

        public Dummy(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }

    @Test
    public void testInstantiateByClassNameAndParameter() throws Exception {
        // --------------------------------------------------------------------
        // Successful instantiation
        // --------------------------------------------------------------------
        Object instance = OptionHelper.instantiateByClassNameAndParameter(
                Dummy.class.getName(),                     // class name to load
                Serializable.class,                        // required super‑type
                Thread.currentThread().getContextClassLoader(), // class loader
                String.class,                              // constructor argument type
                "expectedValue");                          // argument value

        assertNotNull("Instance should not be null", instance);
        assertTrue("Instance should be of type Dummy", instance instanceof Dummy);
        assertEquals("Constructor argument should be stored correctly",
                "expectedValue", ((Dummy) instance).getValue());

        // --------------------------------------------------------------------
        // Incompatible super‑type – should throw IncompatibleClassException
        // --------------------------------------------------------------------
        try {
            OptionHelper.instantiateByClassNameAndParameter(
                    Dummy.class.getName(),
                    Runnable.class,                         // incompatible super‑type
                    Thread.currentThread().getContextClassLoader(),
                    String.class,
                    "ignored");
            fail("Expected IncompatibleClassException because Dummy does not implement Runnable");
        } catch (IncompatibleClassException e) {
            // Expected path – verify the message contains the class name for clarity
            assertTrue(e.getMessage().contains(Dummy.class.getName()));
        }

        // --------------------------------------------------------------------
        // Wrong constructor parameter type – should throw DynamicClassLoadingException
        // --------------------------------------------------------------------
        try {
            OptionHelper.instantiateByClassNameAndParameter(
                    Dummy.class.getName(),
                    Serializable.class,
                    Thread.currentThread().getContextClassLoader(),
                    Integer.class,                          // no matching constructor
                    42);
            fail("Expected DynamicClassLoadingException because no matching constructor exists");
        } catch (DynamicClassLoadingException e) {
            // Expected path – verify the cause is a NoSuchMethodException
            assertTrue(e.getCause() instanceof NoSuchMethodException);
        }
    }
}
