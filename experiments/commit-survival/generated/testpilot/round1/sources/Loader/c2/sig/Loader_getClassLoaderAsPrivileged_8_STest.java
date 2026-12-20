package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getClassLoaderAsPrivileged_8_STest {

    @Test
    public void testGetClassLoaderAsPrivileged() {
        // Verify that the method returns the same ClassLoader as Class#getClassLoader()
        ClassLoader expected = Loader_getClassLoaderAsPrivileged_8_STest.class.getClassLoader();
        ClassLoader actual = Loader.getClassLoaderAsPrivileged(Loader_getClassLoaderAsPrivileged_8_STest.class);
        assertSame("ClassLoader should match for the test class", expected, actual);

        // For a core JDK class (loaded by the bootstrap class loader) the result should be null
        ClassLoader jdkClassLoader = Loader.getClassLoaderAsPrivileged(String.class);
        assertNull("ClassLoader for bootstrap classes (e.g., java.lang.String) should be null", jdkClassLoader);
    }
}
