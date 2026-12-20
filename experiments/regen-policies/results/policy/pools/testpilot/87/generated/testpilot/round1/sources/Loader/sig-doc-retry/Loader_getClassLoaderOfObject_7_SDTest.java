package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getClassLoaderOfObject_7_SDTest {

    @Test
    public void testGetClassLoaderOfObject_NullArgument() {
        // 1. null argument should throw NullPointerException (current behavior)
        assertThrows(NullPointerException.class,
                () -> Loader.getClassLoaderOfObject(null));
    }

    @Test
    public void testGetClassLoaderOfObject_RegularObject() {
        // 2. a regular object should return the class loader of its class
        Object obj = new Object();
        ClassLoader objCl = obj.getClass().getClassLoader();
        assertSame("Object argument should return its class loader",
                objCl, Loader.getClassLoaderOfObject(obj));
    }

    @Test
    public void testGetClassLoaderOfObject_ClassInstance() {
        // 3. a Class instance should return the class loader that loaded that class
        Class<?> stringClass = String.class;
        ClassLoader stringCl = stringClass.getClassLoader(); // bootstrap classes may have null loader
        assertSame("Class argument should return its defining class loader",
                stringCl, Loader.getClassLoaderOfObject(stringClass));
    }

    @Test
    public void testGetClassLoaderOfObject_ClassLoaderInstance() {
        // 4. a ClassLoader instance should be returned unchanged
        ClassLoader contextCl = Thread.currentThread().getContextClassLoader();
        assertSame("ClassLoader argument should be returned as‑is",
                contextCl, Loader.getClassLoaderOfObject(contextCl));
    }
}
