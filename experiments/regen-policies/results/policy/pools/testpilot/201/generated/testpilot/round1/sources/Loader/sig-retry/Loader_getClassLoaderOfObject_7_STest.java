package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getClassLoaderOfObject_7_STest {

    // simple class used for the "regular object" case
    private static class MyObject {
    }

    /**
     * Verify that passing {@code null} to {@link Loader#getClassLoaderOfObject(Object)}
     * results in an {@link IllegalArgumentException} (the current contract of the method).
     */
    @Test(expected = IllegalArgumentException.class)
    public void testGetClassLoaderOfObject_NullArgument() {
        Loader.getClassLoaderOfObject(null);
    }

    /**
     * When the argument itself is a {@link ClassLoader}, the same instance must be returned.
     */
    @Test
    public void testGetClassLoaderOfObject_DirectClassLoader() {
        ClassLoader contextCl = Thread.currentThread().getContextClassLoader();
        assertSame("ClassLoader should be returned unchanged when passed directly",
                contextCl, Loader.getClassLoaderOfObject(contextCl));
    }

    /**
     * For a regular object, the class loader of its class should be returned.
     */
    @Test
    public void testGetClassLoaderOfObject_RegularObject() {
        MyObject myObj = new MyObject();
        ClassLoader expectedCl = this.getClass().getClassLoader();
        assertSame("ClassLoader of the object's class should be returned",
                expectedCl, Loader.getClassLoaderOfObject(myObj));
    }

    /**
     * Bootstrap classes (e.g., {@link java.lang.String}) have a {@code null} class loader.
     */
    @Test
    public void testGetClassLoaderOfObject_BootstrapClass() {
        assertNull("Bootstrap classes have a null ClassLoader",
                Loader.getClassLoaderOfObject("bootstrap"));
    }
}
