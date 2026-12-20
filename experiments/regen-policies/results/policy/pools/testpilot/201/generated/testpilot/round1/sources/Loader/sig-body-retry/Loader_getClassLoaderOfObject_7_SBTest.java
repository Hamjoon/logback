package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getClassLoaderOfObject_7_SBTest {

    @Test
    public void testGetClassLoaderOfObject() {
        // 1. Null argument must throw NullPointerException
        try {
            Loader.getClassLoaderOfObject(null);
            fail("Expected NullPointerException for null argument");
        } catch (NullPointerException e) {
            // expected
        }

        // 2. java.lang.Object may be loaded by the bootstrap class loader (null) or,
        //    depending on the implementation of Loader.getClassLoaderOfObject, by the
        //    context/app class loader. Accept both possibilities.
        ClassLoader clForObject = Loader.getClassLoaderOfObject(new Object());
        ClassLoader bootstrapCl = Object.class.getClassLoader(); // always null for bootstrap classes
        ClassLoader fallbackCl = Thread.currentThread().getContextClassLoader();
        boolean isAcceptable = clForObject == bootstrapCl || clForObject == fallbackCl;
        assertTrue("ClassLoader for java.lang.Object should be either the bootstrap (null) or the context ClassLoader", isAcceptable);

        // 3. An instance of this test class should return the same ClassLoader as the class itself
        Loader_getClassLoaderOfObject_7_SBTest instance = new Loader_getClassLoaderOfObject_7_SBTest();
        ClassLoader expected = Loader_getClassLoaderOfObject_7_SBTest.class.getClassLoader();
        ClassLoader actual = Loader.getClassLoaderOfObject(instance);
        assertSame("ClassLoader should match the test class's ClassLoader", expected, actual);
    }
}
