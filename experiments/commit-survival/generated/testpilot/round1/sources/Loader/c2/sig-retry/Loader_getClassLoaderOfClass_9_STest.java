package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getClassLoaderOfClass_9_STest {

    @Test
    public void testGetClassLoaderOfClass() {
        // 1. Regular class – should return its own class loader
        ClassLoader expected = this.getClass().getClassLoader();
        ClassLoader actual = Loader.getClassLoaderOfClass(this.getClass());
        assertSame("Class loader of the test class should be returned", expected, actual);

        // 2. Null argument – should throw NullPointerException (current contract)
        assertThrows(
                "When clazz is null, a NullPointerException should be thrown",
                NullPointerException.class,
                () -> Loader.getClassLoaderOfClass(null)
        );

        // 3. Bootstrap class (e.g., java.lang.String) – should return the system class loader
        ClassLoader expectedBootstrap = ClassLoader.getSystemClassLoader();
        ClassLoader actualBootstrap = Loader.getClassLoaderOfClass(String.class);
        assertSame("Bootstrap class should yield the system class loader", expectedBootstrap, actualBootstrap);
    }
}
