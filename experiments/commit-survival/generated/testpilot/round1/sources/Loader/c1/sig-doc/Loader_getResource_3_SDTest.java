package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.net.URL;

/**
 * Tests for {@link Loader#getResource(String, ClassLoader)}.
 */
public class Loader_getResource_3_SDTest {

    @Test
    public void testGetResource() {
        // -----------------------------------------------------------------
        // Positive case: the resource exists and should be located.
        // -----------------------------------------------------------------
        String existingResource = "ch/qos/logback/core/util/Loader.class";
        ClassLoader classLoader = Loader.class.getClassLoader();

        URL foundUrl = Loader.getResource(existingResource, classLoader);
        assertNotNull("Existing resource should be found", foundUrl);
        // The URL should end with the resource path we asked for.
        assertThat(foundUrl.toString(), Matchers.endsWith(existingResource));

        // -----------------------------------------------------------------
        // Negative case: a non‑existent resource should yield null.
        // -----------------------------------------------------------------
        String missingResource = "nonexistent/does/not/exist.txt";
        URL missingUrl = Loader.getResource(missingResource, classLoader);
        assertNull("Missing resource should return null", missingUrl);
    }
}
