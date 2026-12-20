package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Loader#getClassLoaderOfObject(Object)}.
 */
public class Loader_getClassLoaderOfObject_7_STest {

    @Test
    public void testGetClassLoaderOfObject() {
        // 1. Regular object – should return the class loader of the object's class.
        String sample = "sample";
        ClassLoader stringCl = Loader.getClassLoaderOfObject(sample);
        assertEquals(String.class.getClassLoader(), stringCl);

        // 2. Context implementation – should delegate to Context#getClassLoader().
        // Use ContextBase (a concrete implementation that defines getClassLoader()) for mocking.
        ContextBase mockContext = Mockito.mock(ContextBase.class);
        ClassLoader fakeCl = new ClassLoader() {};
        Mockito.when(mockContext.getClassLoader()).thenReturn(fakeCl);
        ClassLoader contextCl = Loader.getClassLoaderOfObject(mockContext);
        assertSame(fakeCl, contextCl);

        // 3. Null argument – should return null.
        assertNull(Loader.getClassLoaderOfObject(null));
    }
}
