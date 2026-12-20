package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Set;

public class Loader_getResources_2_STest {

    @Test
    public void testGetResources() throws IOException {
        // 1. Use the default context class loader to locate a known JDK class file.
        ClassLoader contextCl = Thread.currentThread().getContextClassLoader();
        Set<URL> jdkResources = Loader.getResources("java/lang/String.class", contextCl);
        assertNotNull("Resulting set must not be null", jdkResources);
        assertFalse("Should find at least one URL for java/lang/String.class", jdkResources.isEmpty());
        boolean containsStringClass = jdkResources.stream()
                .anyMatch(url -> url.getPath().endsWith("java/lang/String.class"));
        assertTrue("The set must contain the URL for java/lang/String.class", containsStringClass);

        // 2. Use an empty URLClassLoader to verify that a missing resource yields an empty set.
        URLClassLoader emptyCl = new URLClassLoader(new URL[0], null);
        Set<URL> missingResources = Loader.getResources("nonexistent/resource/does/not/exist.txt", emptyCl);
        assertNotNull("Resulting set must not be null even when resource is missing", missingResources);
        assertTrue("Missing resource should result in an empty set", missingResources.isEmpty());
    }
}
