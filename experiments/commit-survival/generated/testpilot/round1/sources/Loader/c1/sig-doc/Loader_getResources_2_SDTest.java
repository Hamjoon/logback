package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.net.URL;
import java.util.Set;

/**
 * Tests for {@link Loader#getResources(String, ClassLoader)}.
 */
public class Loader_getResources_2_SDTest {

    @Test
    public void testGetResources() throws Exception {
        // Use the current thread's context class loader – it can load resources from the test's own classpath.
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();

        // 1. Existing resource: the compiled .class file of this test class itself.
        String existingResource = "ch/qos/logback/core/util/Loader_getResources_2_SDTest.class";
        Set<URL> found = Loader.getResources(existingResource, classLoader);
        assertNotNull("Resulting set must not be null", found);
        assertFalse("Existing resource should yield at least one URL", found.isEmpty());

        // Verify that each URL points to the expected resource name.
        for (URL url : found) {
            assertThat("URL should end with the resource name", url.toString(), Matchers.endsWith(existingResource));
        }

        // 2. Non‑existent resource: should return an empty set (not null, no exception).
        String missingResource = "nonexistent/resource/doesnotexist.xyz";
        Set<URL> missing = Loader.getResources(missingResource, classLoader);
        assertNotNull("Resulting set for missing resource must not be null", missing);
        assertTrue("Missing resource should yield an empty set", missing.isEmpty());
    }
}
