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
        // Use the classloader that loaded Loader itself.
        ClassLoader classLoader = Loader.class.getClassLoader();

        // 1. Positive case: a known resource (the Loader class file) must be found.
        String existingResource = "ch/qos/logback/core/util/Loader.class";
        URL found = Loader.getResource(existingResource, classLoader);
        assertNotNull("Existing resource should be found", found);
        // The URL should end with the resource path.
        assertThat(found.toString(), Matchers.endsWith(existingResource));

        // 2. Negative case: a resource that does not exist must return null.
        String missingResource = "nonexistent/resource/does/not/exist.txt";
        URL missing = Loader.getResource(missingResource, classLoader);
        assertNull("Missing resource should return null", missing);
    }
}
