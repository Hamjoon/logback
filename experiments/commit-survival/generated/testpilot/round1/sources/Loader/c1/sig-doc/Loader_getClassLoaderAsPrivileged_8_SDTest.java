package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getClassLoaderAsPrivileged_8_SDTest {

    @Test
    public void testGetClassLoaderAsPrivileged() {
        // ------------------------------------------------------------
        // 1. Verify that for a user‑defined class the loader returned by
        //    Loader#getClassLoaderAsPrivileged is the same as the class's
        //    own class loader.
        // ------------------------------------------------------------
        ClassLoader userClassLoader = Loader.getClassLoaderAsPrivileged(
                Loader_getClassLoaderAsPrivileged_8_SDTest.class);
        assertSame("The privileged loader should be the same as the class's loader",
                Loader_getClassLoaderAsPrivileged_8_SDTest.class.getClassLoader(),
                userClassLoader);

        // ------------------------------------------------------------
        // 2. Verify that for a bootstrap class (e.g. java.lang.String) the
        //    method falls back to the system class loader (the behaviour
        //    of Loader#getClassLoaderAsPrivileged in Logback).
        // ------------------------------------------------------------
        ClassLoader stringClassLoader = Loader.getClassLoaderAsPrivileged(String.class);
        assertNotNull("The privileged loader for a bootstrap class must not be null",
                stringClassLoader);
        assertSame("The privileged loader for a bootstrap class should be the system class loader",
                ClassLoader.getSystemClassLoader(),
                stringClassLoader);
    }
}
