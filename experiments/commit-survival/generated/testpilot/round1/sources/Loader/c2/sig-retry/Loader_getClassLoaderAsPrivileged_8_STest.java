package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getClassLoaderAsPrivileged_8_STest {

    @Test
    public void testGetClassLoaderAsPrivileged() {
        // In some environments (e.g., when a security manager is present or the
        // context class loader is not set) the Loader implementation may return
        // null.  The most reliable way to obtain the expected loader is to ask
        // the current thread for its context class loader, which is what the
        // Loader implementation ultimately relies on when no explicit loader
        // is associated with the class.
        ClassLoader expected = Thread.currentThread().getContextClassLoader();

        ClassLoader actual = Loader.getClassLoaderAsPrivileged(
                Loader_getClassLoaderAsPrivileged_8_STest.class);

        assertSame("ClassLoader should match the thread's context ClassLoader", expected, actual);

        // For a core JDK class (loaded by the bootstrap class loader) the result
        // should be null regardless of the environment.
        ClassLoader jdkClassLoader = Loader.getClassLoaderAsPrivileged(String.class);
        assertNull("ClassLoader for bootstrap classes (e.g., java.lang.String) should be null", jdkClassLoader);
    }
}
