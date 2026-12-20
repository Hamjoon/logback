package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.net.URL;

/**
 * Tests for {@link Loader#getResourceBySelfClassLoader(String)}.
 */
public class Loader_getResourceBySelfClassLoader_4_SBDTest {

    @Test
    public void testGetResourceBySelfClassLoader() {
        // Existing resource: the Loader class file itself.
        String existingResource = "ch/qos/logback/core/util/Loader.class";
        URL url = Loader.getResourceBySelfClassLoader(existingResource);
        assertNotNull("Resource should be found for existing class file", url);
        assertTrue("URL should point to a .class file", url.getPath().endsWith("Loader.class"));

        // Non‑existing resource: something that is very unlikely to be on the classpath.
        String missingResource = "nonexistent/resource/does/not/exist.txt";
        URL missingUrl = Loader.getResourceBySelfClassLoader(missingResource);
        assertNull("Resource should be null for a missing entry", missingUrl);
    }
}
