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
public class Loader_getResourceBySelfClassLoader_4_SDTest {

    @Test
    public void testGetResourceBySelfClassLoader() {
        // -------------------------------------------------
        // 1. Verify that a known class‑file resource can be found
        // -------------------------------------------------
        String existingResource = "ch/qos/logback/core/util/Loader.class";
        URL foundUrl = Loader.getResourceBySelfClassLoader(existingResource);
        assertNotNull("The existing resource should be located", foundUrl);
        // The URL should end with the resource path we asked for
        assertThat("URL should point to the requested resource",
                foundUrl.toString(), Matchers.endsWith(existingResource));

        // -------------------------------------------------
        // 2. Verify that a non‑existent resource yields null
        // -------------------------------------------------
        String missingResource = "nonexistent/resource/does/not/exist.txt";
        URL missingUrl = Loader.getResourceBySelfClassLoader(missingResource);
        assertNull("A missing resource should return null", missingUrl);
    }
}
