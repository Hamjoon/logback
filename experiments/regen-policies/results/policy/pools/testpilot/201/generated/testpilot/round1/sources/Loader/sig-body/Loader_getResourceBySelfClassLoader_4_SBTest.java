package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import java.net.URL;
import static org.junit.Assert.*;

public class Loader_getResourceBySelfClassLoader_4_SBTest {

    @Test
    public void testGetResourceBySelfClassLoader() {
        // Existing resource: the Loader class file itself.
        String existingResource = "ch/qos/logback/core/util/Loader.class";
        URL url = Loader.getResourceBySelfClassLoader(existingResource);
        assertNotNull("Loader should locate its own class file", url);
        assertTrue("Returned URL should end with Loader.class", url.toString().endsWith("Loader.class"));

        // Non‑existing resource should yield null.
        String missingResource = "non/existent/resource/does/not/exist.txt";
        URL missingUrl = Loader.getResourceBySelfClassLoader(missingResource);
        assertNull("Loader should return null for a missing resource", missingUrl);
    }
}
