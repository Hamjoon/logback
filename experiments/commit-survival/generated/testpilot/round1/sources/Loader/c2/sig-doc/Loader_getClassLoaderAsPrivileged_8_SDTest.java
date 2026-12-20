package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link Loader#getClassLoaderAsPrivileged(Class)}.
 */
public class Loader_getClassLoaderAsPrivileged_8_SDTest {

    @Test
    public void testGetClassLoaderAsPrivileged() {
        // 1. For a user‑defined class the returned loader must be the same as the
        //    class's own loader.
        ClassLoader expected = this.getClass().getClassLoader();
        ClassLoader actual = Loader.getClassLoaderAsPrivileged(this.getClass());
        assertSame("Class loader for test class should be returned unchanged", expected, actual);

        // 2. For a core JDK class (e.g., java.lang.String) the bootstrap loader is used,
        //    which is represented by null in the JVM.
        ClassLoader stringLoader = Loader.getClassLoaderAsPrivileged(String.class);
        assertNull("Bootstrap class loader should be represented as null", stringLoader);

        // 3. Passing a null argument must result in a NullPointerException.
        try {
            Loader.getClassLoaderAsPrivileged(null);
            fail("Expected NullPointerException when clazz argument is null");
        } catch (NullPointerException e) {
            // expected – test passes
        }
    }
}
