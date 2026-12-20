package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getClassLoaderOfObject_7_STest {

    // simple class used for the "regular object" case
    private static class MyObject {
    }

    @Test
    public void testGetClassLoaderOfObject() {
        // 1. null argument should yield null
        assertNull("ClassLoader should be null for null argument", Loader.getClassLoaderOfObject(null));

        // 2. When the argument itself is a ClassLoader, it should be returned unchanged
        ClassLoader contextCl = Thread.currentThread().getContextClassLoader();
        assertSame("ClassLoader should be returned unchanged when passed directly",
                contextCl, Loader.getClassLoaderOfObject(contextCl));

        // 3. For a regular object, the class loader of its class should be returned
        MyObject myObj = new MyObject();
        ClassLoader expectedCl = this.getClass().getClassLoader();
        assertSame("ClassLoader of the object's class should be returned",
                expectedCl, Loader.getClassLoaderOfObject(myObj));

        // 4. For a bootstrap class (e.g., java.lang.String) the class loader is null
        assertNull("Bootstrap classes have a null ClassLoader",
                Loader.getClassLoaderOfObject("bootstrap"));
    }
}
