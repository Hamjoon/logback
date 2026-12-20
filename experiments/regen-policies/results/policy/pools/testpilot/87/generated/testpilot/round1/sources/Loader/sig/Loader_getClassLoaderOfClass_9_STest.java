package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.assertSame;

/**
 * Tests for {@link Loader#getClassLoaderOfClass(Class)}.
 */
public class Loader_getClassLoaderOfClass_9_STest {

    @Test
    public void testGetClassLoaderOfClass() {
        // 1. Regular (non‑bootstrap) class – should return its own class loader.
        ClassLoader regularLoader = Loader.getClassLoaderOfClass(Loader_getClassLoaderOfClass_9_STest.class);
        assertSame(Loader_getClassLoaderOfClass_9_STest.class.getClassLoader(), regularLoader);

        // 2. Bootstrap class (e.g., java.lang.String) – its class loader is null,
        //    the utility should fall back to the system class loader.
        ClassLoader bootstrapLoader = Loader.getClassLoaderOfClass(String.class);
        assertSame(ClassLoader.getSystemClassLoader(), bootstrapLoader);

        // 3. Null argument – should fall back to the current thread's context class loader.
        ClassLoader contextLoader = Loader.getClassLoaderOfClass(null);
        assertSame(Thread.currentThread().getContextClassLoader(), contextLoader);
    }
}
