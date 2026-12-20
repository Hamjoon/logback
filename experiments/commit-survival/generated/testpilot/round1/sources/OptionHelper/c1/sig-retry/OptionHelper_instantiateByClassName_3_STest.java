package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_instantiateByClassName_3_STest {

    // Simple implementation of ContextAware used for the positive test case
    public static class SimpleContextAware implements ContextAware {
        @Override public void setContext(ch.qos.logback.core.Context context) {}
        @Override public ch.qos.logback.core.Context getContext() { return null; }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
    }

    // Class that does NOT implement ContextAware – used for the incompatibility test
    public static class NotContextAware { }

    @Test
    public void testInstantiateByClassName() {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();

        // --------------------------------------------------------------------
        // Positive case: class exists and is compatible with the supplied superClass
        // --------------------------------------------------------------------
        String goodClassName = SimpleContextAware.class.getName();
        Object instance = null;
        try {
            instance = OptionHelper.instantiateByClassName(goodClassName,
                                                          ContextAware.class,
                                                          cl);
        } catch (Exception e) {
            fail("Unexpected exception for compatible class: " + e);
        }
        assertNotNull("Instance should not be null", instance);
        assertTrue("Instance should be assignable to ContextAware",
                   instance instanceof ContextAware);

        // --------------------------------------------------------------------
        // Negative case 1: class exists but is NOT compatible with the supplied superClass
        // --------------------------------------------------------------------
        String incompatibleClassName = NotContextAware.class.getName();
        try {
            OptionHelper.instantiateByClassName(incompatibleClassName,
                                                ContextAware.class,
                                                cl);
            fail("Expected an exception for incompatible class");
        } catch (Exception e) {
            // The exact exception type may vary between Logback versions.
            // We accept either IncompatibleClassException (if present) or
            // IllegalArgumentException / IllegalStateException as a fallback.
            String simpleName = e.getClass().getSimpleName();
            boolean acceptable = simpleName.equals("IncompatibleClassException")
                                 || simpleName.equals("IllegalArgumentException")
                                 || simpleName.equals("IllegalStateException");
            assertTrue("Unexpected exception type for incompatible class: " + e, acceptable);
        }

        // --------------------------------------------------------------------
        // Negative case 2: class name does not exist – should trigger a loading exception
        // --------------------------------------------------------------------
        String missingClassName = "non.existent.ClassXYZ";
        try {
            OptionHelper.instantiateByClassName(missingClassName,
                                                Object.class,
                                                cl);
            fail("Expected an exception for missing class");
        } catch (Exception e) {
            // Accept the specific DynamicClassLoadingException if it exists,
            // otherwise any ClassNotFoundException or IllegalArgumentException.
            String simpleName = e.getClass().getSimpleName();
            boolean acceptable = simpleName.equals("DynamicClassLoadingException")
                                 || simpleName.equals("ClassNotFoundException")
                                 || simpleName.equals("IllegalArgumentException")
                                 || simpleName.equals("IllegalStateException");
            assertTrue("Unexpected exception type for missing class: " + e, acceptable);
        }
    }
}
