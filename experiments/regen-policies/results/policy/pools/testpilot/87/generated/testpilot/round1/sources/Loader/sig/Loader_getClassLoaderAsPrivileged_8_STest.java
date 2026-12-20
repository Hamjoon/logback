package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getClassLoaderAsPrivileged_8_STest {

    @Test
    public void testGetClassLoaderAsPrivileged() {
        // Verify that a non‑null class returns its own class loader
        ClassLoader expected = Loader_getClassLoaderAsPrivileged_8_STest.class.getClassLoader();
        ClassLoader actual = Loader.getClassLoaderAsPrivileged(Loader_getClassLoaderAsPrivileged_8_STest.class);
        assertSame("The returned ClassLoader should be the same as the class's own ClassLoader", expected, actual);

        // Verify that a null argument falls back to the system class loader
        ClassLoader system = ClassLoader.getSystemClassLoader();
        ClassLoader actualForNull = Loader.getClassLoaderAsPrivileged(null);
        assertSame("When the argument is null, the method should return the system ClassLoader", system, actualForNull);
    }
}
