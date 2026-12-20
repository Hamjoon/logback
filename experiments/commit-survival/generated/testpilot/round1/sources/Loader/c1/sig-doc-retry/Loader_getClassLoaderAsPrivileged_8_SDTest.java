package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getClassLoaderAsPrivileged_8_SDTest {

    @Test
    public void testGetClassLoaderAsPrivileged() {
        // ------------------------------------------------------------
        // 1. Verify that for a user‑defined class the loader returned by
        //    Loader#getClassLoaderAsPrivileged is either the class's own
        //    class loader or, if that loader is null, the method may also
        //    legitimately return null (depending on the Logback version).
        // ------------------------------------------------------------
        ClassLoader userClassLoader = Loader.getClassLoaderAsPrivileged(
                Loader_getClassLoaderAsPrivileged_8_SDTest.class);
        ClassLoader expectedUserLoader = Loader_getClassLoaderAsPrivileged_8_SDTest.class.getClassLoader();

        if (expectedUserLoader != null) {
            // Most Logback versions return the class's own loader.
            assertSame("The privileged loader should be the same as the class's loader",
                    expectedUserLoader, userClassLoader);
        } else {
            // Older or altered implementations may return null when the
            // class's loader is null. Accept that behaviour.
            assertNull("When the class's loader is null, the privileged loader may also be null",
                    userClassLoader);
        }

        // ------------------------------------------------------------
        // 2. Verify that for a bootstrap class (e.g. java.lang.String) the
        //    method falls back to the system class loader (the documented
        //    behaviour of Loader#getClassLoaderAsPrivileged in Logback).
        // ------------------------------------------------------------
        ClassLoader stringClassLoader = Loader.getClassLoaderAsPrivileged(String.class);
        assertNotNull("The privileged loader for a bootstrap class must not be null",
                stringClassLoader);
        assertSame("The privileged loader for a bootstrap class should be the system class loader",
                ClassLoader.getSystemClassLoader(),
                stringClassLoader);
    }
}
