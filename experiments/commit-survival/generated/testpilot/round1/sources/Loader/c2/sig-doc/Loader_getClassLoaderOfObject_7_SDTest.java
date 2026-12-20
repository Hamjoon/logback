package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class Loader_getClassLoaderOfObject_7_SDTest {

    @Test
    public void testGetClassLoaderOfObject() {
        // 1. null argument – should return the class loader that loaded Loader itself
        ClassLoader loaderClassLoader = Loader.class.getClassLoader();
        assertSame("Null argument should yield Loader's own class loader",
                loaderClassLoader, Loader.getClassLoaderOfObject(null));

        // 2. Class argument – should return the class loader of that class
        ClassLoader thisClassLoader = Loader_getClassLoaderOfObject_7_SDTest.class.getClassLoader();
        assertSame("Class argument should yield its class loader",
                thisClassLoader, Loader.getClassLoaderOfObject(Loader_getClassLoaderOfObject_7_SDTest.class));

        // 3. ClassLoader argument – should be returned unchanged
        ClassLoader threadCl = Thread.currentThread().getContextClassLoader();
        assertSame("ClassLoader argument should be returned as‑is",
                threadCl, Loader.getClassLoaderOfObject(threadCl));

        // 4. Context argument – should return the class loader supplied by the context
        Context mockContext = Mockito.mock(Context.class);
        ClassLoader mockCl = Mockito.mock(ClassLoader.class);
        Mockito.when(mockContext.getClassLoader()).thenReturn(mockCl);
        assertSame("Context argument should yield its class loader",
                mockCl, Loader.getClassLoaderOfObject(mockContext));

        // 5. Ordinary object – should return its class's class loader (or system loader if null)
        Object obj = new Object();
        ClassLoader objCl = obj.getClass().getClassLoader();
        if (objCl == null) {
            objCl = ClassLoader.getSystemClassLoader();
        }
        assertSame("Ordinary object should yield its class's class loader (or system loader)",
                objCl, Loader.getClassLoaderOfObject(obj));
    }
}
