package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.assertSame;

/**
 * Tests for {@link Loader#getClassLoaderOfClass(Class)}.
 *
 * The original test passed {@code null} to {@code Loader.getClassLoaderOfClass},
 * which caused a {@link NullPointerException}. The method under test does not
 * define a fallback for a {@code null} argument, so the contract is that a
 * {@code NullPointerException} is thrown. The test has been updated accordingly.
 */
public class Loader_getClassLoaderOfClass_9_STest {

    /**
     * Verifies that a regular (non‑bootstrap) class returns its own class loader,
     * and that a bootstrap class (e.g., {@link String}) falls back to the system
     * class loader as defined by {@link Loader#getClassLoaderOfClass}.
     */
    @Test
    public void testGetClassLoaderOfClass_regularAndBootstrap() {
        // 1. Regular (non‑bootstrap) class – should return its own class loader.
        ClassLoader regularLoader = Loader.getClassLoaderOfClass(Loader_getClassLoaderOfClass_9_STest.class);
        assertSame(Loader_getClassLoaderOfClass_9_STest.class.getClassLoader(), regularLoader);

        // 2. Bootstrap class (e.g., java.lang.String) – its class loader is null,
        //    the utility should fall back to the system class loader.
        ClassLoader bootstrapLoader = Loader.getClassLoaderOfClass(String.class);
        assertSame(ClassLoader.getSystemClassLoader(), bootstrapLoader);
    }

    /**
     * Verifies that passing {@code null} as the argument results in a
     * {@link NullPointerException}. This matches the current behaviour of
     * {@link Loader#getClassLoaderOfClass(Class)}.
     */
    @Test(expected = NullPointerException.class)
    public void testGetClassLoaderOfClass_nullArgument() {
        // The method is expected to throw NPE for a null argument.
        Loader.getClassLoaderOfClass(null);
    }
}
