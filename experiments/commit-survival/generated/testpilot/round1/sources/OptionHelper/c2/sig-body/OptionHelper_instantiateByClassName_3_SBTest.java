package ch.qos.logback.core.util;

import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_instantiateByClassName_3_SBTest {

    // Simple super‑type for the successful instantiation test
    public interface MyInterface {}

    // Class that correctly implements the super‑type and has a public no‑arg constructor
    public static class MyImpl implements MyInterface {
        public MyImpl() {}
    }

    // Class that does NOT implement the super‑type
    public static class NotImpl {}

    @Test
    public void testInstantiateByClassName() throws Exception {
        // ---------- Successful instantiation ----------
        Object instance = OptionHelper.instantiateByClassName(
                MyImpl.class.getName(),
                MyInterface.class,
                this.getClass().getClassLoader());

        assertNotNull("Instance should not be null", instance);
        assertTrue("Instance should be assignable to MyInterface", instance instanceof MyInterface);
        assertTrue("Instance should be of type MyImpl", instance instanceof MyImpl);

        // ---------- Incompatible class (does not implement super‑type) ----------
        try {
            OptionHelper.instantiateByClassName(
                    NotImpl.class.getName(),
                    MyInterface.class,
                    this.getClass().getClassLoader());
            fail("Expected IncompatibleClassException because NotImpl does not implement MyInterface");
        } catch (IncompatibleClassException e) {
            // Expected path – nothing to do
        }

        // ---------- Class not found ----------
        try {
            OptionHelper.instantiateByClassName(
                    "non.existent.ClassName",
                    MyInterface.class,
                    this.getClass().getClassLoader());
            fail("Expected DynamicClassLoadingException because the class name does not exist");
        } catch (DynamicClassLoadingException e) {
            // Expected path – nothing to do
        }
    }
}
