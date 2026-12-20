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
public class Loader_getResource_3_STest {

    @Test
    public void testGetResource() {
        // Use the context class loader of the current thread.
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();

        // 1. Existing resource – a core JDK class file that is guaranteed to be on the classpath.
        String existingResource = "java/lang/String.class";
        URL existingUrl = Loader.getResource(existingResource, classLoader);
        assertNotNull("URL for existing resource should not be null", existingUrl);
        // The URL string should end with the resource path we asked for.
        assertThat(existingUrl.toString(), Matchers.endsWith(existingResource));

        // 2. Non‑existent resource – should return null.
        String missingResource = "nonexistent/resource/XYZ123.xyz";
        URL missingUrl = Loader.getResource(missingResource, classLoader);
        assertNull("URL for missing resource should be null", missingUrl);
    }
}
