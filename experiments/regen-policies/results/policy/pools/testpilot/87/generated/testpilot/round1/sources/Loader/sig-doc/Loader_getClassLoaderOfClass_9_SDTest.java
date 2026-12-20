package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getClassLoaderOfClass_9_SDTest {

    @Test
    public void testGetClassLoaderOfClass() {
        // Case 1: class with a non‑null class loader (the Loader class itself)
        ClassLoader loaderClassLoader = Loader.getClassLoaderOfClass(Loader.class);
        assertSame("The returned class loader should be the one that loaded Loader.class",
                Loader.class.getClassLoader(), loaderClassLoader);

        // Case 2: class loaded by the bootstrap class loader (null), e.g., java.lang.Object
        ClassLoader objectClassLoader = Loader.getClassLoaderOfClass(Object.class);
        assertSame("When the class loader is null, the system class loader must be returned",
                ClassLoader.getSystemClassLoader(), objectClassLoader);
    }
}
