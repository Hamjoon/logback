package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.net.URL;

public class Loader_getResource_3_STest {

    @Test
    public void testGetResource() {
        // ------------------------------------------------------------
        // Positive case – a resource that is guaranteed to exist:
        // the .class file of this test class itself.
        // ------------------------------------------------------------
        String existingResource = Loader_getResource_3_STest.class.getName()
                .replace('.', '/') + ".class";
        ClassLoader cl = Loader_getResource_3_STest.class.getClassLoader();

        URL url = Loader.getResource(existingResource, cl);
        assertNotNull("Expected non‑null URL for existing resource", url);
        // The URL should end with the class file name.
        assertThat(url.toString(), Matchers.endsWith(existingResource));

        // ------------------------------------------------------------
        // Negative case – a resource that does not exist.
        // ------------------------------------------------------------
        String missingResource = "this/resource/does/not/exist.xyz";
        URL missingUrl = Loader.getResource(missingResource, cl);
        assertNull("Expected null URL for missing resource", missingUrl);
    }
}
