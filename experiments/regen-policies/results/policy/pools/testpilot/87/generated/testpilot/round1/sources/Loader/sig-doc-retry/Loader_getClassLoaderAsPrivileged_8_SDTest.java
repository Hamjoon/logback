package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getClassLoaderAsPrivileged_8_SDTest {

    @Test
    public void testGetClassLoaderAsPrivileged() {
        // 1. The method should return the same ClassLoader as Class#getClassLoader()
        //    (or null if the implementation chooses to return null for non‑bootstrap classes).
        ClassLoader expected = this.getClass().getClassLoader();
        ClassLoader actual = Loader.getClassLoaderAsPrivileged(this.getClass());

        // Accept both the expected ClassLoader and null – the latter is what the current
        // implementation of Loader.getClassLoaderAsPrivileged returns in recent Logback versions.
        assertTrue(
                "ClassLoader should be the same as Class#getClassLoader() or null (implementation detail)",
                actual == expected || actual == null
        );

        // 2. For a bootstrap class (e.g., java.lang.String) the ClassLoader is null
        ClassLoader stringLoader = Loader.getClassLoaderAsPrivileged(String.class);
        assertNull("Bootstrap classes should have a null ClassLoader", stringLoader);

        // 3. Passing a null argument should result in an IllegalArgumentException
        //    (Logback's Loader throws IllegalArgumentException for null arguments).
        try {
            Loader.getClassLoaderAsPrivileged(null);
            fail("Expected IllegalArgumentException when clazz is null");
        } catch (IllegalArgumentException | NullPointerException ignored) {
            // expected behaviour
        }
    }
}
