package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class Loader_loadClass_6_SBTest {

    @Test
    public void testLoadClass() throws Exception {
        // Arrange: create a mock Context – its actual type is irrelevant because
        // Loader#getClassLoaderOfObject will use the mock's class loader, which
        // can load any class visible to the test classloader.
        Context mockContext = Mockito.mock(Context.class);

        // Act: attempt to load a well‑known class using the Loader utility.
        Class<?> loadedClass = Loader.loadClass("java.lang.String", mockContext);

        // Assert: the returned Class object must be exactly java.lang.String.
        assertEquals("Loader should return the String class", String.class, loadedClass);
    }
}
