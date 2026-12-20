package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.net.URL;

/**
 * Tests for {@link Loader#getResourceBySelfClassLoader(String)}.
 */
public class Loader_getResourceBySelfClassLoader_4_SBTest {

    @Test
    public void testGetResourceBySelfClassLoader() {
        // ------------------------------------------------------------
        // 1. Verify that a known class‑file resource can be located.
        // ------------------------------------------------------------
        String existingResource = "ch/qos/logback/core/util/Loader.class";
        URL existingUrl = Loader.getResourceBySelfClassLoader(existingResource);
        assertNotNull("The URL for an existing resource must not be null", existingUrl);
        // The URL string should end with the resource path we asked for.
        assertThat("The URL should point to the requested class file",
                existingUrl.toString(), Matchers.endsWith(existingResource));

        // ------------------------------------------------------------
        // 2. Verify that a non‑existent resource yields null.
        // ------------------------------------------------------------
        String missingResource = "nonexistent/resource/does/not/exist.txt";
        URL missingUrl = Loader.getResourceBySelfClassLoader(missingResource);
        assertNull("The URL for a missing resource must be null", missingUrl);
    }
}
