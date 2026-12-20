package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getClassLoaderOfClass_9_STest {

    @Test
    public void testGetClassLoaderOfClass_NullArgument() {
        // The current implementation does not accept null and throws NPE.
        // Verify that the expected exception is thrown.
        assertThrows(
                NullPointerException.class,
                () -> Loader.getClassLoaderOfClass(null)
        );
    }

    @Test
    public void testGetClassLoaderOfClass_RegularClass() {
        // A regular class (the test class itself) should return its own class loader
        ClassLoader testClassLoader = Loader.getClassLoaderOfClass(Loader_getClassLoaderOfClass_9_STest.class);
        assertNotNull("Class loader of the test class should not be null", testClassLoader);
        assertSame(
                "Class loader should match the test class's class loader",
                Loader_getClassLoaderOfClass_9_STest.class.getClassLoader(),
                testClassLoader
        );
    }

    @Test
    public void testGetClassLoaderOfClass_BootstrapClass() {
        // A bootstrap class (e.g., java.lang.String) has a null class loader,
        // so the method should fall back to the system class loader
        ClassLoader stringClassLoader = Loader.getClassLoaderOfClass(String.class);
        assertNotNull("Class loader for bootstrap class should fall back to system class loader", stringClassLoader);
        assertSame(
                "Bootstrap class loader should be replaced by system class loader",
                ClassLoader.getSystemClassLoader(),
                stringClassLoader
        );
    }
}
