package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Loader#getClassLoaderOfClass(Class)}.
 */
public class Loader_getClassLoaderOfClass_9_STest {

    @Test
    public void testGetClassLoaderOfClass() {
        // ----- 1. clazz == null  -----
        // Prepare a mock ClassLoader and install it as the thread context loader.
        ClassLoader originalContextCl = Thread.currentThread().getContextClassLoader();
        ClassLoader mockContextCl = Mockito.mock(ClassLoader.class);
        Thread.currentThread().setContextClassLoader(mockContextCl);
        try {
            ClassLoader resultForNull = Loader.getClassLoaderOfClass(null);
            assertSame("When clazz is null the thread‑context ClassLoader must be returned",
                    mockContextCl, resultForNull);
        } finally {
            // Restore original context loader to avoid side‑effects on other tests.
            Thread.currentThread().setContextClassLoader(originalContextCl);
        }

        // ----- 2. clazz loaded by a non‑bootstrap loader -----
        ClassLoader thisClassLoader = Loader_getClassLoaderOfClass_9_STest.class.getClassLoader();
        ClassLoader resultForThisClass = Loader.getClassLoaderOfClass(Loader_getClassLoaderOfClass_9_STest.class);
        assertSame("The ClassLoader of the supplied class should be returned unchanged",
                thisClassLoader, resultForThisClass);

        // ----- 3. clazz loaded by the bootstrap loader (e.g., java.lang.String) -----
        // For bootstrap‑loaded classes the method should fall back to the system ClassLoader.
        ClassLoader systemCl = ClassLoader.getSystemClassLoader();
        ClassLoader resultForBootstrap = Loader.getClassLoaderOfClass(String.class);
        assertSame("Bootstrap‑loaded classes must cause a fallback to the system ClassLoader",
                systemCl, resultForBootstrap);
    }
}
