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
        // 1. Existing resource – should be found at least once.
        Set<URL> found = Loader.getResources("java/lang/String.class", getClass().getClassLoader());
        assertNotNull("Resulting set must not be null", found);
        assertFalse("Existing resource should yield a non‑empty set", found.isEmpty());
        for (URL url : found) {
            // each URL should point to the requested resource
            assertThat("URL should end with the resource name", url.toString(),
                    Matchers.endsWith("java/lang/String.class"));
        }

        // 2. Non‑existing resource – should yield an empty set, not null.
        Set<URL> notFound = Loader.getResources("non/existent/ResourceXYZ.xyz", getClass().getClassLoader());
        assertNotNull("Resulting set must not be null even when resource is missing", notFound);
        assertTrue("Missing resource should yield an empty set", notFound.isEmpty());
    }
}
