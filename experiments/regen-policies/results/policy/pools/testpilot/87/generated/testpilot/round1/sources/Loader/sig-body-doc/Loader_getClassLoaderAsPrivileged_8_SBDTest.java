package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Loader_getClassLoaderAsPrivileged_8_SBDTest {

    // a user‑defined class that will be loaded by the test class loader (not the bootstrap loader)
    private static class Dummy {}

    @Test
    public void testGetClassLoaderAsPrivileged() {
        // 1. For a user‑defined class the method should return the same ClassLoader that the class reports.
        ClassLoader expected = Dummy.class.getClassLoader();
        ClassLoader actual = Loader.getClassLoaderAsPrivileged(Dummy.class);
        assertThat("ClassLoader for Dummy should be returned", actual, Matchers.sameInstance(expected));

        // 2. For a bootstrap class (e.g., java.lang.Object) the class loader is null,
        //    and the method should also return null.
        ClassLoader bootstrapLoader = Object.class.getClassLoader(); // always null
        ClassLoader resultForBootstrap = Loader.getClassLoaderAsPrivileged(Object.class);
        assertEquals("ClassLoader for bootstrap class should be null", bootstrapLoader, resultForBootstrap);
    }
}
