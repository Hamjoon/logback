// Use this package and copy the imports your test needs.
package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getClassLoaderOfClass_9_SBTest {

    @Test
    public void testGetClassLoaderOfClass() {
        // 1. For a bootstrap‑loaded class (e.g., java.lang.Object) the method should
        //    return the system class loader because Object.getClassLoader() returns null.
        ClassLoader systemCl = ClassLoader.getSystemClassLoader();
        ClassLoader clFromBootstrap = Loader.getClassLoaderOfClass(Object.class);
        assertNotNull("ClassLoader must not be null", clFromBootstrap);
        assertSame("Bootstrap class should yield the system class loader", systemCl, clFromBootstrap);

        // 2. For a regular user‑defined class the method should return the class's own loader.
        ClassLoader expected = Loader_getClassLoaderOfClass_9_SBTest.class.getClassLoader();
        ClassLoader clFromSelf = Loader.getClassLoaderOfClass(Loader_getClassLoaderOfClass_9_SBTest.class);
        assertSame("User class should return its own class loader", expected, clFromSelf);
    }
}
