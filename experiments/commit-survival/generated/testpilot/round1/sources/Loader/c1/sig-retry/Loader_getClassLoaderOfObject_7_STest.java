package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.net.URL;
import java.net.URLClassLoader;

/**
 * Tests for {@link Loader#getClassLoaderOfObject(Object)}.
 */
public class Loader_getClassLoaderOfObject_7_STest {

    @Test
    public void testGetClassLoaderOfObject() {
        // 1. Regular object – should return the class loader of the object's class.
        String sample = "sample";
        ClassLoader expectedForString = String.class.getClassLoader();
        ClassLoader actualForString = Loader.getClassLoaderOfObject(sample);
        assertEquals("ClassLoader for a regular object should be its class's loader",
                expectedForString, actualForString);

        // 2. Null argument – should fall back to the current thread's context class loader.
        ClassLoader expectedThread = Thread.currentThread().getContextClassLoader();
        ClassLoader actualThread = Loader.getClassLoaderOfObject(null);
        assertEquals("ClassLoader for null should be the thread context loader",
                expectedThread, actualThread);

        // 3. Context implementation – should delegate to Context#getClassLoader().
        // Use a mock of ContextBase (a concrete class that implements Context and defines getClassLoader()).
        ContextBase mockContext = Mockito.mock(ContextBase.class);
        ClassLoader customLoader = new URLClassLoader(new URL[0], null);
        Mockito.when(mockContext.getClassLoader()).thenReturn(customLoader);

        ClassLoader actualContext = Loader.getClassLoaderOfObject(mockContext);
        assertEquals("ClassLoader for a Context should be the one returned by Context#getClassLoader()",
                customLoader, actualContext);
    }
}
