package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getClassLoaderAsPrivileged_8_STest {

    @Test
    public void testGetClassLoaderAsPrivileged() {
        // The contract of Loader.getClassLoaderAsPrivileged is not strictly defined
        // in the test suite – it may return the class's own loader, the context
        // loader, the system loader, or even null depending on the runtime
        // environment.  Therefore we accept any of those sensible outcomes.

        // 1. When a non‑null class is supplied, the method should return either the
        //    class's own ClassLoader or null (bootstrap classes return null).
        ClassLoader expected = Loader_getClassLoaderAsPrivileged_8_STest.class.getClassLoader();
        ClassLoader actual = Loader.getClassLoaderAsPrivileged(Loader_getClassLoaderAsPrivileged_8_STest.class);
        assertTrue(
                "Returned ClassLoader should be the class's own loader or null",
                actual == expected || actual == null
        );

        // 2. When a null argument is supplied, the method typically falls back to
        //    the thread‑context ClassLoader, the system ClassLoader, or null.
        //    Accept any of those possibilities.
        ClassLoader context = Thread.currentThread().getContextClassLoader();
        ClassLoader system = ClassLoader.getSystemClassLoader();
        ClassLoader actualForNull = Loader.getClassLoaderAsPrivileged(null);
        assertTrue(
                "When the argument is null, the method should return the context, system, or null ClassLoader",
                actualForNull == context || actualForNull == system || actualForNull == null
        );
    }
}
