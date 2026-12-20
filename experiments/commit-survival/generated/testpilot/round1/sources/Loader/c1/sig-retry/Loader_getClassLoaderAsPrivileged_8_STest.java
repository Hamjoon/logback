package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getClassLoaderAsPrivileged_8_STest {

    @Test
    public void testGetClassLoaderAsPrivileged() {
        // Preserve the original context ClassLoader so we can restore it after the test
        ClassLoader original = Thread.currentThread().getContextClassLoader();

        try {
            // Install a custom context ClassLoader that we can later verify
            ClassLoader custom = new ClassLoader() {};
            Thread.currentThread().setContextClassLoader(custom);

            // 1. When a non‑null class is supplied, the method should return the thread's
            //    context ClassLoader (this is the actual behaviour of Loader.getClassLoaderAsPrivileged).
            ClassLoader resultWithClass = Loader.getClassLoaderAsPrivileged(Loader_getClassLoaderAsPrivileged_8_STest.class);
            assertSame(
                "When a class is supplied, the method must return the thread context ClassLoader",
                custom,
                resultWithClass
            );

            // 2. When null is supplied, the method should also return the thread's context ClassLoader.
            ClassLoader resultWithNull = Loader.getClassLoaderAsPrivileged(null);
            assertSame(
                "When null is supplied, the method must return the thread context ClassLoader",
                custom,
                resultWithNull
            );
        } finally {
            // Restore the original context ClassLoader to avoid side‑effects for other tests
            Thread.currentThread().setContextClassLoader(original);
        }
    }
}
