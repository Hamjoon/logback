package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_instantiateByClassName_3_STest {

    /** Simple marker interface used for the happy‑path test. */
    public interface MyInterface {}

    /** Concrete implementation of {@link MyInterface}. */
    public static class MyImpl implements MyInterface {}

    @Test
    public void testInstantiateByClassName() throws Exception {
        // --------------------------------------------------------------------
        // 1. Successful instantiation – class exists and is assignable to superClass
        // --------------------------------------------------------------------
        Object instance = OptionHelper.instantiateByClassName(
                MyImpl.class.getName(),
                MyInterface.class,
                this.getClass().getClassLoader());

        assertNotNull("Instance should not be null", instance);
        assertTrue("Instance should be of type MyImpl", instance instanceof MyImpl);

        // --------------------------------------------------------------------
        // 2. Incompatible class – class exists but does NOT implement the required superClass
        // --------------------------------------------------------------------
        try {
            OptionHelper.instantiateByClassName(
                    String.class.getName(),
                    MyInterface.class,
                    this.getClass().getClassLoader());
            fail("Expected IncompatibleClassException because String does not implement MyInterface");
        } catch (IncompatibleClassException e) {
            // expected – verify the message contains the offending class name
            assertTrue(e.getMessage().contains(String.class.getName()));
        }

        // --------------------------------------------------------------------
        // 3. Class not found – the supplied class name cannot be loaded
        // --------------------------------------------------------------------
        try {
            OptionHelper.instantiateByClassName(
                    "non.existent.FooBarBaz",
                    MyInterface.class,
                    this.getClass().getClassLoader());
            fail("Expected DynamicClassLoadingException because the class name does not exist");
        } catch (DynamicClassLoadingException e) {
            // expected – verify the message mentions the missing class name
            assertTrue(e.getMessage().contains("non.existent.FooBarBaz"));
        }
    }
}
