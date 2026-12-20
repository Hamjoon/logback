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
        // Use the current thread's context class loader (a typical choice)
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();

        // 1. Positive case – a known resource that must exist: the Loader class file itself.
        String existingResource = Loader.class.getName().replace('.', '/') + ".class";
        URL existingUrl = Loader.getResource(existingResource, classLoader);
        assertNotNull("Expected to find the Loader class file as a resource", existingUrl);
        // The URL should end with ".class"
        assertThat(existingUrl.toString(), Matchers.endsWith(".class"));

        // 2. Negative case – a resource that does not exist.
        String missingResource = "nonexistent_resource_12345.xyz";
        URL missingUrl = Loader.getResource(missingResource, classLoader);
        assertNull("Expected null for a missing resource", missingUrl);
    }
}
