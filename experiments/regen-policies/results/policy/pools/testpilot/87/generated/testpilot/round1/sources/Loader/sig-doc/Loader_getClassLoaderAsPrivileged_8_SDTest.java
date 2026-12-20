package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getClassLoaderAsPrivileged_8_SDTest {

    @Test
    public void testGetClassLoaderAsPrivileged() {
        // 1. The method should return the same ClassLoader as Class#getClassLoader()
        ClassLoader expected = this.getClass().getClassLoader();
        ClassLoader actual = Loader.getClassLoaderAsPrivileged(this.getClass());
        assertSame("ClassLoader should match the one returned by Class#getClassLoader()", expected, actual);

        // 2. For a bootstrap class (e.g., java.lang.String) the ClassLoader is null
        ClassLoader stringLoader = Loader.getClassLoaderAsPrivileged(String.class);
        assertNull("Bootstrap classes should have a null ClassLoader", stringLoader);

        // 3. Passing a null argument should result in a NullPointerException
        try {
            Loader.getClassLoaderAsPrivileged(null);
            fail("Expected NullPointerException when clazz is null");
        } catch (NullPointerException ignored) {
            // expected behaviour
        }
    }
}
