package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;

import java.io.IOException;
import java.net.URL;
import java.util.Set;

import static org.junit.Assert.*;

public class Loader_getResources_2_SDTest {

    @Test
    public void testGetResources() throws IOException {
        // -----------------------------------------------------------------
        // 1. Existing resource – should be found at least once.
        // -----------------------------------------------------------------
        String existingResource = "java/lang/String.class";
        ClassLoader cl = Thread.currentThread().getContextClassLoader();

        Set<URL> found = Loader.getResources(existingResource, cl);
        assertNotNull("Resulting set must not be null", found);
        assertFalse("Existing resource should be found at least once", found.isEmpty());

        // Every URL should be readable and end with the requested resource name.
        for (URL url : found) {
            assertNotNull("URL must not be null", url);
            assertTrue("URL should point to a .class file", url.getPath().endsWith(existingResource));
            // Try opening a stream to ensure the URL is valid.
            try (java.io.InputStream is = url.openStream()) {
                assertTrue("Stream for found URL must have data", is.available() > 0);
            }
        }

        // -----------------------------------------------------------------
        // 2. Non‑existing resource – should return an empty set, not null.
        // -----------------------------------------------------------------
        String missingResource = "this/does/not/exist/foobar.xyz";
        Set<URL> missing = Loader.getResources(missingResource, cl);
        assertNotNull("Resulting set for missing resource must not be null", missing);
        assertTrue("Missing resource should yield an empty set", missing.isEmpty());
    }
}
