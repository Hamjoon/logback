package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getClassLoaderOfObject_7_SBDTest {

    @Test
    public void testGetClassLoaderOfObject() {
        // 1. Normal object – the returned loader must be the object's class loader
        Dummy dummy = new Dummy();
        ClassLoader expectedDummyLoader = dummy.getClass().getClassLoader();
        ClassLoader actualDummyLoader = Loader.getClassLoaderOfObject(dummy);
        assertSame("ClassLoader should match for Dummy instance", expectedDummyLoader, actualDummyLoader);

        // 2. Bootstrap‑loaded class (e.g., java.lang.String) – Loader falls back to the
        //    thread context class loader (as implemented by Loader.getClassLoaderOfObject)
        String str = "";
        ClassLoader expectedStringLoader = Thread.currentThread().getContextClassLoader();
        ClassLoader actualStringLoader = Loader.getClassLoaderOfObject(str);
        assertSame("ClassLoader should be the thread context ClassLoader for bootstrap classes",
                expectedStringLoader, actualStringLoader);

        // 3. Null argument – must throw NullPointerException
        try {
            Loader.getClassLoaderOfObject(null);
            fail("Expected NullPointerException when argument is null");
        } catch (NullPointerException e) {
            // expected exception
        }
    }

    // Simple user‑defined class to ensure a non‑null class loader (the test class loader)
    private static class Dummy {
    }
}
