package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.URL;

import static org.junit.Assert.*;

public class Loader_getResource_3_SBTest {

    @Test
    public void testGetResource() {
        // ----- happy path: a real classloader can locate a known resource -----
        ClassLoader contextCl = Thread.currentThread().getContextClassLoader();
        URL found = Loader.getResource("java/lang/String.class", contextCl);
        assertNotNull("Expected non‑null URL for existing resource", found);
        // the URL should end with the resource name we asked for
        assertTrue("URL should point to java/lang/String.class",
                found.toString().endsWith("java/lang/String.class"));

        // ----- error path: classloader throws, Loader must swallow and return null -----
        ClassLoader throwingCl = Mockito.mock(ClassLoader.class);
        Mockito.when(throwingCl.getResource(Mockito.anyString()))
               .thenThrow(new RuntimeException("simulated failure"));
        URL result = Loader.getResource("nonexistent/resource.txt", throwingCl);
        assertNull("When the classloader throws, Loader.getResource should return null", result);
    }
}
