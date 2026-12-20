package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getClassLoaderOfClass_9_SDTest {

    @Test
    public void testGetClassLoaderOfClass() {
        // 1. Class loaded by the current (non‑bootstrap) class loader
        ClassLoader expected = Loader_getClassLoaderOfClass_9_SDTest.class.getClassLoader();
        ClassLoader actual = Loader.getClassLoaderOfClass(Loader_getClassLoaderOfClass_9_SDTest.class);
        assertSame("Loader should return the class loader that loaded the given class", expected, actual);

        // 2. Class loaded by the bootstrap class loader (its getClassLoader() returns null)
        ClassLoader bootstrapResult = Loader.getClassLoaderOfClass(String.class);
        assertNotNull("When the class loader is null, Loader should fall back to the system class loader", bootstrapResult);
        assertSame("Bootstrap‑loaded class should cause fallback to the system class loader",
                ClassLoader.getSystemClassLoader(), bootstrapResult);
    }
}
