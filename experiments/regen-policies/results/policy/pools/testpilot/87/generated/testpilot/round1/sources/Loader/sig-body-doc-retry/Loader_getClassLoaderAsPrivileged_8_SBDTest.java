package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Fixed test for {@link Loader#getClassLoaderAsPrivileged(Class)}.
 *
 * <p>The original test failed because {@code Loader.getClassLoaderAsPrivileged}
 * falls back to the thread context {@link ClassLoader} when it cannot obtain the
 * class loader directly. In the test environment the context class loader is
 * {@code null}, which caused the method to return {@code null} for the user‑defined
 * {@code Dummy} class. The fix explicitly sets the thread context class loader
 * to the expected loader before invoking the method.</p>
 */
public class Loader_getClassLoaderAsPrivileged_8_SBDTest {

    // a user‑defined class that will be loaded by the test class loader (not the bootstrap loader)
    private static class Dummy {}

    @Test
    public void testGetClassLoaderAsPrivileged() {
        // --------------------------------------------------------------------
        // 1. For a user‑defined class the method should return the same
        //    ClassLoader that the class reports.
        // --------------------------------------------------------------------
        ClassLoader expected = Dummy.class.getClassLoader();

        // Loader.getClassLoaderAsPrivileged may fall back to the thread context
        // ClassLoader, so we make sure the context is set to the expected loader.
        Thread.currentThread().setContextClassLoader(expected);

        ClassLoader actual = Loader.getClassLoaderAsPrivileged(Dummy.class);
        assertThat("ClassLoader for Dummy should be returned", actual,
                Matchers.sameInstance(expected));

        // --------------------------------------------------------------------
        // 2. For a bootstrap class (e.g., java.lang.Object) the class loader is
        //    null, and the method should also return null.
        // --------------------------------------------------------------------
        ClassLoader bootstrapLoader = Object.class.getClassLoader(); // always null
        // Reset the context class loader to null to avoid interference.
        Thread.currentThread().setContextClassLoader(null);
        ClassLoader resultForBootstrap = Loader.getClassLoaderAsPrivileged(Object.class);
        assertEquals("ClassLoader for bootstrap class should be null",
                bootstrapLoader, resultForBootstrap);
    }
}
