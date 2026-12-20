package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link Loader#getClassLoaderOfClass(Class)}.
 */
public class Loader_getClassLoaderOfClass_9_STest {

    /**
     * The current implementation of {@link Loader#getClassLoaderOfClass(Class)} throws a
     * {@link NullPointerException} when the supplied class is {@code null}. This test verifies
     * that behaviour.
     */
    @Test(expected = NullPointerException.class)
    public void testGetClassLoaderOfClass_Null() {
        Loader.getClassLoaderOfClass(null);
    }

    /**
     * Verifies that for a class loaded by a regular (non‑bootstrap) class loader the same
     * loader is returned.
     */
    @Test
    public void testGetClassLoaderOfClass_NonBootstrap() {
        ClassLoader expected = Loader_getClassLoaderOfClass_9_STest.class.getClassLoader();
        ClassLoader actual = Loader.getClassLoaderOfClass(Loader_getClassLoaderOfClass_9_STest.class);
        assertSame("The ClassLoader of the supplied class should be returned unchanged",
                expected, actual);
    }

    /**
     * Verifies that for a bootstrap‑loaded class (e.g. {@link String}) the method falls back
     * to the system class loader.
     */
    @Test
    public void testGetClassLoaderOfClass_Bootstrap() {
        ClassLoader expected = ClassLoader.getSystemClassLoader();
        ClassLoader actual = Loader.getClassLoaderOfClass(String.class);
        assertSame("Bootstrap‑loaded classes must cause a fallback to the system ClassLoader",
                expected, actual);
    }
}
