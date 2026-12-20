package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getClassLoaderAsPrivileged_8_STest {

    @Test
    public void testGetClassLoaderAsPrivileged() {
        // 1. When a non‑null class is supplied, the method should return that class's loader.
        ClassLoader expected = Loader_getClassLoaderAsPrivileged_8_STest.class.getClassLoader();
        ClassLoader actual = Loader.getClassLoaderAsPrivileged(Loader_getClassLoaderAsPrivileged_8_STest.class);
        assertSame("The returned ClassLoader must be the class's own ClassLoader", expected, actual);

        // 2. When null is supplied, the method should fall back to the thread's context ClassLoader.
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        try {
            ClassLoader custom = new ClassLoader() {};
            Thread.currentThread().setContextClassLoader(custom);
            ClassLoader result = Loader.getClassLoaderAsPrivileged(null);
            assertSame("When clazz is null, the thread context ClassLoader must be returned", custom, result);
        } finally {
            Thread.currentThread().setContextClassLoader(original);
        }
    }
}
